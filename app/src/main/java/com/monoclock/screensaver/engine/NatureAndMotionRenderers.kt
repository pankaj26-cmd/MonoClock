package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal object NatureAndMotionRenderers {

    fun drawClouds(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy
        val drift = (sin(s.continuousSecond * 0.45 + variant) * u * 0.06f).toFloat()

        // Optional moon/sun behind clouds on even variants
        if (variant % 2 == 0) {
            p.fillPaint.color = Color.argb(190, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
            canvas.drawCircle(cx + u * 0.14f, cy - u * 0.24f, u * 0.085f, p.fillPaint)
        }

        // Crisp time above or between clouds
        p.textPaint.typeface = p.sansBold
        p.textPaint.textSize = u * 0.145f
        p.textPaint.color = Color.WHITE
        p.textPaint.textAlign = Paint.Align.CENTER
        val timeY = if (variant % 3 == 0) cy - u * 0.08f else s.height * 0.26f + s.shiftY
        canvas.drawText("${s.hhStr}:${s.mmStr}", cx, timeY, p.textPaint)

        // Multi-layered drifting clouds
        drawCloudCluster(canvas, cx - u * 0.14f + drift, cy + u * 0.12f, u * 0.095f, Color.argb(200, 225, 232, 245), p)
        drawCloudCluster(canvas, cx + u * 0.16f - drift * 0.7f, cy + u * 0.18f, u * 0.075f, Color.argb(150, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)), p)
        if (variant % 4 == 1) {
            // Subtle raindrop streaks or lightning zig-zag
            val flash = (s.continuousSecond % 4f) < 0.25f
            if (flash) {
                p.strokePaint.color = Color.parseColor("#FFD166")
                p.strokePaint.strokeWidth = 2.5f
                p.path.reset()
                p.path.moveTo(cx, cy + u * 0.18f)
                p.path.lineTo(cx - u * 0.04f, cy + u * 0.25f)
                p.path.lineTo(cx + u * 0.02f, cy + u * 0.26f)
                p.path.lineTo(cx - u * 0.03f, cy + u * 0.34f)
                canvas.drawPath(p.path, p.strokePaint)
            }
        }
        p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
    }

    fun drawWater(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy
        val style = variant % 4

        p.textPaint.typeface = p.sansBold
        p.textPaint.textSize = u * 0.145f
        p.textPaint.color = Color.WHITE
        p.textPaint.textAlign = Paint.Align.CENTER

        when (style) {
            0, 1 -> {
                // Flowing layered sinusoidal water waves
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.29f + s.shiftY, p.textPaint)
                val baseY = cy + u * 0.10f
                for (layer in 0..2) {
                    p.path.reset()
                    val yOff = baseY + layer * u * 0.055f
                    val amp = u * (0.028f - layer * 0.004f)
                    val phase = s.continuousSecond * (2.0 + layer * 0.7) + variant
                    val left = s.width * 0.06f
                    val right = s.width * 0.94f
                    val steps = 32
                    for (i in 0..steps) {
                        val frac = i / steps.toFloat()
                        val x = left + frac * (right - left)
                        val y = yOff + (sin(frac * Math.PI * 3.0 + phase) * amp).toFloat()
                        if (i == 0) p.path.moveTo(x, y) else p.path.lineTo(x, y)
                    }
                    p.strokePaint.color = Color.argb(215 - layer * 50, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                    p.strokePaint.strokeWidth = (u * 0.011f).coerceAtLeast(1.8f)
                    canvas.drawPath(p.path, p.strokePaint)
                }
            }
            2 -> {
                // Concentric expanding pond ripples
                val rippleCy = cy + u * 0.04f
                val t = (s.continuousSecond % 3f) / 3f
                for (r in 0..3) {
                    val f = (t + r * 0.25f) % 1f
                    val rr = u * (0.08f + f * 0.34f)
                    p.strokePaint.color = Color.argb(((1f - f) * 200).toInt(), Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                    p.strokePaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.4f)
                    p.rectF.set(cx - rr, rippleCy - rr * 0.55f, cx + rr, rippleCy + rr * 0.55f)
                    canvas.drawOval(p.rectF, p.strokePaint)
                }
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.26f + s.shiftY, p.textPaint)
            }
            else -> {
                // Falling waterfall streams
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.28f + s.shiftY, p.textPaint)
                val fall = (s.continuousSecond * 0.6f) % 1f
                p.strokePaint.strokeCap = Paint.Cap.ROUND
                for (col in -2..2) {
                    val x = cx + col * u * 0.08f
                    val yStart = cy + u * 0.02f + ((fall + (col + 2) * 0.19f) % 1f) * u * 0.16f
                    p.strokePaint.color = Color.argb(170, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                    p.strokePaint.strokeWidth = (u * 0.009f).coerceAtLeast(1.6f)
                    canvas.drawLine(x, yStart, x, yStart + u * 0.12f, p.strokePaint)
                }
            }
        }
        p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
    }

    fun drawSports(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy
        val style = variant % 5

        p.drawTopDate(canvas, s, 0.13f)
        p.textPaint.typeface = p.sansCondensed
        p.textPaint.textSize = u * 0.165f
        p.textPaint.color = Color.WHITE
        p.textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.28f + s.shiftY, p.textPaint)

        val arenaCy = cy + u * 0.12f
        val r = u * 0.24f

        when (style) {
            0 -> {
                // Football / Basketball bouncing ball over pitch line
                val bounce = abs(sin(s.continuousSecond * 2.8))
                val ballY = arenaCy + u * 0.10f - (bounce * u * 0.18).toFloat()
                p.strokePaint.color = Color.argb(80, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.6f
                canvas.drawLine(cx - u * 0.30f, arenaCy + u * 0.13f, cx + u * 0.30f, arenaCy + u * 0.13f, p.strokePaint)

                p.fillPaint.color = s.accentColor
                canvas.drawCircle(cx, ballY, u * 0.055f, p.fillPaint)
                p.strokePaint.color = Color.BLACK
                p.strokePaint.strokeWidth = 1.8f
                canvas.drawLine(cx - u * 0.045f, ballY, cx + u * 0.045f, ballY, p.strokePaint)
            }
            1 -> {
                // Archery / Bullseye concentric target with sweeping marker
                for (ring in 1..3) {
                    p.strokePaint.color = if (ring == 1) s.accentColor else Color.argb(90, 255, 255, 255)
                    p.strokePaint.strokeWidth = 2f
                    canvas.drawCircle(cx, arenaCy, r * (ring / 3f), p.strokePaint)
                }
                val ang = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(cx + (r * 0.66f * cos(ang)).toFloat(), arenaCy + (r * 0.66f * sin(ang)).toFloat(), u * 0.018f, p.fillPaint)
            }
            2 -> {
                // F1 / Track Telemetry Oval with racing dot
                val rx = u * 0.34f
                val ry = u * 0.13f
                p.strokePaint.color = Color.argb(75, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.018f).coerceAtLeast(2.4f)
                p.rectF.set(cx - rx, arenaCy - ry, cx + rx, arenaCy + ry)
                canvas.drawOval(p.rectF, p.strokePaint)

                val rad = Math.toRadians(s.continuousSecond * 12.0 - 90.0)
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(cx + (rx * cos(rad)).toFloat(), arenaCy + (ry * sin(rad)).toFloat(), u * 0.022f, p.fillPaint)
            }
            3 -> {
                // Cricket stumps / Tennis net symmetry + flying ball
                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = 2.4f
                for (st in -1..1) {
                    val sx = cx + st * u * 0.035f
                    canvas.drawLine(sx, arenaCy - u * 0.06f, sx, arenaCy + u * 0.10f, p.strokePaint)
                }
                canvas.drawLine(cx - u * 0.045f, arenaCy - u * 0.06f, cx + u * 0.045f, arenaCy - u * 0.06f, p.strokePaint)
                val bx = cx + (sin(s.continuousSecond * 3.0) * u * 0.24).toFloat()
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(bx, arenaCy - u * 0.02f, u * 0.022f, p.fillPaint)
            }
            else -> {
                // Swim lanes / Boxing ring pulsing progress bars
                for (lane in 0..3) {
                    val y = arenaCy - u * 0.06f + lane * u * 0.055f
                    p.strokePaint.color = Color.argb(45, 255, 255, 255)
                    p.strokePaint.strokeWidth = 2f
                    canvas.drawLine(cx - u * 0.30f, y, cx + u * 0.30f, y, p.strokePaint)
                    val pos = ((s.continuousSecond * (0.18f + lane * 0.04f)) % 1f)
                    p.fillPaint.color = if (lane == 1) s.accentColor else Color.WHITE
                    canvas.drawCircle(cx - u * 0.28f + pos * u * 0.56f, y, u * 0.014f, p.fillPaint)
                }
            }
        }
        p.drawFooterInfo(canvas, s, 0.90f)
    }

    fun drawRunnerOrWalker(
        isRunning: Boolean,
        variant: Int,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy

        p.drawTopDate(canvas, s, 0.13f)
        p.textPaint.typeface = p.sansBold
        p.textPaint.textSize = u * 0.155f
        p.textPaint.color = Color.WHITE
        p.textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.29f + s.shiftY, p.textPaint)

        val figCy = cy + u * 0.11f
        val sc = u * 0.13f
        val freq = if (isRunning) 6.5 else 3.2
        val phase = s.continuousSecond * freq + variant
        val stride = sin(phase).toFloat()
        val bob = if (isRunning) abs(cos(phase)).toFloat() * sc * 0.14f else abs(sin(phase)).toFloat() * sc * 0.06f
        val lean = if (isRunning) 0.28f else 0.06f

        // Ground / track line
        p.strokePaint.color = Color.argb(65, 255, 255, 255)
        p.strokePaint.strokeWidth = 1.6f
        canvas.drawLine(cx - u * 0.34f, figCy + sc * 0.96f, cx + u * 0.34f, figCy + sc * 0.96f, p.strokePaint)

        // Speed lines behind runner
        if (isRunning) {
            p.strokePaint.color = Color.argb(120, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
            p.strokePaint.strokeWidth = 1.6f
            canvas.drawLine(cx - sc * 1.45f, figCy - sc * 0.30f, cx - sc * 0.70f, figCy - sc * 0.30f, p.strokePaint)
            canvas.drawLine(cx - sc * 1.25f, figCy + sc * 0.05f, cx - sc * 0.65f, figCy + sc * 0.05f, p.strokePaint)
        }

        val hipX = cx
        val hipY = figCy + sc * 0.10f - bob
        val shX = hipX + sc * lean
        val shY = hipY - sc * 0.68f

        // Head
        p.fillPaint.color = Color.WHITE
        canvas.drawCircle(shX + sc * 0.10f, shY - sc * 0.28f, sc * 0.20f, p.fillPaint)

        // Torso
        p.strokePaint.color = Color.WHITE
        p.strokePaint.strokeWidth = (sc * 0.16f).coerceAtLeast(2.4f)
        p.strokePaint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(hipX, hipY, shX, shY, p.strokePaint)

        // Swinging arms
        val armAmp = if (isRunning) 0.58f else 0.30f
        p.strokePaint.color = s.accentColor
        p.strokePaint.strokeWidth = (sc * 0.11f).coerceAtLeast(2f)
        canvas.drawLine(shX, shY, shX + stride * sc * armAmp, shY + sc * 0.45f, p.strokePaint)
        canvas.drawLine(shX, shY, shX - stride * sc * armAmp, shY + sc * 0.45f, p.strokePaint)

        // Striding legs
        val legAmp = if (isRunning) 0.78f else 0.44f
        p.strokePaint.color = Color.WHITE
        p.strokePaint.strokeWidth = (sc * 0.13f).coerceAtLeast(2.2f)
        val knee1X = hipX + stride * sc * legAmp * 0.55f
        val knee1Y = hipY + sc * 0.45f
        canvas.drawLine(hipX, hipY, knee1X, knee1Y, p.strokePaint)
        canvas.drawLine(knee1X, knee1Y, knee1X + stride * sc * legAmp * 0.35f, figCy + sc * 0.94f, p.strokePaint)

        val knee2X = hipX - stride * sc * legAmp * 0.55f
        val knee2Y = hipY + sc * 0.45f
        canvas.drawLine(hipX, hipY, knee2X, knee2Y, p.strokePaint)
        canvas.drawLine(knee2X, knee2Y, knee2X - stride * sc * legAmp * 0.35f, figCy + sc * 0.94f, p.strokePaint)

        p.drawFooterInfo(canvas, s, 0.90f)
    }

    private fun drawCloudCluster(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        color: Int,
        p: ClockCanvasPrimitives
    ) {
        p.fillPaint.color = color
        canvas.drawCircle(cx, cy, r, p.fillPaint)
        canvas.drawCircle(cx - r * 0.82f, cy + r * 0.20f, r * 0.72f, p.fillPaint)
        canvas.drawCircle(cx + r * 0.84f, cy + r * 0.18f, r * 0.76f, p.fillPaint)
        canvas.drawCircle(cx - r * 0.32f, cy - r * 0.34f, r * 0.65f, p.fillPaint)
    }
}
