package com.monoclock.screensaver.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.monoclock.screensaver.data.ClockSettings
import com.monoclock.screensaver.data.WeatherSolarRepository
import com.monoclock.screensaver.engine.ClockFaceRenderer
import com.monoclock.screensaver.engine.ClockTickScheduler
import com.monoclock.screensaver.engine.ShakeMotionController
import com.monoclock.screensaver.service.MediaStateRepository

data class LiveTickSnapshot(
    val nowMillis: Long,
    val batteryPercent: Int,
    val isCharging: Boolean
)

/**
 * Lifecycle-aware shared Compose state subscription to ClockTickScheduler.
 * Automatically unregisters ALL timers (including 30fps gallery animations)
 * the moment the app is minimized or screen turns off (ON_PAUSE / ON_STOP).
 */
@Composable
fun rememberLiveClockTick(
    needsPerSecond: Boolean,
    needsSmooth: Boolean = false
): LiveTickSnapshot {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scheduler = remember(context) { ClockTickScheduler.getInstance(context) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var batteryPercent by remember { mutableIntStateOf(100) }
    var isCharging by remember { mutableStateOf(false) }

    DisposableEffect(scheduler, lifecycleOwner, needsPerSecond, needsSmooth) {
        val listener = object : ClockTickScheduler.Listener {
            override fun onClockTick(ts: Long, bat: Int, chg: Boolean) {
                nowMillis = ts
                batteryPercent = bat
                isCharging = chg
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> scheduler.register(
                    listener,
                    needsPerSecond = needsPerSecond,
                    needsSmooth = needsSmooth
                )
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> scheduler.unregister(listener)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            scheduler.register(
                listener,
                needsPerSecond = needsPerSecond,
                needsSmooth = needsSmooth
            )
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            scheduler.unregister(listener)
        }
    }

    return LiveTickSnapshot(nowMillis, batteryPercent, isCharging)
}

@Composable
fun ClockFaceCanvasPreview(
    faceId: String,
    settings: ClockSettings,
    tick: LiveTickSnapshot,
    isPreviewCard: Boolean,
    modifier: Modifier = Modifier,
    enableShake: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val renderer = remember { ClockFaceRenderer() }

    val nowPlaying by MediaStateRepository.nowPlaying.collectAsState()
    val alertUntil by MediaStateRepository.alertPulseUntilMillis.collectAsState()
    val weather by WeatherSolarRepository.weather.collectAsState()

    LaunchedEffect(settings.showWeatherPill, isPreviewCard) {
        if (!isPreviewCard && settings.showWeatherPill) {
            WeatherSolarRepository.refreshIfStale(context)
        }
    }

    var motionX by remember { mutableFloatStateOf(0f) }
    var motionY by remember { mutableFloatStateOf(0f) }
    var motionTiltDeg by remember { mutableFloatStateOf(0f) }

    val shakeController = remember(context, enableShake) {
        if (enableShake) {
            ShakeMotionController(context) { ox, oy, tilt ->
                motionX = ox
                motionY = oy
                motionTiltDeg = tilt
            }
        } else {
            null
        }
    }

    val motionEnabled = enableShake && (settings.shakeToMove || settings.spatialParallax)
    DisposableEffect(shakeController, lifecycleOwner, motionEnabled, settings.shakeToMove, settings.spatialParallax) {
        shakeController?.enableShakeBounce = settings.shakeToMove
        shakeController?.enableSpatialParallax = settings.spatialParallax
        val observer = LifecycleEventObserver { _, event ->
            if (!motionEnabled) return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_RESUME -> shakeController?.start()
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> shakeController?.stop()
                else -> Unit
            }
        }
        if (motionEnabled) {
            lifecycleOwner.lifecycle.addObserver(observer)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                shakeController?.start()
            }
        } else {
            shakeController?.resetToCenter()
            shakeController?.stop()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            shakeController?.stop()
        }
    }

    Canvas(
        modifier = modifier.onSizeChanged { sz ->
            shakeController?.updateBounds(sz.width.toFloat(), sz.height.toFloat())
        }
    ) {
        drawIntoCanvas { canvas ->
            renderer.draw(
                canvas = canvas.nativeCanvas,
                width = size.width,
                height = size.height,
                nowMillis = tick.nowMillis,
                batteryPercent = tick.batteryPercent,
                isCharging = tick.isCharging,
                settings = settings,
                faceId = faceId,
                isPreviewCard = isPreviewCard,
                applyBrightnessDim = false,
                motionX = motionX,
                motionY = motionY,
                motionTiltDeg = motionTiltDeg,
                nowPlaying = if (isPreviewCard) null else nowPlaying,
                weatherLabel = if (isPreviewCard) null else weather.label,
                alertUntilMillis = if (isPreviewCard) 0L else alertUntil
            )
        }
    }
}
