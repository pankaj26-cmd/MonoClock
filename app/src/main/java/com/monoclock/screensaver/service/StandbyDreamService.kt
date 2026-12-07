package com.monoclock.screensaver.service

import android.service.dreams.DreamService
import android.view.WindowManager
import com.monoclock.screensaver.data.ClockPreferences

/**
 * Native Android System Screen Saver (DreamService).
 * Runs purely on minute or 1Hz ticks with pure #000000 AMOLED pixels
 * and screen brightness control for minimal battery draw.
 */
class StandbyDreamService : DreamService() {

    private var clockView: LiveClockView? = null

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = false

        val view = LiveClockView(
            context = this,
            overrideFaceId = null,
            isPreviewCard = false,
            applyBrightnessDim = false,
            enableMotion = true
        )
        clockView = view
        setContentView(view)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        val prefs = ClockPreferences.getInstance(this)
        prefs.reload()
        val settings = prefs.settings.value
        window?.attributes = window?.attributes?.apply {
            screenBrightness = settings.screensaverBrightness.coerceIn(0.08f, 1.0f)
            flags = flags or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        }
        clockView?.startListening()
    }

    override fun onDreamingStopped() {
        clockView?.stopListening()
        super.onDreamingStopped()
    }
}
