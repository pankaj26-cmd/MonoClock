package com.monoclock.screensaver.service

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class AppVersionInfo(
    val versionName: String,
    val versionCode: Long
)

object AppShareHelper {

    fun getAppVersionInfo(context: Context): AppVersionInfo {
        return try {
            val pm = context.packageManager
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }
            AppVersionInfo(
                versionName = pkgInfo.versionName ?: "1.0.0",
                versionCode = code
            )
        } catch (_: Throwable) {
            AppVersionInfo(versionName = "1.0.0", versionCode = 1L)
        }
    }

    /**
     * Copies the installed APK into app cache with a clean versioned filename
     * and launches Android's share chooser (Gmail, WhatsApp, Telegram, etc.).
     */
    suspend fun shareCurrentApk(context: Context): Result<Unit> = runCatching {
        val version = getAppVersionInfo(context)
        val destFile = withContext(Dispatchers.IO) {
            val sourcePath = context.applicationInfo.publicSourceDir
                ?: context.applicationInfo.sourceDir
                ?: error("Installed APK path unavailable")
            val sourceFile = File(sourcePath)
            if (!sourceFile.exists()) error("APK file not found")

            val shareDir = File(context.cacheDir, "shared_apk").apply { mkdirs() }
            // Remove older cached APK versions so cache stays clean
            shareDir.listFiles()?.forEach { old ->
                if (old.isFile && old.name != "MonoClock-v${version.versionName}.apk") {
                    old.delete()
                }
            }
            val target = File(shareDir, "MonoClock-v${version.versionName}.apk")
            if (!target.exists() || target.length() != sourceFile.length()) {
                sourceFile.copyTo(target, overwrite = true)
            }
            target
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            destFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "MonoClock v${version.versionName} — AMOLED Live Clock")
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out MonoClock v${version.versionName} — ultra-low-battery AMOLED live clock faces & screensaver!"
            )
            clipData = ClipData.newRawUri("MonoClock APK", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(shareIntent, "Share MonoClock v${version.versionName} APK").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
