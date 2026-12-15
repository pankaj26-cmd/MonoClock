package com.monoclock.screensaver.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager

/**
 * Zero-permission call & ringtone detector for Android 8+.
 * Uses AudioManager.mode (MODE_RINGTONE / MODE_IN_CALL / MODE_IN_COMMUNICATION) and
 * AudioPlaybackConfiguration (USAGE_NOTIFICATION_RINGTONE / USAGE_VOICE_COMMUNICATION)
 * so MonoClock never requests READ_PHONE_STATE and never covers incoming or active calls.
 */
object CallGuard {

    const val ACTION_DISMISS_FOR_CALL = "com.monoclock.screensaver.ACTION_DISMISS_FOR_CALL"

    fun isCallOrRingActive(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        val mode = try {
            am.mode
        } catch (_: Throwable) {
            AudioManager.MODE_NORMAL
        }
        if (mode == AudioManager.MODE_RINGTONE ||
            mode == AudioManager.MODE_IN_CALL ||
            mode == AudioManager.MODE_IN_COMMUNICATION
        ) {
            return true
        }
        return hasCallOrRingPlayback(am)
    }

    private fun hasCallOrRingPlayback(am: AudioManager): Boolean {
        val configs = try {
            am.activePlaybackConfigurations
        } catch (_: Throwable) {
            return false
        }
        return configs.any { cfg ->
            val usage = cfg.audioAttributes.usage
            usage == AudioAttributes.USAGE_NOTIFICATION_RINGTONE ||
                usage == AudioAttributes.USAGE_VOICE_COMMUNICATION ||
                usage == AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING
        }
    }

    fun isScreenInteractive(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return pm.isInteractive
    }

    class Listener(
        context: Context,
        private val onCallDetected: () -> Unit
    ) {
        private val appContext = context.applicationContext
        private val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        private val mainHandler = Handler(Looper.getMainLooper())
        private var registered = false

        private val playbackCallback = object : AudioManager.AudioPlaybackCallback() {
            override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>) {
                val active = configs.any { cfg ->
                    val usage = cfg.audioAttributes.usage
                    usage == AudioAttributes.USAGE_NOTIFICATION_RINGTONE ||
                        usage == AudioAttributes.USAGE_VOICE_COMMUNICATION ||
                        usage == AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING
                }
                if (active || isCallOrRingActive(appContext)) {
                    mainHandler.post { onCallDetected() }
                }
            }
        }

        private val modeListener: Any? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AudioManager.OnModeChangedListener { mode ->
                if (mode == AudioManager.MODE_RINGTONE ||
                    mode == AudioManager.MODE_IN_CALL ||
                    mode == AudioManager.MODE_IN_COMMUNICATION
                ) {
                    mainHandler.post { onCallDetected() }
                }
            }
        } else {
            null
        }

        fun start() {
            if (registered || am == null) return
            registered = true
            try {
                am.registerAudioPlaybackCallback(playbackCallback, mainHandler)
            } catch (_: Throwable) {
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val listener = modeListener as? AudioManager.OnModeChangedListener
                if (listener != null) {
                    try {
                        am.addOnModeChangedListener(appContext.mainExecutor, listener)
                    } catch (_: Throwable) {
                    }
                }
            }
        }

        fun stop() {
            if (!registered || am == null) return
            registered = false
            try {
                am.unregisterAudioPlaybackCallback(playbackCallback)
            } catch (_: Throwable) {
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val listener = modeListener as? AudioManager.OnModeChangedListener
                if (listener != null) {
                    try {
                        am.removeOnModeChangedListener(listener)
                    } catch (_: Throwable) {
                    }
                }
            }
        }
    }
}
