package com.monoclock.screensaver.engine

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Choreographer
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Low-power accelerometer shake detector + subtle spatial tilt parallax + bounce physics.
 *
 * Battery guarantees:
 * - Sensor listener is ONLY registered while the screensaver/preview View is visible.
 * - Choreographer frame loop runs ONLY while actively moving after a shake or tilt shift,
 *   and stops completely (0fps) once settled.
 */
class ShakeMotionController(
    context: Context,
    private val onPositionChanged: (offsetX: Float, offsetY: Float, tiltDeg: Float) -> Unit
) : SensorEventListener, Choreographer.FrameCallback {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isStarted = false
    private var isAnimating = false
    private var lastFrameNanos = 0L

    private var gravityX = 0f
    private var gravityY = 0f
    private var gravityZ = 0f
    private var gravityInitialized = false

    var enableShakeBounce: Boolean = true
    var enableSpatialParallax: Boolean = true

    private var posX = 0f
    private var posY = 0f
    private var velX = 0f
    private var velY = 0f
    private var tiltDeg = 0f
    private var tiltVel = 0f

    private var targetParallaxX = 0f
    private var targetParallaxY = 0f
    private var curParallaxX = 0f
    private var curParallaxY = 0f

    private var maxOffsetX = 180f
    private var maxOffsetY = 340f
    private var maxParallax = 24f
    private var lastShakeImpulseMillis = 0L

    fun updateBounds(viewWidth: Float, viewHeight: Float) {
        if (viewWidth <= 0f || viewHeight <= 0f) return
        maxOffsetX = viewWidth * 0.21f
        maxOffsetY = viewHeight * 0.23f
        maxParallax = (viewWidth * 0.022f).coerceIn(10f, 28f)
        posX = posX.coerceIn(-maxOffsetX, maxOffsetX)
        posY = posY.coerceIn(-maxOffsetY, maxOffsetY)
    }

    fun start() {
        if (isStarted || accelerometer == null || sensorManager == null) return
        gravityInitialized = false
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
        isStarted = true
    }

    fun stop() {
        if (!isStarted) return
        sensorManager?.unregisterListener(this)
        isStarted = false
        stopAnimation()
    }

    fun resetToCenter() {
        posX = 0f
        posY = 0f
        velX = 0f
        velY = 0f
        tiltDeg = 0f
        tiltVel = 0f
        targetParallaxX = 0f
        targetParallaxY = 0f
        curParallaxX = 0f
        curParallaxY = 0f
        stopAnimation()
        onPositionChanged(0f, 0f, 0f)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        if (!gravityInitialized) {
            gravityX = x
            gravityY = y
            gravityZ = z
            gravityInitialized = true
            return
        }

        val alpha = 0.80f
        gravityX = alpha * gravityX + (1f - alpha) * x
        gravityY = alpha * gravityY + (1f - alpha) * y
        gravityZ = alpha * gravityZ + (1f - alpha) * z

        // Subtle spatial depth shift from gentle phone tilt (uses same accelerometer, zero extra cost)
        if (enableSpatialParallax) {
            val nextPx = ((-gravityX / 9.81f) * maxParallax).coerceIn(-maxParallax, maxParallax)
            val nextPy = (((gravityY - 4.5f) / 9.81f) * maxParallax).coerceIn(-maxParallax, maxParallax)
            if (abs(nextPx - targetParallaxX) > 1.2f || abs(nextPy - targetParallaxY) > 1.2f) {
                targetParallaxX = nextPx
                targetParallaxY = nextPy
                startAnimation()
            }
        } else {
            targetParallaxX = 0f
            targetParallaxY = 0f
        }

        if (!enableShakeBounce) return

        val linX = x - gravityX
        val linY = y - gravityY
        val linZ = z - gravityZ
        val mag = sqrt(linX * linX + linY * linY + linZ * linZ)

        if (mag > 2.6f) {
            val now = System.currentTimeMillis()
            if (now - lastShakeImpulseMillis > 45L) {
                lastShakeImpulseMillis = now
                val impulseScale = 230f
                velX = (velX + (-linX * impulseScale)).coerceIn(-2200f, 2200f)
                velY = (velY + (linY * impulseScale) + (linZ * 75f)).coerceIn(-2400f, 2400f)
                tiltVel = (tiltVel + (-linX * 9.5f)).coerceIn(-90f, 90f)
                startAnimation()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun startAnimation() {
        if (isAnimating) return
        isAnimating = true
        lastFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(this)
    }

    private fun stopAnimation() {
        if (!isAnimating) return
        isAnimating = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!isAnimating) return
        if (lastFrameNanos == 0L) {
            lastFrameNanos = frameTimeNanos
            Choreographer.getInstance().postFrameCallback(this)
            return
        }

        val dt = ((frameTimeNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastFrameNanos = frameTimeNanos

        posX += velX * dt
        posY += velY * dt

        val restitution = 0.78f
        if (posX > maxOffsetX) {
            posX = maxOffsetX
            velX = -abs(velX) * restitution
            tiltVel -= 18f
        } else if (posX < -maxOffsetX) {
            posX = -maxOffsetX
            velX = abs(velX) * restitution
            tiltVel += 18f
        }

        if (posY > maxOffsetY) {
            posY = maxOffsetY
            velY = -abs(velY) * restitution
        } else if (posY < -maxOffsetY) {
            posY = -maxOffsetY
            velY = abs(velY) * restitution
        }

        val friction = 0.945f
        velX *= friction
        velY *= friction

        tiltDeg += tiltVel * dt
        tiltVel = (tiltVel - tiltDeg * 24f * dt) * 0.90f
        tiltDeg = tiltDeg.coerceIn(-12f, 12f)

        // Ease spatial parallax smoothly
        curParallaxX += (targetParallaxX - curParallaxX) * 0.16f
        curParallaxY += (targetParallaxY - curParallaxY) * 0.16f

        onPositionChanged(posX + curParallaxX, posY + curParallaxY, tiltDeg)

        val shakeMoving = abs(velX) > 4f || abs(velY) > 4f || abs(tiltDeg) > 0.15f || abs(tiltVel) > 0.5f
        val parallaxMoving = abs(targetParallaxX - curParallaxX) > 0.35f || abs(targetParallaxY - curParallaxY) > 0.35f

        if (shakeMoving || parallaxMoving) {
            Choreographer.getInstance().postFrameCallback(this)
        } else {
            velX = 0f
            velY = 0f
            tiltDeg = 0f
            tiltVel = 0f
            curParallaxX = targetParallaxX
            curParallaxY = targetParallaxY
            onPositionChanged(posX + curParallaxX, posY + curParallaxY, 0f)
            stopAnimation()
        }
    }
}
