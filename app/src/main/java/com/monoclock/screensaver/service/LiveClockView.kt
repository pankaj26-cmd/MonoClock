package com.monoclock.screensaver.service

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Canvas
import android.os.Build
import android.view.View
import com.monoclock.screensaver.data.ClockCatalog
import com.monoclock.screensaver.data.ClockPreferences
import com.monoclock.screensaver.data.ClockSettings
import com.monoclock.screensaver.data.WeatherSolarRepository
import com.monoclock.screensaver.engine.ClockFaceRenderer
import com.monoclock.screensaver.engine.ClockTickScheduler
import com.monoclock.screensaver.engine.ShakeMotionController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Lightweight AMOLED View backed by ClockFaceRenderer, ClockTickScheduler,
 * ShakeMotionController (shake + spatial tilt), MediaStateRepository, and WeatherSolarRepository.
 */
@SuppressLint("ViewConstructor")
class LiveClockView(
    context: Context,
    private val overrideFaceId: String? = null,
    private val isPreviewCard: Boolean = false,
    private val applyBrightnessDim: Boolean = false,
    private val enableMotion: Boolean = false
) : View(context), ClockTickScheduler.Listener {

    private val renderer = ClockFaceRenderer()
    private val preferences = ClockPreferences.getInstance(context)
    private val scheduler = ClockTickScheduler.getInstance(context)

    private var currentSettings: ClockSettings = preferences.settings.value
    private var nowMillis: Long = System.currentTimeMillis()
    private var batteryPercent: Int = 100
    private var isCharging: Boolean = false
    private var nowPlaying: NowPlayingState? = MediaStateRepository.nowPlaying.value
    private var weatherLabel: String? = WeatherSolarRepository.weather.value.label
    private var alertUntilMillis: Long = MediaStateRepository.alertPulseUntilMillis.value

    private var attachedScope: CoroutineScope? = null
    private var collectJob: Job? = null
    private var receiverRegistered = false

    private var motionX: Float = 0f
    private var motionY: Float = 0f
    private var motionTiltDeg: Float = 0f

    private val shakeController: ShakeMotionController? = if (enableMotion) {
        ShakeMotionController(context) { ox, oy, tilt ->
            motionX = ox
            motionY = oy
            motionTiltDeg = tilt
            invalidate()
        }
    } else {
        null
    }

    private val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            preferences.reload()
            currentSettings = preferences.settings.value
            syncMotionState()
            registerAppropriateTickRate()
            invalidate()
        }
    }

    init {
        setBackgroundColor(android.graphics.Color.BLACK)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        shakeController?.updateBounds(w.toFloat(), h.toFloat())
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startListening()
    }

    override fun onDetachedFromWindow() {
        stopListening()
        super.onDetachedFromWindow()
    }

    fun startListening() {
        preferences.reload()
        currentSettings = preferences.settings.value
        if (currentSettings.showWeatherPill) {
            WeatherSolarRepository.refreshIfStale(context)
        }

        if (!receiverRegistered) {
            val filter = IntentFilter(ClockPreferences.ACTION_CLOCK_SETTINGS_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.applicationContext.registerReceiver(updateReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                context.applicationContext.registerReceiver(updateReceiver, filter)
            }
            receiverRegistered = true
        }

        if (attachedScope == null) {
            val scope = CoroutineScope(Dispatchers.Main.immediate)
            attachedScope = scope
            collectJob = scope.launch {
                launch {
                    preferences.settings.collect { next ->
                        currentSettings = next
                        if (next.showWeatherPill) {
                            WeatherSolarRepository.refreshIfStale(context)
                        }
                        syncMotionState()
                        registerAppropriateTickRate()
                        invalidate()
                    }
                }
                launch {
                    MediaStateRepository.nowPlaying.collect { media ->
                        nowPlaying = media
                        registerAppropriateTickRate()
                        invalidate()
                    }
                }
                launch {
                    MediaStateRepository.alertPulseUntilMillis.collect { until ->
                        alertUntilMillis = until
                        registerAppropriateTickRate()
                        invalidate()
                    }
                }
                launch {
                    WeatherSolarRepository.weather.collect { snap ->
                        weatherLabel = snap.label
                        invalidate()
                    }
                }
            }
        }
        syncMotionState()
        registerAppropriateTickRate()
        invalidate()
    }

    fun stopListening() {
        shakeController?.stop()
        scheduler.unregister(this)
        collectJob?.cancel()
        collectJob = null
        attachedScope?.cancel()
        attachedScope = null
        if (receiverRegistered) {
            try {
                context.applicationContext.unregisterReceiver(updateReceiver)
            } catch (_: IllegalArgumentException) {
            }
            receiverRegistered = false
        }
    }

    private fun syncMotionState() {
        val controller = shakeController ?: return
        controller.enableShakeBounce = currentSettings.shakeToMove
        controller.enableSpatialParallax = currentSettings.spatialParallax
        if (currentSettings.shakeToMove || currentSettings.spatialParallax) {
            controller.start()
        } else {
            controller.resetToCenter()
            controller.stop()
        }
    }

    private fun registerAppropriateTickRate() {
        val faceId = overrideFaceId ?: currentSettings.activeFaceId
        val face = ClockCatalog.findById(faceId)
        val alertBurstActive = currentSettings.showEdgeGlow && System.currentTimeMillis() < alertUntilMillis
        val needsSeconds = currentSettings.effectiveShowSeconds() && face.supportsSeconds
        val needsSmooth = alertBurstActive || (currentSettings.effectiveSmoothAnimation() && face.supportsSeconds)
        scheduler.register(
            this,
            needsPerSecond = needsSeconds,
            needsSmooth = needsSmooth
        )
    }

    override fun onClockTick(nowMillis: Long, batteryPercent: Int, isCharging: Boolean) {
        val wasBurst = this.nowMillis < alertUntilMillis
        this.nowMillis = nowMillis
        this.batteryPercent = batteryPercent
        this.isCharging = isCharging
        // Automatically downgrade back to 1m / 1Hz as soon as 10s notification burst expires
        if (wasBurst && nowMillis >= alertUntilMillis) {
            registerAppropriateTickRate()
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        renderer.draw(
            canvas = canvas,
            width = width.toFloat(),
            height = height.toFloat(),
            nowMillis = nowMillis,
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            settings = currentSettings,
            faceId = overrideFaceId ?: currentSettings.activeFaceId,
            isPreviewCard = isPreviewCard,
            applyBrightnessDim = applyBrightnessDim,
            motionX = motionX,
            motionY = motionY,
            motionTiltDeg = motionTiltDeg,
            nowPlaying = nowPlaying,
            weatherLabel = weatherLabel,
            alertUntilMillis = alertUntilMillis
        )
    }
}
