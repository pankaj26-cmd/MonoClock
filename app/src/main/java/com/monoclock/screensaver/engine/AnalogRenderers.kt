package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.SweepGradient
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.sin

internal object AnalogRenderers {

    private val utcCalendar: Calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))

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
            "horizon_split_analog" -> {
                // Upper slate-charcoal diagonal polygon over pure OLED black
                p.path.reset()
                p.path.moveTo(0f, 0f)
                p.path.lineTo(s.width, 0f)
                p.path.lineTo(s.width, cy + u * 0.12f)
                p.path.lineTo(0f, cy - u * 0.22f)
                p.path.close()
                p.fillPaint.color = Color.parseColor("#14151A")
                canvas.drawPath(p.path, p.fillPaint)

                p.drawTopDate(canvas, s, 0.13f)
                p.drawClockHands(
                    canvas,
                    cx,
                    cy - u * 0.05f,
                    u * 0.36f,
                    s,
                    hourColor = Color.WHITE,
                    minuteColor = Color.WHITE,
                    secondColor = s.accentColor,
                    showSecondHand = s.showSeconds
                )
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "scalloped_analog" -> {
                val r = u * 0.29f
                p.strokePaint.color = Color.argb(145, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.5f)
                p.drawScallopedCircle(canvas, cx, cy, r, 12, r * 0.05f, p.strokePaint)

                // Minimalist thick tick hands
                p.drawClockHands(
                    canvas, cx, cy, r * 0.72f, s,
                    hourColor = Color.WHITE,
                    minuteColor = Color.WHITE,
                    secondColor = s.accentColor,
                    hourWidthRatio = 0.08f,
                    minuteWidthRatio = 0.06f,
                    showSecondHand = false
                )

                // Floating dot orbital marker for seconds/minutes
                val markerAngle = Math.toRadians(
                    (if (s.showSeconds) s.continuousSecond else s.minute.toFloat()) * 6.0 - 90.0
                )
                p.accentPaint.color = s.accentColor
                canvas.drawCircle(
                    cx + (r * 0.65f * cos(markerAngle)).toFloat(),
                    cy + (r * 0.65f * sin(markerAngle)).toFloat(),
                    (u * 0.015f).coerceAtLeast(2.2f),
                    p.accentPaint
                )
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "tubular_outline_hands" -> {
                val r = u * 0.30f
                val minAngle = Math.toRadians((s.minute + s.continuousSecond / 60.0) * 6.0 - 90.0)
                val hourAngle = Math.toRadians(((s.hour12 % 12) + s.minute / 60.0) * 30.0 - 90.0)

                fun drawHollowHand(angle: Double, length: Float, thick: Float, color: Int) {
                    val ex = cx + (length * cos(angle)).toFloat()
                    val ey = cy + (length * sin(angle)).toFloat()
                    p.strokePaint.strokeCap = Paint.Cap.ROUND
                    p.strokePaint.color = color
                    p.strokePaint.strokeWidth = thick
                    canvas.drawLine(cx, cy, ex, ey, p.strokePaint)
                    p.strokePaint.color = Color.BLACK
                    p.strokePaint.strokeWidth = (thick * 0.52f).coerceAtLeast(1.2f)
                    canvas.drawLine(cx, cy, ex, ey, p.strokePaint)
                }

                drawHollowHand(hourAngle, r * 0.55f, (u * 0.045f).coerceAtLeast(4f), Color.WHITE)
                drawHollowHand(minAngle, r * 0.82f, (u * 0.038f).coerceAtLeast(3.5f), s.accentColor)
                if (s.showSeconds) {
                    val secAng = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                    p.strokePaint.color = s.accentColor
                    p.strokePaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.5f)
                    canvas.drawLine(cx, cy, cx + (r * 0.90f * cos(secAng)).toFloat(), cy + (r * 0.90f * sin(secAng)).toFloat(), p.strokePaint)
                }
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(cx, cy, (u * 0.020f).coerceAtLeast(2.5f), p.fillPaint)
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(cx, cy, (u * 0.010f).coerceAtLeast(1.2f), p.fillPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "concentric_orbit_dial" -> {
                val rOuter = u * 0.37f
                // Outer 60 ticks
                for (i in 0 until 60) {
                    val angle = Math.toRadians(i * 6.0 - 90.0)
                    val major = i % 5 == 0
                    val inner = rOuter * (if (major) 0.88f else 0.93f)
                    p.strokePaint.color = Color.argb(if (major) 150 else 55, 255, 255, 255)
                    p.strokePaint.strokeWidth = if (major) 2f else 1.2f
                    canvas.drawLine(
                        cx + (inner * cos(angle)).toFloat(),
                        cy + (inner * sin(angle)).toFloat(),
                        cx + (rOuter * cos(angle)).toFloat(),
                        cy + (rOuter * sin(angle)).toFloat(),
                        p.strokePaint
                    )
                }
                // Inner orbit ring
                p.strokePaint.color = Color.argb(55, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.5f
                canvas.drawCircle(cx, cy, rOuter * 0.65f, p.strokePaint)

                // Big digital hour center-left
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.15f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(s.hhStr, cx - u * 0.02f, cy + u * 0.052f, p.textPaint)

                // Pill cutout showing minutes & seconds
                val pillL = cx + u * 0.02f
                val pillR = cx + rOuter * 0.96f
                val pillH = u * 0.125f
                p.rectF.set(pillL, cy - pillH * 0.5f, pillR, cy + pillH * 0.5f)
                p.cardPaint.color = Color.parseColor("#0D0E12")
                canvas.drawRoundRect(p.rectF, pillH * 0.5f, pillH * 0.5f, p.cardPaint)
                p.strokePaint.color = Color.argb(140, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.005f).coerceAtLeast(1.2f)
                canvas.drawRoundRect(p.rectF, pillH * 0.5f, pillH * 0.5f, p.strokePaint)

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.075f
                p.textPaint.color = s.accentColor
                p.textPaint.textAlign = Paint.Align.CENTER
                val secSuffix = if (s.showSeconds) " : ${s.ssStr}" else ""
                canvas.drawText("${s.mmStr}$secSuffix", p.rectF.centerX(), p.rectF.centerY() + u * 0.026f, p.textPaint)

                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "spiral_concentric_numbers" -> {
                val rHour = u * 0.33f
                val rMin = u * 0.21f
                val hourRot = -((s.hour12 % 12) + s.minute / 60.0) * 30.0
                val minRot = -(s.minute + s.continuousSecond / 60.0) * 6.0

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textAlign = Paint.Align.CENTER

                // Outer 1-12 ring
                p.textPaint.textSize = u * 0.050f
                for (h in 1..12) {
                    val deg = h * 30.0 + hourRot - 90.0
                    val rad = Math.toRadians(deg)
                    val isCurrent = h == s.hour12
                    p.textPaint.color = if (isCurrent) s.accentColor else Color.argb(150, 255, 255, 255)
                    canvas.drawText(
                        h.toString(),
                        cx + (rHour * cos(rad)).toFloat(),
                        cy + (rHour * sin(rad)).toFloat() + u * 0.017f,
                        p.textPaint
                    )
                }

                // Inner 00..55 ring
                p.textPaint.textSize = u * 0.036f
                for (m in 0 until 60 step 5) {
                    val deg = m * 6.0 + minRot - 90.0
                    val rad = Math.toRadians(deg)
                    val isCurrent = kotlin.math.abs(m - s.minute) <= 2
                    p.textPaint.color = if (isCurrent) Color.WHITE else Color.argb(115, 255, 255, 255)
                    canvas.drawText(
                        String.format(Locale.US, "%02d", m),
                        cx + (rMin * cos(rad)).toFloat(),
                        cy + (rMin * sin(rad)).toFloat() + u * 0.013f,
                        p.textPaint
                    )
                }

                // Top marker indicator line
                p.accentPaint.color = s.accentColor
                canvas.drawCircle(cx, cy - rHour - u * 0.05f, (u * 0.010f).coerceAtLeast(2f), p.accentPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "eclipse_crescent_ring" -> {
                val r = u * 0.25f
                // Subtle sweep ring
                p.strokePaint.strokeWidth = (u * 0.014f).coerceAtLeast(2.2f)
                p.strokePaint.shader = SweepGradient(
                    cx, cy,
                    intArrayOf(
                        Color.argb(40, 255, 255, 255),
                        s.accentColor,
                        Color.argb(20, 255, 255, 255),
                        Color.argb(40, 255, 255, 255)
                    ),
                    null
                )
                canvas.drawCircle(cx, cy, r, p.strokePaint)
                p.strokePaint.shader = null

                p.drawClockHands(
                    canvas, cx, cy, r * 0.78f, s,
                    hourColor = Color.argb(215, 255, 255, 255),
                    minuteColor = Color.argb(175, 255, 255, 255),
                    secondColor = s.accentColor,
                    hourWidthRatio = 0.025f,
                    minuteWidthRatio = 0.018f
                )
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "half_dial_minute_arc" -> {
                val wheelCx = s.width * 0.14f + s.shiftX
                val r = u * 0.36f
                for (i in 0 until 60) {
                    val angle = Math.toRadians(i * 6.0 - 90.0)
                    val cosA = cos(angle)
                    if (cosA < -0.15) continue
                    val major = i % 5 == 0
                    val inner = r * (if (major) 0.86f else 0.92f)
                    p.strokePaint.color = Color.argb(if (major) 140 else 50, 255, 255, 255)
                    p.strokePaint.strokeWidth = if (major) 2f else 1.2f
                    canvas.drawLine(
                        wheelCx + (inner * cosA).toFloat(),
                        cy + (inner * sin(angle)).toFloat(),
                        wheelCx + (r * cosA).toFloat(),
                        cy + (r * sin(angle)).toFloat(),
                        p.strokePaint
                    )
                }

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.155f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(s.hhStr, wheelCx + u * 0.04f, cy + u * 0.052f, p.textPaint)

                // Minute capsule
                val pillL = wheelCx + u * 0.25f
                val pillH = u * 0.095f
                p.rectF.set(pillL, cy - pillH * 0.5f, pillL + u * 0.19f, cy + pillH * 0.5f)
                p.strokePaint.color = Color.argb(150, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.8f
                canvas.drawRoundRect(p.rectF, pillH * 0.5f, pillH * 0.5f, p.strokePaint)
                p.textPaint.textSize = u * 0.056f
                p.textPaint.color = s.accentColor
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(s.mmStr, p.rectF.centerX(), p.rectF.centerY() + u * 0.020f, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.032f
                    p.textPaint.color = Color.argb(175, 255, 255, 255)
                    p.textPaint.textAlign = Paint.Align.LEFT
                    canvas.drawText(s.dateUpper, pillL + u * 0.22f, cy + u * 0.01f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "dual_analog_widgets" -> {
                val cardSize = u * 0.36f
                val gap = u * 0.045f
                val cardCy = cy - u * 0.10f
                val leftCx = cx - cardSize * 0.5f - gap * 0.5f
                val rightCx = cx + cardSize * 0.5f + gap * 0.5f

                // Left card: Local
                p.cardPaint.color = Color.parseColor("#111217")
                p.rectF.set(leftCx - cardSize * 0.5f, cardCy - cardSize * 0.5f, leftCx + cardSize * 0.5f, cardCy + cardSize * 0.5f)
                canvas.drawRoundRect(p.rectF, u * 0.055f, u * 0.055f, p.cardPaint)

                val dialR = cardSize * 0.28f
                val dialCy = cardCy - cardSize * 0.10f
                p.strokePaint.color = Color.argb(120, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.5f
                canvas.drawCircle(leftCx, dialCy, dialR, p.strokePaint)
                p.drawClockHands(canvas, leftCx, dialCy, dialR * 0.82f, s, showSecondHand = false)

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.032f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr} ${s.amPmStr}", leftCx, cardCy + cardSize * 0.30f, p.textPaint)
                p.textPaint.textSize = u * 0.024f
                p.textPaint.color = s.accentColor
                canvas.drawText("LOCAL", leftCx, cardCy + cardSize * 0.40f, p.textPaint)

                // Right card: UTC
                p.rectF2.set(rightCx - cardSize * 0.5f, cardCy - cardSize * 0.5f, rightCx + cardSize * 0.5f, cardCy + cardSize * 0.5f)
                canvas.drawRoundRect(p.rectF2, u * 0.055f, u * 0.055f, p.cardPaint)
                canvas.drawCircle(rightCx, dialCy, dialR, p.strokePaint)

                utcCalendar.timeInMillis = s.nowMillis
                val utcH = utcCalendar.get(Calendar.HOUR)
                val utcH24 = utcCalendar.get(Calendar.HOUR_OF_DAY)
                val utcM = utcCalendar.get(Calendar.MINUTE)
                val uMinAng = Math.toRadians(utcM * 6.0 - 90.0)
                val uHrAng = Math.toRadians(((utcH % 12) + utcM / 60.0) * 30.0 - 90.0)
                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = 2.2f
                canvas.drawLine(rightCx, dialCy, rightCx + (dialR * 0.45f * cos(uHrAng)).toFloat(), dialCy + (dialR * 0.45f * sin(uHrAng)).toFloat(), p.strokePaint)
                p.strokePaint.strokeWidth = 1.6f
                canvas.drawLine(rightCx, dialCy, rightCx + (dialR * 0.68f * cos(uMinAng)).toFloat(), dialCy + (dialR * 0.68f * sin(uMinAng)).toFloat(), p.strokePaint)

                p.textPaint.textSize = u * 0.032f
                p.textPaint.color = Color.WHITE
                canvas.drawText(String.format(Locale.US, "%02d:%02d", utcH24, utcM), rightCx, cardCy + cardSize * 0.30f, p.textPaint)
                p.textPaint.textSize = u * 0.024f
                p.textPaint.color = Color.argb(150, 255, 255, 255)
                canvas.drawText("UTC", rightCx, cardCy + cardSize * 0.40f, p.textPaint)

                if (s.showDate) {
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.color = Color.WHITE
                    canvas.drawText(s.dateUpper, cx, cardCy + cardSize * 0.5f + u * 0.08f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "chunky_quad_analog" -> {
                p.drawTopDate(canvas, s, 0.12f, uppercase = false)
                val r = u * 0.25f
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.165f
                p.textPaint.color = Color.argb(235, 235, 235, 240)
                p.textPaint.textAlign = Paint.Align.CENTER

                canvas.drawText("12", cx, cy - r * 0.42f, p.textPaint)
                canvas.drawText("6", cx, cy + r * 0.92f, p.textPaint)
                canvas.drawText("9", cx - r * 0.68f, cy + u * 0.056f, p.textPaint)
                canvas.drawText("3", cx + r * 0.68f, cy + u * 0.056f, p.textPaint)

                p.drawClockHands(
                    canvas, cx, cy, r * 0.72f, s,
                    hourColor = Color.WHITE,
                    minuteColor = Color.WHITE,
                    secondColor = s.accentColor,
                    hourWidthRatio = 0.09f,
                    minuteWidthRatio = 0.07f,
                    showSecondHand = s.showSeconds
                )
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "full_geometric_analog" -> {
                val pad = u * 0.08f
                val left = pad + s.shiftX
                val right = s.width - pad + s.shiftX
                val top = s.height * 0.08f + s.shiftY
                val bot = s.height * 0.92f + s.shiftY
                val rx = (right - left) * 0.48f
                val ry = (bot - top) * 0.48f

                // Perimeter tick rays
                for (i in 0 until 60) {
                    val deg = i * 6.0 - 90.0
                    val rad = Math.toRadians(deg)
                    val cosA = cos(rad).toFloat()
                    val sinA = sin(rad).toFloat()
                    val major = i % 5 == 0
                    val outerFrac = 0.98f
                    val innerFrac = if (major) 0.82f else 0.90f
                    p.strokePaint.color = Color.argb(if (major) 140 else 55, 255, 255, 255)
                    p.strokePaint.strokeWidth = if (major) 2f else 1.2f
                    canvas.drawLine(
                        cx + rx * innerFrac * cosA,
                        cy + ry * innerFrac * sinA,
                        cx + rx * outerFrac * cosA,
                        cy + ry * outerFrac * sinA,
                        p.strokePaint
                    )
                }

                // Accent 12 / 3 / 6 / 9
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.085f
                p.textPaint.color = s.accentColor
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("12", cx, top + u * 0.14f, p.textPaint)
                canvas.drawText("6", cx, bot - u * 0.08f, p.textPaint)
                canvas.drawText("9", left + u * 0.12f, cy + u * 0.03f, p.textPaint)
                canvas.drawText("3", right - u * 0.12f, cy + u * 0.03f, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.034f
                    p.textPaint.color = Color.argb(175, 255, 255, 255)
                    canvas.drawText("${s.dayOfWeekShort} ${s.dayOfMonth}", cx, cy - u * 0.22f, p.textPaint)
                }
                if (s.showBattery) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.032f
                    p.textPaint.color = Color.argb(165, 255, 255, 255)
                    canvas.drawText("${s.batteryPercent}%", cx, cy + u * 0.24f, p.textPaint)
                }

                p.drawClockHands(canvas, cx, cy, u * 0.38f, s, secondColor = s.accentColor, showSecondHand = true)
            }

            "wide_oval_dial" -> {
                p.drawTopDate(canvas, s, 0.15f)
                val rx = u * 0.39f
                val ry = u * 0.155f
                val dialCy = cy - u * 0.14f

                for (i in 0 until 60) {
                    val rad = Math.toRadians(i * 6.0 - 90.0)
                    val major = i % 5 == 0
                    val inner = if (major) 0.72f else 0.84f
                    p.strokePaint.color = Color.argb(if (major) 190 else 80, 255, 255, 255)
                    p.strokePaint.strokeWidth = if (major) 2f else 1.2f
                    canvas.drawLine(
                        cx + (rx * inner * cos(rad)).toFloat(),
                        dialCy + (ry * inner * sin(rad)).toFloat(),
                        cx + (rx * cos(rad)).toFloat(),
                        dialCy + (ry * sin(rad)).toFloat(),
                        p.strokePaint
                    )
                }

                p.drawClockHands(canvas, cx, dialCy, ry * 0.85f, s, secondColor = s.accentColor, showSecondHand = true)
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            else -> return false
        }
        return true
    }
}
