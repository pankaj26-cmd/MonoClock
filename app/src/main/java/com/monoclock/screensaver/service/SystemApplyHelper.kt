package com.monoclock.screensaver.service

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.monoclock.screensaver.data.ClockPreferences

enum class ApplyOutcome {
    UPDATED_LIVE_IMMEDIATELY,
    OPENED_SYSTEM_PICKER,
    NEEDS_OVERLAY_PERMISSION,
    UNAVAILABLE
}

object SystemApplyHelper {

    fun canDrawOverlays(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
    }

    fun isAodActive(context: Context): Boolean {
        val settings = ClockPreferences.getInstance(context).settings.value
        return (settings.aodEnabled || settings.lockScreenTapToShow) && canDrawOverlays(context)
    }

    fun isLiveWallpaperActive(context: Context): Boolean {
        return try {
            val info = WallpaperManager.getInstance(context).wallpaperInfo
            info?.packageName == context.packageName &&
                info.serviceName == ClockLiveWallpaperService::class.java.name
        } catch (_: Throwable) {
            false
        }
    }

    fun isSystemScreensaverActive(context: Context): Boolean {
        return try {
            val raw = Settings.Secure.getString(context.contentResolver, "screensaver_components")
                ?: return false
            raw.contains(context.packageName)
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Enables Always-On Display (shows applied clock automatically when phone locks).
     */
    fun applyAsAodScreensaver(context: Context, faceId: String): ApplyOutcome {
        val prefs = ClockPreferences.getInstance(context)
        prefs.update { it.copy(activeFaceId = faceId, aodEnabled = true, lockScreenTapToShow = true) }

        if (!canDrawOverlays(context)) {
            return try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                ApplyOutcome.NEEDS_OVERLAY_PERMISSION
            } catch (_: Throwable) {
                ApplyOutcome.UNAVAILABLE
            }
        }

        AodTriggerService.syncServiceState(context, enabled = true)
        return ApplyOutcome.UPDATED_LIVE_IMMEDIATELY
    }

    fun applyAsLiveWallpaper(context: Context, faceId: String): ApplyOutcome {
        ClockPreferences.getInstance(context).setActiveFace(faceId)
        if (isLiveWallpaperActive(context)) {
            return ApplyOutcome.UPDATED_LIVE_IMMEDIATELY
        }
        return try {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(context, ClockLiveWallpaperService::class.java)
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ApplyOutcome.OPENED_SYSTEM_PICKER
        } catch (_: Throwable) {
            try {
                val fallback = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                ApplyOutcome.OPENED_SYSTEM_PICKER
            } catch (_: Throwable) {
                ApplyOutcome.UNAVAILABLE
            }
        }
    }

    fun applyAsScreensaver(context: Context, faceId: String): ApplyOutcome {
        ClockPreferences.getInstance(context).setActiveFace(faceId)
        if (isSystemScreensaverActive(context)) {
            return ApplyOutcome.UPDATED_LIVE_IMMEDIATELY
        }
        return try {
            val intent = Intent(Settings.ACTION_DREAM_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ApplyOutcome.OPENED_SYSTEM_PICKER
        } catch (_: Throwable) {
            try {
                val fallback = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                ApplyOutcome.OPENED_SYSTEM_PICKER
            } catch (_: Throwable) {
                ApplyOutcome.UNAVAILABLE
            }
        }
    }

    fun launchStandbyNow(context: Context, faceId: String, aodMode: Boolean = false) {
        ClockPreferences.getInstance(context).setActiveFace(faceId)
        val intent = Intent(context, StandbyClockActivity::class.java).apply {
            putExtra(StandbyClockActivity.EXTRA_FACE_ID, faceId)
            putExtra(StandbyClockActivity.EXTRA_AOD_MODE, aodMode)
        }
        context.startActivity(intent)
    }
}
