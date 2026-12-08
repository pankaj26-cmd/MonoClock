package com.monoclock.screensaver.service

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.monoclock.screensaver.data.ClockPreferences
import com.monoclock.screensaver.engine.PocketProximityGuard

/**
 * Full-screen pure AMOLED Screensaver & Always-On Display (AOD) Activity.
 * - Single-tap / Lock-Screen Wake mode auto-dismisses within 10s (configurable) to save battery.
 * - Supports Shake-to-Move bounce physics & Spatial Tilt Parallax.
 * - Hardware Proximity Pocket Guard turns screen off if covered > 1.5s.
 */
class StandbyClockActivity : ComponentActivity() {

    private var clockView: LiveClockView? = null
    private var pocketGuard: PocketProximityGuard? = null
    private var hintView: TextView? = null
    private val autoOffHandler = Handler(Looper.getMainLooper())
    private var isAodMode: Boolean = false
    private var peekSeconds: Int = 0

    private val peekDismissRunnable = Runnable {
        AodTriggerService.suppressNextScreenOff = true
        AodTriggerService.lastDismissedAtMillis = System.currentTimeMillis()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        clockView?.stopListening()
        finishAndRemoveTask()
    }

    private val autoOffRunnable = Runnable {
        AodTriggerService.suppressNextScreenOff = true
        AodTriggerService.lastDismissedAtMillis = System.currentTimeMillis()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        clockView?.stopListening()
        finishAndRemoveTask()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        disableWindowTransitions()
        super.onCreate(savedInstanceState)

        isAodMode = intent.getBooleanExtra(EXTRA_AOD_MODE, false)
        peekSeconds = intent.getIntExtra(EXTRA_PEEK_SECONDS, 0)

        val prefs = ClockPreferences.getInstance(this)
        prefs.reload()
        val settings = prefs.settings.value

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.apply {
            screenBrightness = settings.screensaverBrightness.coerceIn(0.08f, 1.0f)
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
        }
        val faceOverride = intent.getStringExtra(EXTRA_FACE_ID)
        val liveView = LiveClockView(
            context = this,
            overrideFaceId = faceOverride,
            isPreviewCard = false,
            applyBrightnessDim = false,
            enableMotion = true
        )
        clockView = liveView
        root.addView(
            liveView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        if (settings.pocketGuard) {
            ensurePocketGuard(true)
        }

        val hint = TextView(this).apply {
            textSize = 12f
            setTextColor(android.graphics.Color.argb(155, 255, 255, 255))
            setPadding(0, 0, 0, 56)
            gravity = android.view.Gravity.BOTTOM or android.view.Gravity.CENTER_HORIZONTAL
        }
        hintView = hint
        root.addView(
            hint,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        updateHintText(settings.shakeToMove)

        val detector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                if (!isAodMode) {
                    finish()
                    return true
                }
                val s = ClockPreferences.getInstance(this@StandbyClockActivity).settings.value
                scheduleAutoDismiss(s.aodAutoOffMinutes)
                hint.animate().cancel()
                hint.alpha = 1f
                hint.postDelayed({
                    hint.animate().alpha(0f).setDuration(600L).start()
                }, 1800L)
                return true
            }

            override fun onDoubleTap(e: MotionEvent): Boolean {
                AodTriggerService.lastDismissedAtMillis = System.currentTimeMillis()
                finishAndRemoveTask()
                return true
            }
        })

        root.setOnTouchListener { _, event ->
            detector.onTouchEvent(event)
            true
        }

        setContentView(root)
        hideSystemBars()
        scheduleAutoDismiss(settings.aodAutoOffMinutes)
    }

    override fun onNewIntent(intent: Intent) {
        disableWindowTransitions()
        super.onNewIntent(intent)
        setIntent(intent)
        isAodMode = intent.getBooleanExtra(EXTRA_AOD_MODE, false)
        peekSeconds = intent.getIntExtra(EXTRA_PEEK_SECONDS, 0)
        val prefs = ClockPreferences.getInstance(this)
        prefs.reload()
        val settings = prefs.settings.value
        window.attributes = window.attributes.apply {
            screenBrightness = settings.screensaverBrightness.coerceIn(0.08f, 1.0f)
        }
        ensurePocketGuard(settings.pocketGuard)
        updateHintText(settings.shakeToMove)
        scheduleAutoDismiss(settings.aodAutoOffMinutes)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun updateHintText(shakeEnabled: Boolean) {
        val hint = hintView ?: return
        val shakeMsg = if (shakeEnabled) " • Shake to move" else ""
        hint.text = when {
            peekSeconds > 0 -> "Closes in ${peekSeconds}s • Double-tap to exit$shakeMsg"
            isAodMode -> "Double-tap to exit$shakeMsg"
            else -> "Tap to exit$shakeMsg"
        }
        hint.animate().cancel()
        hint.alpha = 1f
        hint.postDelayed({
            hint.animate().alpha(0f).setDuration(600L).start()
        }, 2800L)
    }

    private fun scheduleAutoDismiss(aodAutoOffMinutes: Int) {
        autoOffHandler.removeCallbacks(peekDismissRunnable)
        autoOffHandler.removeCallbacks(autoOffRunnable)

        if (peekSeconds > 0) {
            autoOffHandler.postDelayed(peekDismissRunnable, peekSeconds * 1000L)
        } else if (isAodMode && aodAutoOffMinutes > 0) {
            autoOffHandler.postDelayed(autoOffRunnable, aodAutoOffMinutes * 60_000L)
        }
    }

    override fun onResume() {
        super.onResume()
        isShowingNow = true
        val prefs = ClockPreferences.getInstance(this)
        prefs.reload()
        val settings = prefs.settings.value
        window.attributes = window.attributes.apply {
            screenBrightness = settings.screensaverBrightness.coerceIn(0.08f, 1.0f)
        }
        clockView?.startListening()
        ensurePocketGuard(settings.pocketGuard)
        if (settings.pocketGuard) {
            pocketGuard?.start()
        }
    }

    override fun onPause() {
        isShowingNow = false
        pocketGuard?.stop()
        clockView?.stopListening()
        super.onPause()
    }

    override fun finish() {
        super.finish()
        disableWindowTransitions(closing = true)
    }

    override fun onDestroy() {
        autoOffHandler.removeCallbacks(peekDismissRunnable)
        autoOffHandler.removeCallbacks(autoOffRunnable)
        super.onDestroy()
    }

    private fun ensurePocketGuard(enabled: Boolean) {
        if (enabled && pocketGuard == null) {
            pocketGuard = PocketProximityGuard(this) {
                AodTriggerService.suppressNextScreenOff = true
                AodTriggerService.lastDismissedAtMillis = System.currentTimeMillis()
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                finishAndRemoveTask()
            }
        } else if (!enabled) {
            pocketGuard?.stop()
            pocketGuard = null
        }
    }

    @Suppress("DEPRECATION")
    private fun disableWindowTransitions(closing: Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                if (closing) OVERRIDE_TRANSITION_CLOSE else OVERRIDE_TRANSITION_OPEN,
                0,
                0
            )
        } else {
            overridePendingTransition(0, 0)
        }
    }

    @Suppress("DEPRECATION")
    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                )
        }
    }

    companion object {
        const val EXTRA_FACE_ID = "extra_face_id"
        const val EXTRA_AOD_MODE = "extra_aod_mode"
        const val EXTRA_PEEK_SECONDS = "extra_peek_seconds"

        @Volatile
        var isShowingNow: Boolean = false
    }
}
