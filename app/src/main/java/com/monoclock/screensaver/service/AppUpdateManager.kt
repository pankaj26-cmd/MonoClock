package com.monoclock.screensaver.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Base64
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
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
 * Resilient zero-background-drain in-app OTA updater.
 * Queries unblocked GitHub API + JSDelivr CDN + GitHub raw mirrors in parallel so
 * mobile networks where raw.githubusercontent.com is blocked still update reliably.
 */
object AppUpdateManager {

    private const val GITHUB_CONTENTS_API =
        "https://api.github.com/repos/pankaj26-cmd/MonoClock/contents/releases/version.json"
    private const val JSDELIVR_MANIFEST_URL =
        "https://cdn.jsdelivr.net/gh/pankaj26-cmd/MonoClock@main/releases/version.json"
    private const val GITHUB_WEB_RAW_MANIFEST =
        "https://github.com/pankaj26-cmd/MonoClock/raw/main/releases/version.json"
    private const val RAW_GITHUB_MANIFEST_URL =
        "https://raw.githubusercontent.com/pankaj26-cmd/MonoClock/main/releases/version.json"
    private const val GITHUB_RELEASES_API =
        "https://api.github.com/repos/pankaj26-cmd/MonoClock/releases/latest"

    private const val GITHUB_WEB_RAW_APK =
        "https://github.com/pankaj26-cmd/MonoClock/raw/main/releases/MonoClock-release.apk"
    private const val JSDELIVR_APK =
        "https://cdn.jsdelivr.net/gh/pankaj26-cmd/MonoClock@main/releases/MonoClock-release.apk"
    private const val RAW_GITHUB_APK =
        "https://raw.githubusercontent.com/pankaj26-cmd/MonoClock/main/releases/MonoClock-release.apk"

    private val updaterScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    @Volatile
    private var hasAutoCheckedSession = false

    @Volatile
    private var awaitingUnknownSourcesSetting = false

    fun startAutoCheck(context: Context) {
        if (hasAutoCheckedSession) return
        hasAutoCheckedSession = true
        val appCtx = context.applicationContext
        updaterScope.launch {
            checkForUpdates(appCtx, userInitiated = false)
        }
    }

    fun startManualCheck(context: Context) {
        val appCtx = context.applicationContext
        updaterScope.launch {
            checkForUpdates(appCtx, userInitiated = true)
        }
    }

    fun startDownloadAndInstall(context: Context, info: AppUpdateInfo) {
        val appCtx = context.applicationContext
        updaterScope.launch {
            downloadAndInstall(appCtx, info)
        }
    }

    suspend fun checkForUpdates(context: Context, userInitiated: Boolean = true) {
        val current = _state.value
        if (current is UpdateState.Downloading || current is UpdateState.Checking) return

        val local = AppShareHelper.getAppVersionInfo(context)
        if (userInitiated) {
            _state.value = UpdateState.Checking
        }

        val candidates = withContext(Dispatchers.IO) {
            coroutineScope {
                listOf(
                    async { runCatching { fetchFromGitHubContentsApi() }.getOrNull() },
                    async { runCatching { fetchManifestJson(GITHUB_WEB_RAW_MANIFEST) }.getOrNull() },
                    async { runCatching { fetchManifestJson("$JSDELIVR_MANIFEST_URL?t=${System.currentTimeMillis()}") }.getOrNull() },
                    async { runCatching { fetchFromGitHubReleases() }.getOrNull() },
                    async { runCatching { fetchManifestJson("$RAW_GITHUB_MANIFEST_URL?t=${System.currentTimeMillis()}") }.getOrNull() }
                ).awaitAll().filterNotNull()
            }
        }

        val remote = candidates.fold<AppUpdateInfo, AppUpdateInfo?>(null) { best, item ->
            pickNewest(best, item)
        }

        if (remote == null) {
            if (userInitiated) {
                _state.value = UpdateState.Error("Could not reach GitHub update servers. Verify internet access & retry.")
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

                val mirrors = listOf(
                    info.apkUrl,
                    GITHUB_WEB_RAW_APK,
                    "$JSDELIVR_APK?t=${System.currentTimeMillis()}",
                    RAW_GITHUB_APK
                ).filter { it.isNotBlank() }.distinct()

                var lastError: Throwable? = null
                var succeeded = false
                for (url in mirrors) {
                    try {
                        downloadFile(url, targetFile) { pct ->
                            _state.value = UpdateState.Downloading(info, pct)
                        }
                        if (targetFile.exists() && targetFile.length() >= 150_000L) {
                            succeeded = true
                            break
                        }
                    } catch (t: Throwable) {
                        lastError = t
                        targetFile.delete()
                    }
                }
                if (!succeeded) {
                    throw lastError ?: IllegalStateException("All update download mirrors failed.")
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

    private fun downloadFile(url: String, targetFile: File, onProgress: (Int) -> Unit) {
        val conn = openWithRedirects(url, connectMs = 7000, readMs = 30000)
        try {
            val status = conn.responseCode
            if (status !in 200..299) {
                error("Download HTTP $status from host")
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
                            onProgress(((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100))
                        }
                    }
                    output.flush()
                }
            }
        } finally {
            conn.disconnect()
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

    private fun fetchFromGitHubContentsApi(): AppUpdateInfo? {
        val rawWrapper = fetchString(
            GITHUB_CONTENTS_API,
            headers = mapOf("Accept" to "application/vnd.github+json")
        ) ?: return null
        val wrapper = JSONObject(rawWrapper)
        val encoded = wrapper.optString("content", "").replace("\n", "").replace("\r", "")
        if (encoded.isBlank()) return null
        val decodedJson = String(Base64.decode(encoded, Base64.DEFAULT), Charsets.UTF_8)
        return parseManifestText(decodedJson)
    }

    private fun fetchManifestJson(url: String): AppUpdateInfo? {
        val text = fetchString(url) ?: return null
        return parseManifestText(text)
    }

    private fun parseManifestText(text: String): AppUpdateInfo? {
        val json = JSONObject(text)
        val versionName = json.optString("versionName", "").trim().removePrefix("v")
        val versionCode = json.optLong("versionCode", 0L)
        val apkUrl = json.optString("apkUrl", "").trim().ifEmpty { GITHUB_WEB_RAW_APK }
        val notes = json.optString("releaseNotes", "").trim()
        if (versionName.isEmpty()) return null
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
        val conn = openWithRedirects(urlStr, headers, connectMs = 5000, readMs = 7000)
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
        maxRedirects: Int = 5,
        connectMs: Int = 6000,
        readMs: Int = 15000
    ): HttpURLConnection {
        var currentUrl = urlStr
        repeat(maxRedirects + 1) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = connectMs
                readTimeout = readMs
                useCaches = false
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "MonoClock-Android-Updater")
                setRequestProperty("Cache-Control", "no-cache")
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
