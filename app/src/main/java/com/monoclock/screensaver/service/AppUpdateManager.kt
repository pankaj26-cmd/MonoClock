package com.monoclock.screensaver.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val versionName: String,
    val versionCode: Long,
    val apkUrl: String,
    val releaseNotes: String
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val currentVersion: String) : UpdateState
    data class Available(val info: AppUpdateInfo) : UpdateState
    data class Downloading(val info: AppUpdateInfo, val progressPercent: Int) : UpdateState
    data class ReadyToInstall(val info: AppUpdateInfo, val apkFile: File, val awaitingInstallPermission: Boolean) : UpdateState
    data class Error(val message: String) : UpdateState
}

/**
 * Zero-background-drain in-app Over-The-Air updater backed by GitHub Releases & manifest.
 * Checks only when opened in the foreground (once per session) or when user taps Check for Updates.
 */
object AppUpdateManager {

    private const val MANIFEST_URL =
        "https://raw.githubusercontent.com/pankaj26-cmd/MonoClock/main/releases/version.json"
    private const val GITHUB_RELEASES_API =
        "https://api.github.com/repos/pankaj26-cmd/MonoClock/releases/latest"

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    @Volatile
    private var hasAutoCheckedSession = false

    @Volatile
    private var awaitingUnknownSourcesSetting = false

    suspend fun autoCheckOncePerSession(context: Context) {
        if (hasAutoCheckedSession) return
        hasAutoCheckedSession = true
        checkForUpdates(context, userInitiated = false)
    }

    suspend fun checkForUpdates(context: Context, userInitiated: Boolean = true) {
        val current = _state.value
        if (current is UpdateState.Downloading || current is UpdateState.Checking) return

        val local = AppShareHelper.getAppVersionInfo(context)
        if (userInitiated) {
            _state.value = UpdateState.Checking
        }

        val remote = withContext(Dispatchers.IO) {
            val fromManifest = runCatching { fetchFromManifest() }.getOrNull()
            val fromReleases = runCatching { fetchFromGitHubReleases() }.getOrNull()
            pickNewest(fromManifest, fromReleases)
        }

        if (remote == null) {
            if (userInitiated) {
                _state.value = UpdateState.Error("Unable to reach update server. Check your internet connection.")
            } else if (_state.value is UpdateState.Checking) {
                _state.value = UpdateState.Idle
            }
            return
        }

        if (isNewerVersion(remote.versionName, remote.versionCode, local.versionName, local.versionCode)) {
            _state.value = UpdateState.Available(remote)
        } else {
            if (userInitiated) {
                _state.value = UpdateState.UpToDate(local.versionName)
            } else {
                _state.value = UpdateState.Idle
            }
        }
    }

    suspend fun downloadAndInstall(context: Context, info: AppUpdateInfo) {
        val cur = _state.value
        if (cur is UpdateState.Downloading) return

        _state.value = UpdateState.Downloading(info, 0)

        val result = withContext(Dispatchers.IO) {
            runCatching {
                val updateDir = File(context.cacheDir, "apk_updates").apply { mkdirs() }
                updateDir.listFiles()?.forEach { old -> if (old.isFile) old.delete() }
                val cleanName = info.versionName.replace(Regex("[^0-9A-Za-z._-]"), "_")
                val targetFile = File(updateDir, "MonoClock-v$cleanName.apk")

                val conn = openWithRedirects(info.apkUrl)
                val status = conn.responseCode
                if (status !in 200..299) {
                    error("Download failed (HTTP $status)")
                }
                val totalBytes = conn.contentLengthLong
                var downloaded = 0L
                val buffer = ByteArray(16 * 1024)

                conn.inputStream.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0L) {
                                val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                _state.value = UpdateState.Downloading(info, pct)
                            }
                        }
                        output.flush()
                    }
                }
                conn.disconnect()

                if (!targetFile.exists() || targetFile.length() < 150_000L) {
                    targetFile.delete()
                    error("Downloaded update file was incomplete or invalid.")
                }
                targetFile
            }
        }

        result.onSuccess { apkFile ->
            val canInstall = canRequestPackageInstalls(context)
            _state.value = UpdateState.ReadyToInstall(info, apkFile, awaitingInstallPermission = !canInstall)
            installApk(context, info, apkFile)
        }.onFailure { err ->
            _state.value = UpdateState.Error(err.message ?: "Failed to download update.")
        }
    }

    fun installApk(context: Context, info: AppUpdateInfo, apkFile: File) {
        if (!apkFile.exists()) {
            _state.value = UpdateState.Available(info)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            awaitingUnknownSourcesSetting = true
            _state.value = UpdateState.ReadyToInstall(info, apkFile, awaitingInstallPermission = true)
            try {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(permIntent)
            } catch (_: Throwable) {
                _state.value = UpdateState.Error("Enable 'Install unknown apps' for MonoClock in Android Settings.")
            }
            return
        }

        awaitingUnknownSourcesSetting = false
        _state.value = UpdateState.ReadyToInstall(info, apkFile, awaitingInstallPermission = false)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(installIntent)
        } catch (t: Throwable) {
            _state.value = UpdateState.Error(t.message ?: "Unable to launch package installer.")
        }
    }

    fun resumePendingInstallIfPermitted(context: Context) {
        if (!awaitingUnknownSourcesSetting) return
        awaitingUnknownSourcesSetting = false
        val current = _state.value
        if (current is UpdateState.ReadyToInstall && canRequestPackageInstalls(context)) {
            installApk(context, current.info, current.apkFile)
        }
    }

    private fun canRequestPackageInstalls(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()
    }

    private fun fetchFromManifest(): AppUpdateInfo? {
        val text = fetchString(MANIFEST_URL) ?: return null
        val json = JSONObject(text)
        val versionName = json.optString("versionName", "").trim().removePrefix("v")
        val versionCode = json.optLong("versionCode", 0L)
        val apkUrl = json.optString("apkUrl", "").trim()
        val notes = json.optString("releaseNotes", "").trim()
        if (versionName.isEmpty() || apkUrl.isEmpty()) return null
        return AppUpdateInfo(versionName, versionCode, apkUrl, notes)
    }

    private fun fetchFromGitHubReleases(): AppUpdateInfo? {
        val text = fetchString(
            GITHUB_RELEASES_API,
            headers = mapOf("Accept" to "application/vnd.github+json")
        ) ?: return null
        val json = JSONObject(text)
        if (json.optBoolean("draft", false)) return null
        val tag = json.optString("tag_name", "").trim().removePrefix("v")
        val notes = json.optString("body", "").trim()
        val assets = json.optJSONArray("assets") ?: return null
        var apkUrl = ""
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "")
            if (name.endsWith(".apk", ignoreCase = true)) {
                apkUrl = asset.optString("browser_download_url", "").trim()
                break
            }
        }
        if (tag.isEmpty() || apkUrl.isEmpty()) return null
        return AppUpdateInfo(
            versionName = tag,
            versionCode = parseVersionCodeFallback(tag),
            apkUrl = apkUrl,
            releaseNotes = notes
        )
    }

    private fun pickNewest(a: AppUpdateInfo?, b: AppUpdateInfo?): AppUpdateInfo? {
        if (a == null) return b
        if (b == null) return a
        return if (isNewerVersion(b.versionName, b.versionCode, a.versionName, a.versionCode)) b else a
    }

    internal fun isNewerVersion(
        remoteName: String,
        remoteCode: Long,
        localName: String,
        localCode: Long
    ): Boolean {
        val rParts = remoteName.removePrefix("v").split('.').mapNotNull { it.trim().toIntOrNull() }
        val lParts = localName.removePrefix("v").split('.').mapNotNull { it.trim().toIntOrNull() }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return remoteCode > localCode
    }

    private fun parseVersionCodeFallback(versionName: String): Long {
        val parts = versionName.removePrefix("v").split('.').mapNotNull { it.toLongOrNull() }
        val major = parts.getOrElse(0) { 0L }
        val minor = parts.getOrElse(1) { 0L }
        val patch = parts.getOrElse(2) { 0L }
        return major * 10_000L + minor * 100L + patch
    }

    private fun fetchString(urlStr: String, headers: Map<String, String> = emptyMap()): String? {
        val conn = openWithRedirects(urlStr, headers)
        return try {
            if (conn.responseCode !in 200..299) null
            else conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun openWithRedirects(
        urlStr: String,
        headers: Map<String, String> = emptyMap(),
        maxRedirects: Int = 5
    ): HttpURLConnection {
        var currentUrl = urlStr
        repeat(maxRedirects + 1) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 20000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "MonoClock-Android-Updater")
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            val code = conn.responseCode
            if (code in 301..303 || code == 307 || code == 308) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) error("Empty redirect URL")
                currentUrl = URL(URL(currentUrl), loc).toString()
            } else {
                return conn
            }
        }
        error("Too many redirects")
    }
}
