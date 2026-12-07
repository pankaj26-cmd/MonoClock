package com.monoclock.screensaver.service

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
 * - Supports Shake-to-Move bounce physics & Spatial Tilt Parallax.
 * - Hardware Proximity Pocket Guard turns screen off if covered > 1.5s.
 * - Single-tap on Now-Playing Music Pill toggles play/pause.
 * - Double-tap anywhere to unlock/exit in AOD mode (single-tap in StandBy preview).
 */
class StandbyClockActivity : ComponentActivity() {

    private var clockView: LiveClockView? = null
    private var pocketGuard: PocketProximityGuard? = null
    private val autoOffHandler = Handler(Looper.getMainLooper())
    private var isAodMode: Boolean = false

    private val autoOffRunnable = Runnable {
        AodTriggerService.lastDismissedAtMillis = System.currentTimeMillis()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        finishAndRemoveTask()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        isAodMode = intent.getBooleanExtra(EXTRA_AOD_MODE, false)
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
            pocketGuard = PocketProximityGuard(this) {
                AodTriggerService.lastDismissedAtMillis = System.currentTimeMillis()
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                finishAndRemoveTask()
            }
        }

        val shakeMsg = if (settings.shakeToMove) " • Shake phone to move clock" else ""
        val hint = TextView(this).apply {
            text = if (isAodMode) "Double-tap to exit$shakeMsg" else "Tap to exit$shakeMsg"
            textSize = 12f
            setTextColor(android.graphics.Color.argb(155, 255, 255, 255))
            setPadding(0, 0, 0, 56)
            gravity = android.view.Gravity.BOTTOM or android.view.Gravity.CENTER_HORIZONTAL
        }
        root.addView(
            hint,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        hint.postDelayed({
            hint.animate().alpha(0f).setDuration(600L).start()
        }, 2800L)

        val detector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                // Check if user tapped the Now-Playing Music Pill region
                val w = root.width.toFloat().coerceAtLeast(1f)
                val h = root.height.toFloat().coerceAtLeast(1f)
                val inMusicPill = prefs.settings.value.showMusicPill &&
                    MediaStateRepository.nowPlaying.value != null &&
                    e.x in (w * 0.10f)..(w * 0.90f) &&
                    e.y in (h * 0.72f)..(h * 0.87f)
                if (inMusicPill && MediaStateRepository.togglePlayPause()) {
                    return true
                }

                if (!isAodMode) {
                    finish()
                    return true
                }
                hint.animate().cancel()
                hint.alpha = 1f
                hint.postDelayed({
                    hint.animate().alpha(0f).setDuration(600L).start()
                }, 1800L)
                return true
            }

            override fun onDoubleTap(e: MotionEvent): Boolean {
                AodTriggerService.lastDismissedAtMillis = System.currentTimeMillis()
                finish()
                return true
            }
        })

        root.setOnTouchListener { _, event ->
            detector.onTouchEvent(event)
            true
        }

        setContentView(root)
        hideSystemBars()

        if (isAodMode && settings.aodAutoOffMinutes > 0) {
            autoOffHandler.postDelayed(
                autoOffRunnable,
                settings.aodAutoOffMinutes * 60_000L
            )
        }
    }

    override fun onResume() {
        super.onResume()
        isShowingNow = true
        clockView?.startListening()
        if (ClockPreferences.getInstance(this).settings.value.pocketGuard) {
            pocketGuard?.start()
        }
    }

    override fun onPause() {
        if (isAodMode) {
            AodTriggerService.lastDismissedAtMillis = System.currentTimeMillis()
        }
        isShowingNow = false
        pocketGuard?.stop()
        clockView?.stopListening()
        super.onPause()
    }

    override fun onDestroy() {
        autoOffHandler.removeCallbacks(autoOffRunnable)
        if (isAodMode) {
            AodTriggerService.lastDismissedAtMillis = System.currentTimeMillis()
        }
        super.onDestroy()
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

        @Volatile
        var isShowingNow: Boolean = false
    }
}
