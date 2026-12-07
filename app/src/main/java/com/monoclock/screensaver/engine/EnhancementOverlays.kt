package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import com.monoclock.screensaver.data.ClockSettings
import com.monoclock.screensaver.service.NowPlayingState
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

internal object EnhancementOverlays {

    private val rect = RectF()
    private val artRect = RectF()
    private val edgeRect = RectF()

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun drawEdgeGlow(
        canvas: Canvas,
        width: Float,
        height: Float,
        nowMillis: Long,
        isCharging: Boolean,
        alertUntilMillis: Long,
        settings: ClockSettings
    ) {
        if (!settings.showEdgeGlow) return
        val alertActive = nowMillis < alertUntilMillis
        if (!isCharging && !alertActive) return

        val u = min(width, height)
        val pulse = 0.55f + 0.45f * sin((nowMillis % 4000L) / 4000.0 * Math.PI * 2.0).toFloat()
        val strokeW = (u * (if (alertActive) 0.011f else 0.007f)).coerceIn(3f, 12f)
        val alpha = ((if (alertActive) 215 else 155) * pulse).toInt().coerceIn(50, 235)

        val c1 = if (alertActive) Color.argb(alpha, 127, 229, 255) else Color.argb(alpha, 110, 231, 183)
        val c2 = if (alertActive) Color.argb(alpha, 184, 164, 255) else Color.argb(alpha, 127, 229, 255)
        val c3 = if (alertActive) Color.argb(alpha, 255, 78, 122) else Color.argb(alpha, 110, 231, 183)

        borderPaint.strokeWidth = strokeW
        borderPaint.shader = LinearGradient(
            0f, 0f, width, height,
            intArrayOf(c1, c2, c3),
            null,
            Shader.TileMode.CLAMP
        )
        val inset = strokeW * 0.55f
        val corner = u * 0.075f
        edgeRect.set(inset, inset, width - inset, height - inset)
        canvas.drawRoundRect(edgeRect, corner, corner, borderPaint)
        borderPaint.shader = null
    }

    fun drawWeatherPill(
        canvas: Canvas,
        width: Float,
        height: Float,
        weatherLabel: String?,
        shiftX: Float,
        shiftY: Float
    ) {
        if (weatherLabel.isNullOrBlank()) return
        val u = min(width, height)
        val cx = width * 0.5f + shiftX
        val cy = height * 0.078f + shiftY

        textPaint.textSize = u * 0.032f
        textPaint.textAlign = Paint.Align.CENTER
        val textW = textPaint.measureText(weatherLabel)
        val pillW = textW + u * 0.075f
        val pillH = u * 0.064f

        rect.set(cx - pillW * 0.5f, cy - pillH * 0.5f, cx + pillW * 0.5f, cy + pillH * 0.5f)
        fillPaint.color = Color.argb(215, 18, 20, 28)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, fillPaint)

        borderPaint.strokeWidth = 1.4f
        borderPaint.color = Color.argb(55, 255, 255, 255)
        canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, borderPaint)

        textPaint.color = Color.argb(235, 255, 255, 255)
        canvas.drawText(weatherLabel, cx, cy + u * 0.011f, textPaint)
    }

    fun drawWarpChargingBanner(
        canvas: Canvas,
        width: Float,
        height: Float,
        batteryPercent: Int,
        isCharging: Boolean,
        settings: ClockSettings,
        faceId: String,
        shiftX: Float,
        shiftY: Float
    ) {
        if (!settings.warpChargeRing || !isCharging || faceId == "warp_charge_gauge") return
        val u = min(width, height)
        val cx = width * 0.5f + shiftX
        val cy = height * 0.945f + shiftY

        textPaint.textSize = u * 0.030f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = Color.parseColor("#6EE7B7")
        canvas.drawText("⚡ WARP CHARGE  •  $batteryPercent%", cx, cy, textPaint)
    }

    fun drawNowPlayingPill(
        canvas: Canvas,
        width: Float,
        height: Float,
        media: NowPlayingState?,
        nowMillis: Long,
        shiftX: Float,
        shiftY: Float
    ) {
        if (media == null || media.title.isBlank()) return
        val u = min(width, height)
        val pillW = (width * 0.78f).coerceAtMost(u * 0.82f)
        val pillH = u * 0.115f
        val cx = width * 0.5f + shiftX
        val cy = height * 0.80f + shiftY

        rect.set(cx - pillW * 0.5f, cy - pillH * 0.5f, cx + pillW * 0.5f, cy + pillH * 0.5f)
        fillPaint.color = Color.argb(225, 18, 20, 27)
        canvas.drawRoundRect(rect, pillH * 0.34f, pillH * 0.34f, fillPaint)

        borderPaint.strokeWidth = 1.5f
        borderPaint.color = Color.argb(55, 255, 255, 255)
        canvas.drawRoundRect(rect, pillH * 0.34f, pillH * 0.34f, borderPaint)

        // Mini gradient album emblem
        val artPad = pillH * 0.18f
        val artSize = pillH - artPad * 2f
        artRect.set(rect.left + artPad, rect.top + artPad, rect.left + artPad + artSize, rect.bottom - artPad)
        fillPaint.shader = LinearGradient(
            artRect.left, artRect.top, artRect.right, artRect.bottom,
            Color.parseColor("#FF6B6B"), Color.parseColor("#7F5AF0"),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(artRect, artSize * 0.28f, artSize * 0.28f, fillPaint)
        fillPaint.shader = null

        // Track title & artist
        val textLeft = artRect.right + u * 0.025f
        val maxChars = 20
        val titleTrim = if (media.title.length > maxChars) media.title.take(maxChars - 1) + "…" else media.title
        val subRaw = if (media.artist.isNotBlank()) media.artist else if (media.isPlaying) "Playing" else "Paused"
        val subTrim = if (subRaw.length > maxChars + 2) subRaw.take(maxChars + 1) + "…" else subRaw

        textPaint.textAlign = Paint.Align.LEFT
        textPaint.textSize = u * 0.032f
        textPaint.color = Color.WHITE
        canvas.drawText(titleTrim, textLeft, cy - u * 0.005f, textPaint)

        textPaint.textSize = u * 0.025f
        textPaint.color = Color.argb(155, 255, 255, 255)
        canvas.drawText(subTrim, textLeft, cy + u * 0.028f, textPaint)

        // Right-side eq bars or play glyph
        val rightEdge = rect.right - artPad - u * 0.01f
        fillPaint.color = Color.WHITE
        if (media.isPlaying) {
            val phase = (nowMillis % 2000L) / 1000.0
            for (b in 0..2) {
                val bh = u * (0.012f + 0.022f * abs(sin(phase * Math.PI * 2.0 + b * 1.3)).toFloat())
                val bx = rightEdge - (2 - b) * u * 0.014f
                canvas.drawRect(bx - u * 0.004f, cy + u * 0.018f - bh, bx + u * 0.004f, cy + u * 0.018f, fillPaint)
            }
        } else {
            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.textSize = u * 0.036f
            textPaint.color = Color.WHITE
            canvas.drawText("▶", rightEdge, cy + u * 0.013f, textPaint)
        }
    }
}
