package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared 5-architecture clock layout composer combined with per-variant
 * typographic, frame, and alignment variations so every variant (0..19)
 * in every theme has a distinct clock architecture + artwork composition.
 */
internal object ClockFrameComposer {

    data class ArtPlacement(val artCx: Float, val artCy: Float, val artScale: Float)

    fun drawClockAndGetArtPlacement(
        layoutIdx: Int,
        variantIndex: Int,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ): ArtPlacement {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy
        val tier = (variantIndex / 5) % 4
        val mainTime = if (s.showSeconds) "${s.hhStr}:${s.mmStr}:${s.ssStr}" else "${s.hhStr}:${s.mmStr}"

        drawVariantFrameMotif(variantIndex, canvas, s, p)

        return when (layoutIdx % 5) {
            0 -> {
                // Layout 0: Hero Digital Clock (varies Sans Bold, Condensed, Wireframe, Serif across tiers 0..3)
                p.drawTopDate(canvas, s, 0.125f)
                val ty = s.height * 0.275f + s.shiftY
                val ts = if (s.showSeconds) u * 0.122f else u * 0.155f
                when (tier) {
                    1 -> {
                        p.drawMultiLineWireframeText(canvas, mainTime, cx, ty, ts * 1.05f, s.accentColor, p.sansCondensed)
                    }
                    2 -> {
                        p.textPaint.typeface = p.serifBold
                        p.textPaint.textSize = ts
                        p.textPaint.color = Color.WHITE
                        p.textPaint.textAlign = Paint.Align.CENTER
                        canvas.drawText(mainTime, cx, ty, p.textPaint)
                    }
                    3 -> {
                        val step = if (s.showSeconds) u * 0.0155f else u * 0.0195f
                        p.drawDotMatrixString(canvas, mainTime, cx, ty - u * 0.045f, step, step * 0.40f, s.accentColor)
                    }
                    else -> {
                        p.textPaint.typeface = p.sansBold
                        p.textPaint.textSize = ts
                        p.textPaint.color = Color.WHITE
                        p.textPaint.textAlign = Paint.Align.CENTER
                        canvas.drawText(mainTime, cx, ty, p.textPaint)
                    }
                }
                p.drawFooterInfo(canvas, s, 0.90f)
                ArtPlacement(cx, cy + u * 0.12f, 1.0f)
            }

            1 -> {
                // Layout 1: Giant Split Stacked HH / MM framing Center Stage
                val mirrorSplit = tier % 2 == 1
                val wireframeTop = tier >= 2
                val topX = if (mirrorSplit) cx + u * 0.145f else cx - u * 0.145f
                val botX = if (mirrorSplit) cx - u * 0.145f else cx + u * 0.145f
                val topY = s.height * 0.23f + s.shiftY
                val botY = s.height * 0.80f + s.shiftY

                if (wireframeTop) {
                    p.drawMultiLineWireframeText(canvas, s.hhStr, topX, topY, u * 0.21f, Color.WHITE, p.sansCondensed)
                } else {
                    p.textPaint.typeface = p.sansCondensed
                    p.textPaint.textSize = u * 0.21f
                    p.textPaint.textAlign = Paint.Align.CENTER
                    p.textPaint.color = Color.argb(235, 255, 255, 255)
                    canvas.drawText(s.hhStr, topX, topY, p.textPaint)
                }
                p.textPaint.typeface = p.sansCondensed
                p.textPaint.textSize = u * 0.21f
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.color = s.accentColor
                canvas.drawText(s.mmStr, botX, botY, p.textPaint)

                if (s.showSeconds) {
                    p.textPaint.typeface = p.monoBold
                    p.textPaint.textSize = u * 0.055f
                    p.textPaint.color = Color.WHITE
                    canvas.drawText(":${s.ssStr}", botX + (if (mirrorSplit) -u * 0.18f else u * 0.18f), s.height * 0.72f + s.shiftY, p.textPaint)
                }
                if (s.showDate) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.032f
                    p.textPaint.color = Color.argb(165, 255, 255, 255)
                    canvas.drawText(s.dateUpper, if (mirrorSplit) cx - u * 0.12f else cx + u * 0.12f, s.height * 0.17f + s.shiftY, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.91f)
                ArtPlacement(cx, cy, 0.96f)
            }

            2 -> {
                // Layout 2: Analog Chronograph Dial + Digital Readout (high/low & dial ticks vary per tier)
                val dialHigh = tier % 2 == 0
                val dialCy = if (dialHigh) cy - u * 0.155f else cy + u * 0.155f
                val r = u * 0.235f
                val tickCount = if (tier < 2) 24 else 12
                for (i in 0 until tickCount) {
                    val stepDeg = 360.0 / tickCount
                    val rad = Math.toRadians(i * stepDeg - 90.0)
                    val major = tickCount == 12 || i % 2 == 0
                    val inner = r * (if (major) 0.82f else 0.91f)
                    p.strokePaint.color = Color.argb(if (major) 165 else 55, 255, 255, 255)
                    p.strokePaint.strokeWidth = if (major) 2.0f else 1.1f
                    canvas.drawLine(
                        cx + (inner * cos(rad)).toFloat(), dialCy + (inner * sin(rad)).toFloat(),
                        cx + (r * cos(rad)).toFloat(), dialCy + (r * sin(rad)).toFloat(),
                        p.strokePaint
                    )
                }
                if (tier >= 2) {
                    p.strokePaint.color = Color.argb(55, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                    p.strokePaint.strokeWidth = 1.4f
                    canvas.drawCircle(cx, dialCy, r * 1.07f, p.strokePaint)
                }
                p.drawClockHands(canvas, cx, dialCy, r * 0.80f, s, secondColor = s.accentColor)

                p.textPaint.typeface = if (tier % 2 == 0) p.monoBold else p.sansBold
                p.textPaint.textSize = u * 0.048f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                val pillY = if (dialHigh) dialCy + r + u * 0.075f else dialCy - r - u * 0.048f
                canvas.drawText(mainTime, cx, pillY, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
                ArtPlacement(cx, if (dialHigh) cy + u * 0.225f else cy - u * 0.195f, 0.82f)
            }

            3 -> {
                // Layout 3: Framed Hardware Telemetry Card (alignment & border vary by tier)
                val rightAlign = tier % 2 == 1
                val cardL = s.width * 0.115f + s.shiftX
                val cardR = s.width * 0.885f + s.shiftX
                val cardT = if (tier >= 2) s.height * 0.675f + s.shiftY else s.height * 0.11f + s.shiftY
                val cardB = cardT + s.height * 0.205f
                p.rectF.set(cardL, cardT, cardR, cardB)
                p.cardPaint.color = Color.parseColor("#0D1016")
                canvas.drawRoundRect(p.rectF, u * 0.048f, u * 0.048f, p.cardPaint)
                p.strokePaint.color = Color.argb(135, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                p.strokePaint.strokeWidth = 1.6f
                canvas.drawRoundRect(p.rectF, u * 0.048f, u * 0.048f, p.strokePaint)

                // Accent hardware bar inside card
                p.fillPaint.color = s.accentColor
                val barX = if (rightAlign) cardL + u * 0.035f else cardR - u * 0.045f
                p.rectF2.set(barX, cardT + u * 0.032f, barX + u * 0.012f, cardB - u * 0.032f)
                canvas.drawRoundRect(p.rectF2, 4f, 4f, p.fillPaint)

                p.textPaint.typeface = if (tier < 2) p.sansCondensed else p.monoBold
                p.textPaint.textSize = if (s.showSeconds) u * 0.106f else u * 0.132f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = if (rightAlign) Paint.Align.RIGHT else Paint.Align.LEFT
                val textX = if (rightAlign) cardR - u * 0.055f else cardL + u * 0.055f
                canvas.drawText(mainTime, textX, cardT + (cardB - cardT) * 0.60f, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.030f
                    p.textPaint.color = s.accentColor
                    canvas.drawText(s.dateUpper, textX, cardB - u * 0.030f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.91f)
                ArtPlacement(cx, if (tier >= 2) cy - u * 0.13f else cy + u * 0.13f, 0.96f)
            }

            else -> {
                // Layout 4: Artwork Hero Top-Center + Dot-Matrix / Serif / Thin Digital Capsule below
                val timeCy = cy + u * 0.255f
                when (tier) {
                    0, 2 -> {
                        val step = if (s.showSeconds) u * 0.015f else u * 0.019f
                        p.drawDotMatrixString(canvas, mainTime, cx, timeCy, step, step * 0.39f, Color.WHITE, squarePixels = (tier == 2))
                    }
                    1 -> {
                        p.textPaint.typeface = p.serifBold
                        p.textPaint.textSize = if (s.showSeconds) u * 0.112f else u * 0.142f
                        p.textPaint.color = Color.WHITE
                        p.textPaint.textAlign = Paint.Align.CENTER
                        canvas.drawText(mainTime, cx, timeCy + u * 0.04f, p.textPaint)
                    }
                    else -> {
                        p.textPaint.typeface = p.sansLight
                        p.textPaint.textSize = if (s.showSeconds) u * 0.118f else u * 0.150f
                        p.textPaint.color = s.accentColor
                        p.textPaint.textAlign = Paint.Align.CENTER
                        canvas.drawText(mainTime, cx, timeCy + u * 0.042f, p.textPaint)
                    }
                }

                p.strokePaint.color = Color.argb(72, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                p.strokePaint.strokeWidth = (u * 0.006f).coerceAtLeast(1.4f)
                p.rectF.set(cx - u * 0.31f, timeCy - u * 0.115f, cx + u * 0.31f, timeCy + u * 0.115f)
                canvas.drawRoundRect(p.rectF, u * (if (tier % 2 == 0) 0.115f else 0.03f), u * (if (tier % 2 == 0) 0.115f else 0.03f), p.strokePaint)

                p.drawTopDate(canvas, s, 0.115f)
                p.drawFooterInfo(canvas, s, 0.91f)
                ArtPlacement(cx, cy - u * 0.105f, 0.95f)
            }
        }
    }

    private fun drawVariantFrameMotif(
        variantIndex: Int,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy
        when ((variantIndex / 5 + variantIndex) % 4) {
            1 -> {
                val padX = u * 0.39f
                val padY = s.height * 0.40f
                val arm = u * 0.045f
                p.strokePaint.color = Color.argb(85, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                p.strokePaint.strokeWidth = 1.6f
                val corners = listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f)
                for ((sx, sy) in corners) {
                    val x0 = cx + sx * padX
                    val y0 = cy + sy * padY
                    canvas.drawLine(x0, y0, x0 - sx * arm, y0, p.strokePaint)
                    canvas.drawLine(x0, y0, x0, y0 - sy * arm, p.strokePaint)
                }
            }
            2 -> {
                val r = u * 0.415f
                for (i in 0 until 24) {
                    val a = Math.toRadians(i * 15.0 + s.continuousSecond * 3.0)
                    val dx = cx + (r * cos(a)).toFloat()
                    val dy = cy + (r * sin(a)).toFloat()
                    p.fillPaint.color = if (i % 6 == 0) {
                        Color.argb(135, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                    } else {
                        Color.argb(42, 255, 255, 255)
                    }
                    canvas.drawCircle(dx, dy, if (i % 6 == 0) 2.5f else 1.3f, p.fillPaint)
                }
            }
            3 -> {
                p.strokePaint.color = Color.argb(55, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.3f
                val rx = u * 0.43f
                canvas.drawLine(cx - rx, cy - u * 0.14f, cx - rx, cy + u * 0.14f, p.strokePaint)
                canvas.drawLine(cx + rx, cy - u * 0.14f, cx + rx, cy + u * 0.14f, p.strokePaint)
                p.fillPaint.color = s.accentColor
                val bob = (sin(s.continuousSecond * 1.4).toFloat() * 0.5f + 0.5f) * u * 0.28f
                canvas.drawCircle(cx - rx, cy - u * 0.14f + bob, 2.8f, p.fillPaint)
                canvas.drawCircle(cx + rx, cy + u * 0.14f - bob, 2.8f, p.fillPaint)
            }
        }
    }
}
