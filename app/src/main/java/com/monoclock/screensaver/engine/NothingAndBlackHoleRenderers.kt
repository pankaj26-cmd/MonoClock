package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import kotlin.math.cos
import kotlin.math.sin

internal object NothingAndBlackHoleRenderers {

    fun drawNothingUi(
        variant: Int,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy
        val style = variant % 5
        val dotStep = u * 0.022f
        val dotR = dotStep * 0.38f

        when (style) {
            0 -> {
                // Glyph Bar + Dot Matrix Stack
                p.drawTopDate(canvas, s, 0.13f)
                val barW = u * 0.58f
                val barH = u * 0.022f
                val barY = cy - u * 0.30f
                p.rectF.set(cx - barW * 0.5f, barY, cx + barW * 0.5f, barY + barH)
                p.fillPaint.color = Color.argb(45, 255, 255, 255)
                canvas.drawRoundRect(p.rectF, barH * 0.5f, barH * 0.5f, p.fillPaint)
                val frac = if (s.showSeconds) (s.continuousSecond / 60f) else (s.minute / 60f)
                p.rectF2.set(p.rectF.left, barY, p.rectF.left + barW * frac.coerceIn(0.05f, 1f), barY + barH)
                p.fillPaint.color = s.accentColor
                canvas.drawRoundRect(p.rectF2, barH * 0.5f, barH * 0.5f, p.fillPaint)

                p.drawDotMatrixString(canvas, s.hhStr, cx, cy - u * 0.10f, dotStep * 1.25f, dotR * 1.25f, Color.WHITE)
                p.drawDotMatrixString(canvas, s.mmStr, cx, cy + u * 0.16f, dotStep * 1.25f, dotR * 1.25f, Color.WHITE)
            }
            1 -> {
                // Essential Circle + Red Dot Counter
                val r = u * 0.36f
                val totalDots = 36
                val lit = ((if (s.showSeconds) s.continuousSecond else s.minute.toFloat()) / 60f * totalDots).toInt()
                for (i in 0 until totalDots) {
                    val rad = Math.toRadians((i.toDouble() / totalDots) * 360.0 - 90.0)
                    p.fillPaint.color = if (i <= lit) s.accentColor else Color.argb(45, 255, 255, 255)
                    canvas.drawCircle(cx + (r * cos(rad)).toFloat(), cy + (r * sin(rad)).toFloat(), (u * 0.011f).coerceAtLeast(1.8f), p.fillPaint)
                }
                p.drawDotMatrixString(canvas, "${s.hhStr}:${s.mmStr}", cx, cy, dotStep * 0.92f, dotR * 0.92f, Color.WHITE)
                p.drawTopDate(canvas, s, 0.13f)
            }
            2 -> {
                // Glyph Arc + Bold Telemetry
                val r = u * 0.33f
                p.strokePaint.color = Color.argb(45, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.018f).coerceAtLeast(2.4f)
                p.rectF.set(cx - r, cy - r, cx + r, cy + r)
                canvas.drawArc(p.rectF, 135f, 270f, false, p.strokePaint)

                val sweep = 270f * ((if (s.showSeconds) s.continuousSecond else s.minute.toFloat()) / 60f)
                p.strokePaint.color = s.accentColor
                canvas.drawArc(p.rectF, 135f, sweep.coerceAtLeast(6f), false, p.strokePaint)

                p.textPaint.typeface = p.monoBold
                p.textPaint.textSize = u * 0.145f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.04f, p.textPaint)
                if (s.showDate) {
                    p.textPaint.textSize = u * 0.032f
                    p.textPaint.color = Color.argb(165, 255, 255, 255)
                    canvas.drawText(s.dateUpper, cx, cy + u * 0.13f, p.textPaint)
                }
            }
            3 -> {
                // Binary / Hardware Matrix Grid + Corner Card
                val cardW = u * 0.68f
                val cardH = u * 0.44f
                p.rectF.set(cx - cardW * 0.5f, cy - cardH * 0.5f, cx + cardW * 0.5f, cy + cardH * 0.5f)
                p.cardPaint.color = Color.parseColor("#0F1014")
                canvas.drawRoundRect(p.rectF, u * 0.06f, u * 0.06f, p.cardPaint)
                p.strokePaint.color = Color.argb(65, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.5f
                canvas.drawRoundRect(p.rectF, u * 0.06f, u * 0.06f, p.strokePaint)

                p.drawDotMatrixString(canvas, "${s.hhStr}:${s.mmStr}", cx, cy - u * 0.04f, dotStep * 0.90f, dotR * 0.90f, Color.WHITE)
                // Bottom Nothing red status pill
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(cx - u * 0.14f, cy + u * 0.13f, (u * 0.012f).coerceAtLeast(2f), p.fillPaint)
                p.textPaint.typeface = p.monoBold
                p.textPaint.textSize = u * 0.032f
                p.textPaint.color = Color.argb(190, 255, 255, 255)
                p.textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(if (s.showSeconds) "OS(${variant + 1}) • ${s.ssStr}S" else "NOTHING OS", cx - u * 0.10f, cy + u * 0.142f, p.textPaint)
            }
            else -> {
                // Diagonal Glyph Strip + Dot Radar
                val r = u * 0.28f
                p.strokePaint.color = Color.argb(40, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.4f
                canvas.drawCircle(cx, cy - u * 0.08f, r, p.strokePaint)
                val rad = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                p.strokePaint.color = s.accentColor
                p.strokePaint.strokeWidth = (u * 0.012f).coerceAtLeast(2f)
                canvas.drawLine(cx, cy - u * 0.08f, cx + (r * cos(rad)).toFloat(), cy - u * 0.08f + (r * sin(rad)).toFloat(), p.strokePaint)
                p.drawDotMatrixString(canvas, "${s.hhStr}:${s.mmStr}", cx, cy + u * 0.28f, dotStep * 0.85f, dotR * 0.85f, Color.WHITE)
                p.drawTopDate(canvas, s, 0.12f)
            }
        }
        p.drawFooterInfo(canvas, s, 0.90f, includeDate = style == 3)
    }

    fun drawBlackHole(
        variant: Int,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy
        val style = variant % 5
        val r = u * (0.19f + (variant % 3) * 0.025f)
        val spin = (s.continuousSecond * (8f + (variant % 4) * 3f)) % 360f

        when (style) {
            0 -> {
                // Gargantua Tilted Accretion Disk + Photon Ring
                p.fillPaint.shader = RadialGradient(
                    cx, cy, r * 2.1f,
                    intArrayOf(Color.TRANSPARENT, Color.argb(135, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)), Color.TRANSPARENT),
                    floatArrayOf(0.42f, 0.62f, 1.0f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r * 2.1f, p.fillPaint)
                p.fillPaint.shader = null

                // Back horizontal accretion disk
                canvas.save()
                canvas.rotate(-14f + (variant % 5) * 4f, cx, cy)
                p.strokePaint.color = s.accentColor
                p.strokePaint.strokeWidth = (u * 0.024f).coerceAtLeast(3f)
                p.rectF.set(cx - r * 2.1f, cy - r * 0.42f, cx + r * 2.1f, cy + r * 0.42f)
                canvas.drawArc(p.rectF, 180f, 180f, false, p.strokePaint)
                canvas.restore()

                // Pure black shadow void
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(cx, cy, r, p.fillPaint)
                p.strokePaint.color = Color.argb(200, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.006f).coerceAtLeast(1.3f)
                canvas.drawCircle(cx, cy, r, p.strokePaint)

                // Front accretion disk sweeping in front of void
                canvas.save()
                canvas.rotate(-14f + (variant % 5) * 4f, cx, cy)
                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = (u * 0.016f).coerceAtLeast(2.2f)
                canvas.drawArc(p.rectF, 0f, 180f, false, p.strokePaint)
                canvas.restore()

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.088f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.34f, p.textPaint)
            }
            1 -> {
                // Quasar Twin Relativistic Polar Jets
                val jetLen = u * 0.40f
                p.strokePaint.shader = RadialGradient(
                    cx, cy, jetLen,
                    intArrayOf(Color.WHITE, s.accentColor, Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                p.strokePaint.strokeWidth = (u * 0.022f).coerceAtLeast(2.8f)
                val jetTilt = Math.toRadians(-75.0 + (variant % 4) * 8.0)
                canvas.drawLine(
                    cx - (jetLen * cos(jetTilt)).toFloat(), cy - (jetLen * sin(jetTilt)).toFloat(),
                    cx + (jetLen * cos(jetTilt)).toFloat(), cy + (jetLen * sin(jetTilt)).toFloat(),
                    p.strokePaint
                )
                p.strokePaint.shader = null

                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(cx, cy, r, p.fillPaint)
                p.strokePaint.color = s.accentColor
                p.strokePaint.strokeWidth = (u * 0.012f).coerceAtLeast(2f)
                canvas.drawCircle(cx, cy, r * 1.05f, p.strokePaint)

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.088f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.03f, p.textPaint)
            }
            2 -> {
                // Warped Spacetime Gravitational Lens Rings
                for (ring in 1..4) {
                    val rr = r * (0.95f + ring * 0.25f)
                    p.strokePaint.color = Color.argb(180 - ring * 35, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                    p.strokePaint.strokeWidth = (u * (0.010f - ring * 0.0018f)).coerceAtLeast(1.1f)
                    canvas.drawCircle(cx, cy, rr, p.strokePaint)
                }
                // Orbiting captured star debris
                for (d in 0 until 6) {
                    val rad = Math.toRadians(spin + d * 60.0)
                    val rr = r * (1.15f + (d % 3) * 0.22f)
                    p.fillPaint.color = if (d % 2 == 0) Color.WHITE else s.accentColor
                    canvas.drawCircle(cx + (rr * cos(rad)).toFloat(), cy + (rr * sin(rad)).toFloat(), (u * 0.009f).coerceAtLeast(1.6f), p.fillPaint)
                }
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(cx, cy, r * 0.92f, p.fillPaint)
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.082f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.028f, p.textPaint)
            }
            3 -> {
                // Rotating Doppler Sweep Singularity
                canvas.save()
                canvas.rotate(spin, cx, cy)
                p.strokePaint.strokeWidth = (u * 0.028f).coerceAtLeast(3.5f)
                p.strokePaint.shader = SweepGradient(
                    cx, cy,
                    intArrayOf(Color.TRANSPARENT, s.accentColor, Color.WHITE, Color.TRANSPARENT),
                    null
                )
                canvas.drawCircle(cx, cy, r * 1.15f, p.strokePaint)
                p.strokePaint.shader = null
                canvas.restore()

                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(cx, cy, r, p.fillPaint)
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.088f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.03f, p.textPaint)
            }
            else -> {
                // Schwarzschild Grid & Event Void
                val gridSpan = u * 0.38f
                p.strokePaint.color = Color.argb(38, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.2f
                for (g in -3..3) {
                    val off = g * (gridSpan / 3f)
                    canvas.drawLine(cx - gridSpan, cy + off, cx + gridSpan, cy + off, p.strokePaint)
                    canvas.drawLine(cx + off, cy - gridSpan, cx + off, cy + gridSpan, p.strokePaint)
                }
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(cx, cy, r * 1.05f, p.fillPaint)
                p.strokePaint.color = s.accentColor
                p.strokePaint.strokeWidth = (u * 0.012f).coerceAtLeast(2f)
                canvas.drawCircle(cx, cy, r * 1.05f, p.strokePaint)

                p.textPaint.typeface = p.monoBold
                p.textPaint.textSize = u * 0.085f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.028f, p.textPaint)
            }
        }
        p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
    }
}
