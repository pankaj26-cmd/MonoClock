package com.monoclock.screensaver.service

import android.app.ActivityOptions
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import com.monoclock.screensaver.MainActivity
import com.monoclock.screensaver.R
import com.monoclock.screensaver.data.ClockPreferences

/**
 * Zero-polling background trigger for:
 * - Always-On Display (ACTION_SCREEN_OFF)
 * - Lock-Screen Tap-to-Wake / Wake Screensaver (ACTION_SCREEN_ON while Keyguard locked)
 *
 * Consumes ~0.0% CPU while idle.
 */
class AodTriggerService : Service() {

    private var receiverRegistered = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private var callListener: CallGuard.Listener? = null

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action ?: return
            val prefs = ClockPreferences.getInstance(context)
            prefs.reload()
            val settings = prefs.settings.value

            if (!settings.aodEnabled && !settings.lockScreenTapToShow) {
                stopSelf()
                return
            }

            val now = System.currentTimeMillis()
            if (now - lastDismissedAtMillis < 2500L) {
                return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                return
            }

            if (CallGuard.isCallOrRingActive(context)) {
                dismissActiveScreensaverForCall()
                return
            }

            when (action) {
                Intent.ACTION_SCREEN_OFF -> {
                    if (suppressNextScreenOff) {
                        suppressNextScreenOff = false
                        return
                    }
                    if (!settings.aodEnabled || StandbyClockActivity.isShowingNow) return
                    launchScreensaver(context, delayMs = 60L, peekSeconds = 0)
                }
                Intent.ACTION_SCREEN_ON -> {
                    suppressNextScreenOff = false
                    if (!settings.lockScreenTapToShow) return
                    val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                    if (keyguard?.isKeyguardLocked == true) {
                        // Launch synchronously with 0ms delay to beat lock-screen wallpaper flicker
                        launchScreensaver(
                            context,
                            delayMs = 0L,
                            peekSeconds = settings.lockScreenPeekSeconds.coerceAtLeast(5)
                        )
                    }
                }
            }
        }
    }

    private fun launchScreensaver(context: Context, delayMs: Long, peekSeconds: Int) {
        mainHandler.removeCallbacksAndMessages(null)
        val performLaunch = {
            if (!CallGuard.isCallOrRingActive(context)) {
                val launch = Intent(context, StandbyClockActivity::class.java).apply {
                    putExtra(StandbyClockActivity.EXTRA_AOD_MODE, true)
                    putExtra(StandbyClockActivity.EXTRA_PEEK_SECONDS, peekSeconds)
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION or
                            Intent.FLAG_ACTIVITY_NO_USER_ACTION
                    )
                }
                val noAnimBundle = ActivityOptions.makeCustomAnimation(context, 0, 0).toBundle()
                try {
                    context.startActivity(launch, noAnimBundle)
                } catch (_: Throwable) {
                }
            }
        }
        if (delayMs <= 0L) {
            performLaunch()
        } else {
            mainHandler.postDelayed(performLaunch, delayMs)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        registerScreenReceiver()
        callListener = CallGuard.Listener(this) {
            dismissActiveScreensaverForCall()
        }.also { it.start() }
    }

    private fun dismissActiveScreensaverForCall() {
        mainHandler.removeCallbacksAndMessages(null)
        suppressNextScreenOff = false
        val dismissIntent = Intent(CallGuard.ACTION_DISMISS_FOR_CALL).apply {
            setPackage(packageName)
        }
        sendBroadcast(dismissIntent)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val prefs = ClockPreferences.getInstance(this)
        prefs.reload()
        val settings = prefs.settings.value
        if (!settings.aodEnabled && !settings.lockScreenTapToShow) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        mainHandler.removeCallbacksAndMessages(null)
        callListener?.stop()
        callListener = null
        unregisterScreenReceiver()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun registerScreenReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(screenReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(screenReceiver, filter)
        }
        receiverRegistered = true
    }

    private fun unregisterScreenReceiver() {
        if (!receiverRegistered) return
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: IllegalArgumentException) {
        }
        receiverRegistered = false
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Lock Screen & Always-On Listener",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "Zero-CPU listener that launches MonoClock on lock screen wake or screen off"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("MonoClock Screensaver Ready")
            .setContentText("Tap lock screen or lock phone to show clock • Shake to move")
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "monoclock_aod_channel"
        private const val NOTIFICATION_ID = 1042

        @Volatile
        var lastDismissedAtMillis: Long = 0L

        @Volatile
        var suppressNextScreenOff: Boolean = false

        fun syncServiceState(context: Context, enabled: Boolean) {
            val intent = Intent(context, AodTriggerService::class.java)
            if (enabled) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } else {
                context.stopService(intent)
            }
        }
    }
}
