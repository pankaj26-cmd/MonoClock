package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

internal object TypographyAndCosmicRenderers {

    private val quotes = listOf(
        arrayOf("We must dare to", "think unthinkable", "thoughts."),
        arrayOf("Silence is where", "clarity quietly", "begins."),
        arrayOf("Less noise,", "more presence", "every hour."),
        arrayOf("Time moves slow", "when focus", "stays sharp.")
    )

    private val starOffsets = floatArrayOf(
        0.18f, 0.28f, 0.78f, 0.32f, 0.30f, 0.62f, 0.82f, 0.56f,
        0.22f, 0.74f, 0.68f, 0.72f, 0.45f, 0.36f, 0.86f, 0.44f
    )

    fun draw(
        faceId: String,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ): Boolean {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy

        when (faceId) {
            "quote_minimal_clock" -> {
                val leftX = s.width * 0.14f + s.shiftX
                val quoteIdx = (s.hour24 / 6) % quotes.size
                val lines = quotes[quoteIdx]
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.068f
                p.textPaint.textAlign = Paint.Align.LEFT

                var y = s.height * 0.36f + s.shiftY
                lines.forEachIndexed { index, line ->
                    p.textPaint.color = if (index == 1) s.accentColor else Color.WHITE
                    canvas.drawText(line, leftX, y, p.textPaint)
                    y += u * 0.088f
                }

                // Bottom compact clock + date + battery
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.044f
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.color = Color.WHITE
                canvas.drawText("${s.hhStr}:${s.mmStr} ${s.amPmStr}", cx, s.height * 0.80f + s.shiftY, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.86f, includeDate = true)
            }

            "vertical_word_stack" -> {
                val letters = arrayOf("P", "E", "Δ", "C", "E")
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.064f
                p.textPaint.textAlign = Paint.Align.CENTER
                val startY = s.height * 0.30f + s.shiftY
                val stepY = u * 0.082f
                letters.forEachIndexed { idx, ch ->
                    val frac = idx / 4f
                    p.textPaint.color = if (idx >= 3) s.accentColor else Color.argb((240 - frac * 50).toInt(), 255, 255, 255)
                    canvas.drawText(ch, cx, startY + idx * stepY, p.textPaint)
                }

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.044f
                p.textPaint.color = Color.WHITE
                canvas.drawText("${s.hhStr}:${s.mmStr} ${s.amPmStr}", cx, s.height * 0.80f + s.shiftY, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.86f, includeDate = true)
            }

            "time_in_words" -> {
                val (hWord, mWord) = p.timeInWords(s.hour12, s.minute)
                val leftX = s.width * 0.14f + s.shiftX
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.075f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(hWord, leftX, s.height * 0.23f + s.shiftY, p.textPaint)
                p.textPaint.color = s.accentColor
                canvas.drawText(mWord, leftX, s.height * 0.31f + s.shiftY, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.color = Color.argb(165, 255, 255, 255)
                    canvas.drawText(s.dateFull, leftX, s.height * 0.37f + s.shiftY, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "editorial_serif_clock" -> {
                p.drawTopDate(canvas, s, 0.19f, uppercase = false)
                p.textPaint.typeface = p.serifBold
                p.textPaint.textSize = u * 0.21f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhUnpadded}:${s.mmStr}", cx, s.height * 0.34f + s.shiftY, p.textPaint)
                if (s.showSeconds) {
                    p.textPaint.typeface = p.serifNormal
                    p.textPaint.textSize = u * 0.052f
                    p.textPaint.color = s.accentColor
                    canvas.drawText(s.ssStr, cx, s.height * 0.41f + s.shiftY, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "tall_condensed_outline" -> {
                p.textPaint.typeface = p.sansCondensed
                p.textPaint.textSize = u * 0.40f
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.style = Paint.Style.STROKE
                p.textPaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.8f)
                p.textPaint.color = Color.argb(215, 255, 255, 255)
                canvas.drawText(s.hhStr, cx, cy - u * 0.04f, p.textPaint)
                canvas.drawText(s.mmStr, cx, cy + u * 0.32f, p.textPaint)
                p.textPaint.style = Paint.Style.FILL

                if (s.showDate) {
                    // Vertical pill badge on top right
                    val bx = cx + u * 0.26f
                    val by = cy - u * 0.34f
                    p.rectF.set(bx - u * 0.036f, by, bx + u * 0.036f, by + u * 0.20f)
                    p.strokePaint.color = s.accentColor
                    p.strokePaint.strokeWidth = 1.6f
                    canvas.drawRoundRect(p.rectF, u * 0.036f, u * 0.036f, p.strokePaint)

                    canvas.save()
                    canvas.rotate(90f, p.rectF.centerX(), p.rectF.centerY())
                    p.textPaint.typeface = p.sansBold
                    p.textPaint.textSize = u * 0.032f
                    p.textPaint.color = Color.WHITE
                    canvas.drawText("${s.dayOfWeekShort} ${s.dayOfMonth}", p.rectF.centerX(), p.rectF.centerY() + u * 0.011f, p.textPaint)
                    canvas.restore()
                }
                p.drawFooterInfo(canvas, s, 0.90f)
            }

            "dynamic_pop_collage" -> {
                val baseY = s.height * 0.28f + s.shiftY
                canvas.save()
                canvas.rotate(-10f, cx, baseY)
                p.textPaint.typeface = p.sansCondensed
                p.textPaint.textSize = u * 0.22f
                p.textPaint.color = s.accentColor
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx - u * 0.04f, baseY, p.textPaint)
                canvas.restore()

                // Month + Day circle badge on upper right
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.046f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(s.monthFull.uppercase(), s.width * 0.88f + s.shiftX, baseY - u * 0.14f, p.textPaint)

                val badgeCx = s.width * 0.82f + s.shiftX
                val badgeCy = baseY - u * 0.06f
                val badgeR = u * 0.055f
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(badgeCx, badgeCy, badgeR, p.fillPaint)
                p.textPaint.textSize = u * 0.050f
                p.textPaint.color = Color.BLACK
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(s.dayOfMonth.toString(), badgeCx, badgeCy + u * 0.017f, p.textPaint)

                if (s.showDate) {
                    p.rectF.set(cx - u * 0.28f, baseY + u * 0.03f, cx + u * 0.06f, baseY + u * 0.11f)
                    p.fillPaint.color = Color.WHITE
                    canvas.drawRoundRect(p.rectF, u * 0.02f, u * 0.02f, p.fillPaint)
                    p.textPaint.textSize = u * 0.042f
                    p.textPaint.color = Color.BLACK
                    canvas.drawText(s.dayOfWeekFull.uppercase(), p.rectF.centerX(), p.rectF.centerY() + u * 0.015f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "stencil_serif_stacked" -> {
                p.drawTopDate(canvas, s, 0.13f, uppercase = false)
                p.textPaint.typeface = p.serifBold
                p.textPaint.textSize = u * 0.27f
                p.textPaint.color = s.accentColor
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(s.hhStr, cx, cy - u * 0.03f, p.textPaint)
                canvas.drawText(s.mmStr, cx, cy + u * 0.22f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "bubble_interlocking" -> {
                p.drawTopDate(canvas, s, 0.13f, uppercase = false)
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.245f
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.color = s.accentColor
                canvas.drawText(s.hhStr, cx - u * 0.03f, cy - u * 0.01f, p.textPaint)
                p.textPaint.color = Color.WHITE
                canvas.drawText(s.mmStr, cx + u * 0.03f, cy + u * 0.16f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "condensed_brutalist_stack" -> {
                val leftX = s.width * 0.14f + s.shiftX
                val topY = s.height * 0.24f + s.shiftY
                p.textPaint.typeface = p.sansCondensed
                p.textPaint.textSize = u * 0.14f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText("${s.hhStr}${s.mmStr}", leftX, topY, p.textPaint)
                if (s.showDate) {
                    p.textPaint.textSize = u * 0.11f
                    p.textPaint.color = Color.argb(225, 255, 255, 255)
                    canvas.drawText(s.dayOfWeekFull.uppercase(), leftX, topY + u * 0.11f, p.textPaint)
                    p.textPaint.color = s.accentColor
                    canvas.drawText(String.format(Locale.US, "%02d/%d", s.dayOfMonth, s.monthNumber), leftX, topY + u * 0.21f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "tall_fade_condensed" -> {
                val topY = s.height * 0.14f + s.shiftY
                val botY = s.height * 0.56f + s.shiftY
                p.textPaint.typeface = p.sansCondensed
                p.textPaint.textSize = u * 0.32f
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.style = Paint.Style.STROKE
                p.textPaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.8f)
                p.textPaint.shader = LinearGradient(
                    cx, topY, cx, botY,
                    Color.WHITE, Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
                canvas.drawText("${s.hhStr}${s.mmStr}", cx, s.height * 0.48f + s.shiftY, p.textPaint)
                p.textPaint.shader = null
                p.textPaint.style = Paint.Style.FILL
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "halo_radial_pulse" -> {
                val r = u * 0.34f
                // Fine radial tick halo with sweeping live pulse tick
                val activeTick = ((s.continuousSecond / 60f) * 72f).toInt() % 72
                for (i in 0 until 72) {
                    val rad = Math.toRadians(i * 5.0 - 90.0)
                    val isSweep = s.showSeconds && kotlin.math.abs(i - activeTick) <= 1
                    val inner = r * (if (isSweep) 0.78f else 0.84f)
                    p.strokePaint.color = if (isSweep) s.accentColor else Color.argb(if (i % 6 == 0) 90 else 40, 255, 255, 255)
                    p.strokePaint.strokeWidth = if (isSweep) 2.2f else 1.4f
                    canvas.drawLine(
                        cx + (inner * cos(rad)).toFloat(),
                        cy + (inner * sin(rad)).toFloat(),
                        cx + (r * cos(rad)).toFloat(),
                        cy + (r * sin(rad)).toFloat(),
                        p.strokePaint
                    )
                }

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.145f
                p.textPaint.color = s.accentColor
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.03f, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.034f
                    p.textPaint.color = Color.argb(175, 255, 255, 255)
                    canvas.drawText(s.dateUpper, cx, cy + u * 0.095f, p.textPaint)
                }

                // Right-side seconds/battery capsule on ring
                val badgeR = u * 0.050f
                val badgeCx = cx + r * 0.92f
                p.cardPaint.color = Color.parseColor("#0B0C10")
                canvas.drawCircle(badgeCx, cy, badgeR, p.cardPaint)
                p.strokePaint.color = Color.argb(160, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.6f
                canvas.drawCircle(badgeCx, cy, badgeR, p.strokePaint)
                p.textPaint.textSize = u * 0.034f
                p.textPaint.color = Color.WHITE
                val ringLabel = if (s.showSeconds) s.ssStr else "${s.batteryPercent}"
                canvas.drawText(ringLabel, badgeCx, cy + u * 0.012f, p.textPaint)

                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "minimal_twin_eyes" -> {
                val eyeW = u * 0.095f
                val blinking = s.showSeconds && (s.continuousSecond % 5f) > 4.78f
                val eyeH = if (blinking) u * 0.014f else u * 0.072f
                val gap = u * 0.075f
                val eyeCy = cy - u * 0.04f
                val corner = u * 0.022f

                p.fillPaint.color = Color.WHITE
                p.rectF.set(cx - gap * 0.5f - eyeW, eyeCy - eyeH * 0.5f, cx - gap * 0.5f, eyeCy + eyeH * 0.5f)
                canvas.drawRoundRect(p.rectF, corner, corner, p.fillPaint)
                p.rectF2.set(cx + gap * 0.5f, eyeCy - eyeH * 0.5f, cx + gap * 0.5f + eyeW, eyeCy + eyeH * 0.5f)
                canvas.drawRoundRect(p.rectF2, corner, corner, p.fillPaint)

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.044f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                val colon = if (s.showSeconds && s.second % 2 == 1) " " else ":"
                canvas.drawText("${s.hhStr}$colon${s.mmStr}", cx, s.height * 0.79f + s.shiftY, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.86f, includeDate = true)
            }

            "solar_eclipse_corona" -> {
                val r = u * 0.25f
                val breath = if (s.showSeconds) (1.0f + 0.14f * sin(s.continuousSecond * 1.6f)) else 1.0f
                // Soft corona glow on left edge of eclipse ring
                p.fillPaint.shader = RadialGradient(
                    cx - r * 0.78f,
                    cy,
                    r * 1.15f * breath,
                    intArrayOf(
                        Color.argb(145, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                        Color.argb(35, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                        Color.TRANSPARENT
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx - r * 0.55f, cy, r * 1.25f, p.fillPaint)
                p.fillPaint.shader = null

                // Pure black occulting disc
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(cx, cy, r, p.fillPaint)
                p.strokePaint.color = Color.argb(190, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.6f)
                canvas.drawCircle(cx, cy, r, p.strokePaint)

                // Wide spaced digits horizontally across the eclipse
                val chars = arrayOf(
                    s.hhStr[0].toString(),
                    s.hhStr[1].toString(),
                    ":",
                    s.mmStr[0].toString(),
                    s.mmStr[1].toString()
                )
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.056f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                val span = u * 0.68f
                val startX = cx - span * 0.5f
                chars.forEachIndexed { idx, ch ->
                    canvas.drawText(ch, startX + (idx / 4f) * span, cy + u * 0.02f, p.textPaint)
                }

                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "moon_starfield" -> {
                // Top spaced amber digital time
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.054f
                p.textPaint.color = s.accentColor
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.letterSpacing = 0.18f
                canvas.drawText("${s.hhStr}.${s.mmStr} ${s.amPmStr}", cx, s.height * 0.22f + s.shiftY, p.textPaint)
                p.textPaint.letterSpacing = 0f

                if (s.showDate) {
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.032f
                    p.textPaint.color = Color.argb(175, 255, 255, 255)
                    canvas.drawText(s.dateUpper, cx, s.height * 0.265f + s.shiftY, p.textPaint)
                }

                // Subtle static starfield
                p.fillPaint.color = Color.argb(135, 255, 255, 255)
                for (i in starOffsets.indices step 2) {
                    val sx = s.width * starOffsets[i] + s.shiftX
                    val sy = s.height * starOffsets[i + 1] + s.shiftY
                    canvas.drawCircle(sx, sy, (u * 0.004f).coerceAtLeast(1.2f), p.fillPaint)
                }

                // Luminous full moon slightly right-of-center
                val moonCx = cx + u * 0.10f
                val moonCy = cy + u * 0.08f
                val moonR = u * 0.095f
                p.fillPaint.shader = RadialGradient(
                    moonCx, moonCy, moonR * 1.9f,
                    intArrayOf(Color.argb(80, 255, 255, 255), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(moonCx, moonCy, moonR * 1.9f, p.fillPaint)
                p.fillPaint.shader = null
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(moonCx, moonCy, moonR, p.fillPaint)

                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "solar_system_orbit" -> {
                val rHour = u * 0.18f
                val rMin = u * 0.27f
                val rSec = u * 0.36f

                p.strokePaint.color = Color.argb(45, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.4f
                canvas.drawCircle(cx, cy, rHour, p.strokePaint)
                canvas.drawCircle(cx, cy, rMin, p.strokePaint)
                canvas.drawCircle(cx, cy, rSec, p.strokePaint)

                // Center crisp time
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.056f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.02f, p.textPaint)

                // Hour planet (coral/accent)
                val hAng = Math.toRadians(((s.hour12 % 12) + s.minute / 60.0) * 30.0 - 90.0)
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(cx + (rHour * cos(hAng)).toFloat(), cy + (rHour * sin(hAng)).toFloat(), (u * 0.020f).coerceAtLeast(3f), p.fillPaint)

                // Minute planet (teal/mint)
                val mAng = Math.toRadians((s.minute + s.continuousSecond / 60.0) * 6.0 - 90.0)
                p.fillPaint.color = Color.parseColor("#6EE7B7")
                canvas.drawCircle(cx + (rMin * cos(mAng)).toFloat(), cy + (rMin * sin(mAng)).toFloat(), (u * 0.015f).coerceAtLeast(2.5f), p.fillPaint)

                // Second planet (subtle amber/white)
                if (s.showSeconds) {
                    val sAng = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                    p.fillPaint.color = Color.parseColor("#FDE68A")
                    canvas.drawCircle(cx + (rSec * cos(sAng)).toFloat(), cy + (rSec * sin(sAng)).toFloat(), (u * 0.011f).coerceAtLeast(2f), p.fillPaint)
                }

                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            else -> return false
        }
        return true
    }
}
