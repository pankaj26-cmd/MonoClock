package com.monoclock.screensaver.service

import android.app.ActivityOptions
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.ViewConfiguration
import kotlin.math.abs
import com.monoclock.screensaver.data.ClockCatalog
import com.monoclock.screensaver.data.ClockPreferences
import com.monoclock.screensaver.data.ClockSettings
import com.monoclock.screensaver.data.WeatherSolarRepository
import com.monoclock.screensaver.engine.ClockFaceRenderer
import com.monoclock.screensaver.engine.ClockTickScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Native Android Live Wallpaper Service for Lock Screen & Home Screen.
 * Draws onto SurfaceHolder immediately on surface creation/redraw/settings change
 * and pauses all timers whenever invisible — 0.0% CPU when screen is off.
 */
class ClockLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = ClockWallpaperEngine()

    inner class ClockWallpaperEngine : Engine(), ClockTickScheduler.Listener {
        private val renderer = ClockFaceRenderer()
        private val preferences = ClockPreferences.getInstance(applicationContext)
        private val scheduler = ClockTickScheduler.getInstance(applicationContext)

        private var settings: ClockSettings = preferences.settings.value
        private var nowMillis: Long = System.currentTimeMillis()
        private var batteryPercent: Int = 100
        private var isCharging: Boolean = false
        private var surfaceWidth: Int = 0
        private var surfaceHeight: Int = 0
        private var surfaceReady: Boolean = false
        private var engineScope: CoroutineScope? = null
        private var settingsJob: Job? = null
        private var receiverRegistered: Boolean = false
        private var downX: Float = 0f
        private var downY: Float = 0f
        private var downTimeMillis: Long = 0L
        private val touchSlop = ViewConfiguration.get(applicationContext).scaledTouchSlop

        private val settingsUpdateReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                preferences.reload()
                settings = preferences.settings.value
                registerTickRate()
                drawFrame(force = true)
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setOffsetNotificationsEnabled(false)
            setTouchEventsEnabled(true)
            registerUpdateReceiver()
        }

        override fun onTouchEvent(event: MotionEvent) {
            super.onTouchEvent(event)
            if (!settings.lockScreenTapToShow || isPreview) return
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x
                    downY = event.y
                    downTimeMillis = System.currentTimeMillis()
                }
                MotionEvent.ACTION_UP -> {
                    val dt = System.currentTimeMillis() - downTimeMillis
                    val moved = abs(event.x - downX) > touchSlop || abs(event.y - downY) > touchSlop
                    val recentlyDismissed = (System.currentTimeMillis() - AodTriggerService.lastDismissedAtMillis) < 2500L
                    if (!moved && dt < 350L && !StandbyClockActivity.isShowingNow && !recentlyDismissed && !CallGuard.isCallOrRingActive(applicationContext)) {
                        val launch = Intent(applicationContext, StandbyClockActivity::class.java).apply {
                            putExtra(StandbyClockActivity.EXTRA_AOD_MODE, true)
                            putExtra(
                                StandbyClockActivity.EXTRA_PEEK_SECONDS,
                                settings.lockScreenPeekSeconds.coerceAtLeast(5)
                            )
                            addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                                    Intent.FLAG_ACTIVITY_NO_USER_ACTION
                            )
                        }
                        val noAnim = ActivityOptions.makeCustomAnimation(applicationContext, 0, 0).toBundle()
                        try {
                            applicationContext.startActivity(launch, noAnim)
                        } catch (_: Throwable) {
                        }
                    }
                }
            }
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            surfaceReady = true
            preferences.reload()
            settings = preferences.settings.value
            val frame = holder.surfaceFrame
            if (frame != null && frame.width() > 0 && frame.height() > 0) {
                surfaceWidth = frame.width()
                surfaceHeight = frame.height()
                drawFrame(force = true)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceReady = true
            surfaceWidth = width
            surfaceHeight = height
            preferences.reload()
            settings = preferences.settings.value
            drawFrame(force = true)
        }

        override fun onSurfaceRedrawNeeded(holder: SurfaceHolder) {
            super.onSurfaceRedrawNeeded(holder)
            preferences.reload()
            settings = preferences.settings.value
            drawFrame(force = true)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            if (visible) {
                startObserving()
            } else {
                stopObserving()
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            surfaceReady = false
            stopObserving()
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            stopObserving()
            unregisterUpdateReceiver()
            super.onDestroy()
        }

        private fun registerUpdateReceiver() {
            if (receiverRegistered) return
            val filter = IntentFilter(ClockPreferences.ACTION_CLOCK_SETTINGS_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                applicationContext.registerReceiver(settingsUpdateReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                applicationContext.registerReceiver(settingsUpdateReceiver, filter)
            }
            receiverRegistered = true
        }

        private fun unregisterUpdateReceiver() {
            if (!receiverRegistered) return
            try {
                applicationContext.unregisterReceiver(settingsUpdateReceiver)
            } catch (_: IllegalArgumentException) {
            }
            receiverRegistered = false
        }

        private fun startObserving() {
            preferences.reload()
            settings = preferences.settings.value
            if (settings.showWeatherPill) {
                WeatherSolarRepository.refreshIfStale(applicationContext)
            }
            if (engineScope == null) {
                val scope = CoroutineScope(Dispatchers.Main.immediate)
                engineScope = scope
                settingsJob = scope.launch {
                    launch {
                        preferences.settings.collect { next ->
                            settings = next
                            registerTickRate()
                            drawFrame(force = true)
                        }
                    }
                    launch {
                        MediaStateRepository.nowPlaying.collect {
                            drawFrame(force = false)
                        }
                    }
                    launch {
                        MediaStateRepository.alertPulseUntilMillis.collect {
                            registerTickRate()
                            drawFrame(force = false)
                        }
                    }
                    launch {
                        WeatherSolarRepository.weather.collect {
                            drawFrame(force = false)
                        }
                    }
                }
            }
            registerTickRate()
            drawFrame(force = true)
        }

        private fun stopObserving() {
            scheduler.unregister(this)
            settingsJob?.cancel()
            settingsJob = null
            engineScope?.cancel()
            engineScope = null
        }

        private fun registerTickRate() {
            val face = ClockCatalog.findById(settings.activeFaceId)
            val alertBurstActive = settings.showEdgeGlow &&
                System.currentTimeMillis() < MediaStateRepository.alertPulseUntilMillis.value
            val needsPerSecond = settings.effectiveShowSeconds() && face.supportsSeconds
            val needsSmooth = alertBurstActive || (settings.effectiveSmoothAnimation() && face.supportsSeconds)
            scheduler.register(
                this,
                needsPerSecond = needsPerSecond,
                needsSmooth = needsSmooth
            )
        }

        override fun onClockTick(nowMillis: Long, batteryPercent: Int, isCharging: Boolean) {
            this.nowMillis = nowMillis
            this.batteryPercent = batteryPercent
            this.isCharging = isCharging
            drawFrame(force = false)
        }

        private fun drawFrame(force: Boolean) {
            if (!surfaceReady || surfaceWidth <= 0 || surfaceHeight <= 0) return
            if (!force && !isVisible) return
            val holder = surfaceHolder ?: return
            var canvas: android.graphics.Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    renderer.draw(
                        canvas = canvas,
                        width = surfaceWidth.toFloat(),
                        height = surfaceHeight.toFloat(),
                        nowMillis = nowMillis,
                        batteryPercent = batteryPercent,
                        isCharging = isCharging,
                        settings = settings,
                        faceId = settings.activeFaceId,
                        isPreviewCard = false,
                        applyBrightnessDim = false,
                        nowPlaying = MediaStateRepository.nowPlaying.value,
                        weatherLabel = WeatherSolarRepository.weather.value.label,
                        alertUntilMillis = MediaStateRepository.alertPulseUntilMillis.value
                    )
                }
            } catch (_: Throwable) {
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Throwable) {
                    }
                }
            }
        }
    }
}
