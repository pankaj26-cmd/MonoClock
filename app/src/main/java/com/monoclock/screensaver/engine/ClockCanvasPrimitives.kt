package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reusable pre-allocated Canvas drawing primitives and typefaces.
 * Zero object allocation during onDraw() to guarantee ~0% GC overhead.
 */
class ClockCanvasPrimitives {
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.WHITE
    }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }
    val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    val accentStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#111216")
    }
    val rectF = RectF()
    val rectF2 = RectF()
    val path = Path()

    val sansRegular: Typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    val sansLight: Typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
    val sansThin: Typeface = Typeface.create("sans-serif-thin", Typeface.NORMAL)
    val sansMedium: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    val sansBold: Typeface = Typeface.create("sans-serif", Typeface.BOLD)
    val sansCondensed: Typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
    val sansCondensedLight: Typeface = Typeface.create("sans-serif-condensed-light", Typeface.NORMAL)
    val serifBold: Typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    val serifNormal: Typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
    val monoBold: Typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)

    // 5x7 dot-matrix glyphs for '0'..'9' and ':'
    private val dotGlyphs: Map<Char, IntArray> = mapOf(
        '0' to intArrayOf(
            0b01110,
            0b10001,
            0b10011,
            0b10101,
            0b11001,
            0b10001,
            0b01110
        ),
        '1' to intArrayOf(
            0b00100,
            0b01100,
            0b00100,
            0b00100,
            0b00100,
            0b00100,
            0b01110
        ),
        '2' to intArrayOf(
            0b01110,
            0b10001,
            0b00001,
            0b00110,
            0b01000,
            0b10000,
            0b11111
        ),
        '3' to intArrayOf(
            0b01110,
            0b10001,
            0b00001,
            0b00110,
            0b00001,
            0b10001,
            0b01110
        ),
        '4' to intArrayOf(
            0b00010,
            0b00110,
            0b01010,
            0b10010,
            0b11111,
            0b00010,
            0b00010
        ),
        '5' to intArrayOf(
            0b11111,
            0b10000,
            0b11110,
            0b00001,
            0b00001,
            0b10001,
            0b01110
        ),
        '6' to intArrayOf(
            0b01110,
            0b10000,
            0b10000,
            0b11110,
            0b10001,
            0b10001,
            0b01110
        ),
        '7' to intArrayOf(
            0b11111,
            0b00001,
            0b00010,
            0b00100,
            0b01000,
            0b01000,
            0b01000
        ),
        '8' to intArrayOf(
            0b01110,
            0b10001,
            0b10001,
            0b01110,
            0b10001,
            0b10001,
            0b01110
        ),
        '9' to intArrayOf(
            0b01110,
            0b10001,
            0b10001,
            0b01111,
            0b00001,
            0b00001,
            0b01110
        ),
        ':' to intArrayOf(
            0b00000,
            0b00100,
            0b00100,
            0b00000,
            0b00100,
            0b00100,
            0b00000
        )
    )

    fun drawDotMatrixString(
        canvas: Canvas,
        text: String,
        centerX: Float,
        centerY: Float,
        dotStep: Float,
        dotRadius: Float,
        litColor: Int,
        squarePixels: Boolean = false
    ) {
        val colsPerChar = 5
        val gapCols = 1.4f
        val totalCols = text.length * colsPerChar + (text.length - 1).coerceAtLeast(0) * gapCols
        val totalW = (totalCols - 1f) * dotStep
        val totalH = 6f * dotStep
        val startX = centerX - totalW * 0.5f
        val startY = centerY - totalH * 0.5f

        fillPaint.color = litColor
        for (idx in text.indices) {
            val ch = text[idx]
            val rows = dotGlyphs[ch] ?: continue
            val charOffsetX = startX + idx * (colsPerChar + gapCols) * dotStep
            for (r in 0 until 7) {
                val mask = rows[r]
                val py = startY + r * dotStep
                for (c in 0 until 5) {
                    if ((mask and (1 shl (4 - c))) != 0) {
                        val px = charOffsetX + c * dotStep
                        if (squarePixels) {
                            rectF.set(px - dotRadius, py - dotRadius, px + dotRadius, py + dotRadius)
                            canvas.drawRect(rectF, fillPaint)
                        } else {
                            canvas.drawCircle(px, py, dotRadius, fillPaint)
                        }
                    }
                }
            }
        }
    }

    fun drawMultiLineWireframeText(
        canvas: Canvas,
        text: String,
        cx: Float,
        baselineY: Float,
        textSize: Float,
        color: Int,
        typeface: Typeface = sansCondensed
    ) {
        textPaint.typeface = typeface
        textPaint.textSize = textSize
        textPaint.textAlign = Paint.Align.CENTER

        // Outer neon outline
        textPaint.style = Paint.Style.STROKE
        textPaint.strokeWidth = (textSize * 0.032f).coerceAtLeast(1.5f)
        textPaint.color = color
        canvas.drawText(text, cx, baselineY, textPaint)

        // Inner parallel wireframe look
        textPaint.strokeWidth = (textSize * 0.012f).coerceAtLeast(0.8f)
        textPaint.color = Color.argb(140, Color.red(color), Color.green(color), Color.blue(color))
        canvas.drawText(text, cx, baselineY, textPaint)

        textPaint.style = Paint.Style.FILL
    }

    fun drawScallopedCircle(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        lobes: Int,
        amplitude: Float,
        paint: Paint
    ) {
        path.reset()
        val steps = lobes * 12
        for (i in 0..steps) {
            val angle = (i.toDouble() / steps) * Math.PI * 2.0
            val r = radius + amplitude * sin(angle * lobes).toFloat()
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    fun drawClockHands(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        state: ClockRenderState,
        hourColor: Int = Color.WHITE,
        minuteColor: Int = Color.WHITE,
        secondColor: Int = state.accentColor,
        hourWidthRatio: Float = 0.035f,
        minuteWidthRatio: Float = 0.025f,
        showSecondHand: Boolean = state.showSeconds
    ) {
        val minAngle = Math.toRadians((state.minute + state.continuousSecond / 60.0) * 6.0 - 90.0)
        val hourAngle = Math.toRadians(((state.hour12 % 12) + state.minute / 60.0) * 30.0 - 90.0)

        strokePaint.color = hourColor
        strokePaint.strokeWidth = (radius * hourWidthRatio).coerceAtLeast(2.2f)
        strokePaint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(
            cx,
            cy,
            cx + (radius * 0.52f * cos(hourAngle)).toFloat(),
            cy + (radius * 0.52f * sin(hourAngle)).toFloat(),
            strokePaint
        )

        strokePaint.color = minuteColor
        strokePaint.strokeWidth = (radius * minuteWidthRatio).coerceAtLeast(1.8f)
        canvas.drawLine(
            cx,
            cy,
            cx + (radius * 0.78f * cos(minAngle)).toFloat(),
            cy + (radius * 0.78f * sin(minAngle)).toFloat(),
            strokePaint
        )

        if (showSecondHand) {
            val secAngle = Math.toRadians(state.continuousSecond * 6.0 - 90.0)
            strokePaint.color = secondColor
            strokePaint.strokeWidth = (radius * 0.014f).coerceAtLeast(1.2f)
            canvas.drawLine(
                cx - (radius * 0.14f * cos(secAngle)).toFloat(),
                cy - (radius * 0.14f * sin(secAngle)).toFloat(),
                cx + (radius * 0.86f * cos(secAngle)).toFloat(),
                cy + (radius * 0.86f * sin(secAngle)).toFloat(),
                strokePaint
            )
        }

        fillPaint.color = if (showSecondHand) secondColor else hourColor
        canvas.drawCircle(cx, cy, (radius * 0.038f).coerceAtLeast(2.5f), fillPaint)
    }

    fun drawFooterInfo(
        canvas: Canvas,
        state: ClockRenderState,
        yRatio: Float = 0.88f,
        includeDate: Boolean = false
    ) {
        if (!state.showBattery && !state.showSeconds && (!includeDate || !state.showDate)) return
        val u = state.unit
        val y = state.height * yRatio + state.shiftY
        textPaint.typeface = sansMedium
        textPaint.textSize = u * 0.034f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = Color.argb(165, 255, 255, 255)

        val parts = buildString {
            if (includeDate && state.showDate) {
                append(state.dateUpper)
            }
            if (state.showSeconds) {
                if (isNotEmpty()) append("  •  ")
                append(state.ssStr)
                append("s")
            }
            if (state.showBattery) {
                if (isNotEmpty()) append("  •  ")
                append(state.batteryPercent)
                append("%")
                if (state.isCharging) append(" ⚡")
            }
        }
        if (parts.isNotEmpty()) {
            canvas.drawText(parts, state.cx, y, textPaint)
        }
    }

    fun drawTopDate(
        canvas: Canvas,
        state: ClockRenderState,
        yRatio: Float = 0.14f,
        uppercase: Boolean = true
    ) {
        if (!state.showDate) return
        val u = state.unit
        textPaint.typeface = sansMedium
        textPaint.textSize = u * 0.036f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = Color.argb(175, 255, 255, 255)
        val txt = if (uppercase) state.dateUpper else state.dateFull
        canvas.drawText(txt, state.cx, state.height * yRatio + state.shiftY, textPaint)
    }

    fun timeInWords(hour12: Int, minute: Int): Pair<String, String> {
        val hourWords = arrayOf(
            "Twelve", "One", "Two", "Three", "Four", "Five",
            "Six", "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve"
        )
        val ones = arrayOf(
            "O'Clock", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen",
            "Eighteen", "Nineteen"
        )
        val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty")

        val hStr = hourWords[hour12.coerceIn(0, 12)]
        val mStr = when {
            minute == 0 -> "O'Clock"
            minute < 10 -> "Oh ${ones[minute]}"
            minute < 20 -> ones[minute]
            minute % 10 == 0 -> tens[minute / 10]
            else -> "${tens[minute / 10]} ${ones[minute % 10]}"
        }
        return hStr to mStr
    }
}
