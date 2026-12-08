package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.monoclock.screensaver.data.ClockSettings
import com.monoclock.screensaver.service.NowPlayingState
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object EnhancementOverlays {

    private val rect = RectF()
    private val artRect = RectF()
    private val edgeRect = RectF()
    private val iconPath = Path()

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
        settings: ClockSettings,
        accentColor: Int,
        shiftX: Float,
        shiftY: Float
    ) {
        val u = min(width, height)
        val cx = width * 0.5f + shiftX

        // 1. Custom Weather, City & Temperature HUD pill (sharp Canvas vector icon)
        if (settings.showWeatherPill) {
            val cond = settings.weatherCondition.uppercase()
            val cleanSolar = (weatherLabel ?: "SOLAR DAY")
                .replace("🌅 ", "")
                .replace("☀ ", "")
                .replace("🌇 ", "")
                .replace("☾ ", "")
                .trim()
            val condWord = when (cond) {
                "SUNNY" -> "CLEAR"
                "CLOUDY" -> "CLOUDY"
                "RAIN" -> "RAIN"
                "STORM" -> "STORM"
                "SNOW" -> "SNOW"
                "NIGHT" -> "NIGHT SKY"
                else -> cleanSolar.ifBlank { "SOLAR SKY" }
            }
            val city = settings.cityName.trim().uppercase()
            val temp = settings.weatherTemp.trim()

            val displayLabel = buildString {
                if (city.isNotEmpty()) append(city)
                if (temp.isNotEmpty()) {
                    if (isNotEmpty()) append("  •  ")
                    append(temp)
                }
                if (isNotEmpty()) append("  •  ")
                append(condWord)
            }

            if (displayLabel.isNotBlank()) {
                val cy = (height * 0.072f).coerceAtLeast(u * 0.115f) + shiftY
                textPaint.textSize = u * 0.030f
                textPaint.textAlign = Paint.Align.LEFT
                val textW = textPaint.measureText(displayLabel)
                val iconSpace = u * 0.044f
                val padH = u * 0.034f
                val pillW = iconSpace + textW + padH * 2f
                val pillH = u * 0.062f

                rect.set(cx - pillW * 0.5f, cy - pillH * 0.5f, cx + pillW * 0.5f, cy + pillH * 0.5f)
                fillPaint.color = Color.argb(220, 15, 17, 24)
                canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, fillPaint)

                borderPaint.strokeWidth = 1.4f
                borderPaint.color = Color.argb(85, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, borderPaint)

                val iconCx = rect.left + padH + u * 0.015f
                drawWeatherVectorIcon(canvas, cond, cleanSolar, iconCx, cy, u * 0.017f, accentColor)

                textPaint.color = Color.argb(240, 255, 255, 255)
                canvas.drawText(displayLabel, rect.left + padH + iconSpace, cy + u * 0.0105f, textPaint)
            }
        }

        // 2. Optional Custom City/Name/Note HUD badge above footer
        val tag = settings.customTagline.trim()
        if (tag.isNotEmpty()) {
            val tagY = height * 0.858f + shiftY
            textPaint.textSize = u * 0.028f
            textPaint.textAlign = Paint.Align.CENTER
            val tw = textPaint.measureText(tag)
            val pw = tw + u * 0.065f
            val ph = u * 0.050f
            rect.set(cx - pw * 0.5f, tagY - ph * 0.5f, cx + pw * 0.5f, tagY + ph * 0.5f)
            fillPaint.color = Color.argb(195, 15, 17, 24)
            canvas.drawRoundRect(rect, ph * 0.5f, ph * 0.5f, fillPaint)
            borderPaint.strokeWidth = 1.2f
            borderPaint.color = Color.argb(95, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
            canvas.drawRoundRect(rect, ph * 0.5f, ph * 0.5f, borderPaint)
            textPaint.color = Color.argb(230, 255, 255, 255)
            canvas.drawText(tag, cx, tagY + u * 0.0095f, textPaint)
        }
    }

    private fun drawWeatherVectorIcon(
        canvas: Canvas,
        cond: String,
        solarFallback: String,
        ix: Float,
        iy: Float,
        r: Float,
        accentColor: Int
    ) {
        val effective = when {
            cond != "AUTO" -> cond
            solarFallback.contains("NIGHT", ignoreCase = true) -> "NIGHT"
            solarFallback.contains("DAWN", ignoreCase = true) || solarFallback.contains("GOLDEN", ignoreCase = true) -> "SUNSET"
            else -> "SUNNY"
        }
        when (effective) {
            "NIGHT" -> {
                fillPaint.color = Color.parseColor("#DCE7FF")
                canvas.drawCircle(ix, iy, r * 0.72f, fillPaint)
                fillPaint.color = Color.argb(245, 15, 17, 24)
                canvas.drawCircle(ix + r * 0.32f, iy - r * 0.25f, r * 0.60f, fillPaint)
            }
            "CLOUDY" -> {
                fillPaint.color = Color.parseColor("#CBD5E1")
                canvas.drawCircle(ix - r * 0.30f, iy + r * 0.14f, r * 0.42f, fillPaint)
                canvas.drawCircle(ix + r * 0.32f, iy + r * 0.16f, r * 0.38f, fillPaint)
                canvas.drawCircle(ix + r * 0.02f, iy - r * 0.12f, r * 0.52f, fillPaint)
            }
            "RAIN" -> {
                fillPaint.color = Color.parseColor("#CBD5E1")
                canvas.drawCircle(ix - r * 0.28f, iy - r * 0.06f, r * 0.36f, fillPaint)
                canvas.drawCircle(ix + r * 0.28f, iy - r * 0.04f, r * 0.34f, fillPaint)
                canvas.drawCircle(ix, iy - r * 0.26f, r * 0.44f, fillPaint)
                borderPaint.color = Color.parseColor("#7FE5FF")
                borderPaint.strokeWidth = (r * 0.18f).coerceAtLeast(1.3f)
                canvas.drawLine(ix - r * 0.25f, iy + r * 0.32f, ix - r * 0.35f, iy + r * 0.74f, borderPaint)
                canvas.drawLine(ix + r * 0.20f, iy + r * 0.32f, ix + r * 0.10f, iy + r * 0.74f, borderPaint)
            }
            "STORM" -> {
                fillPaint.color = Color.parseColor("#94A3B8")
                canvas.drawCircle(ix - r * 0.28f, iy - r * 0.12f, r * 0.36f, fillPaint)
                canvas.drawCircle(ix + r * 0.28f, iy - r * 0.10f, r * 0.34f, fillPaint)
                canvas.drawCircle(ix, iy - r * 0.30f, r * 0.42f, fillPaint)
                borderPaint.color = Color.parseColor("#FFD166")
                borderPaint.strokeWidth = (r * 0.18f).coerceAtLeast(1.5f)
                iconPath.reset()
                iconPath.moveTo(ix + r * 0.10f, iy + r * 0.10f)
                iconPath.lineTo(ix - r * 0.18f, iy + r * 0.45f)
                iconPath.lineTo(ix + r * 0.08f, iy + r * 0.48f)
                iconPath.lineTo(ix - r * 0.15f, iy + r * 0.85f)
                canvas.drawPath(iconPath, borderPaint)
            }
            "SNOW" -> {
                borderPaint.color = Color.parseColor("#BAE6FD")
                borderPaint.strokeWidth = (r * 0.15f).coerceAtLeast(1.3f)
                for (k in 0..2) {
                    val a = Math.toRadians(k * 60.0)
                    val dx = (r * 0.72f * cos(a)).toFloat()
                    val dy = (r * 0.72f * sin(a)).toFloat()
                    canvas.drawLine(ix - dx, iy - dy, ix + dx, iy + dy, borderPaint)
                }
            }
            else -> {
                // SUNNY / SUNSET orb + rays
                fillPaint.color = if (effective == "SUNSET") accentColor else Color.parseColor("#FFD166")
                canvas.drawCircle(ix, iy, r * 0.46f, fillPaint)
                borderPaint.color = fillPaint.color
                borderPaint.strokeWidth = (r * 0.15f).coerceAtLeast(1.2f)
                for (k in 0..7) {
                    val a = Math.toRadians(k * 45.0)
                    canvas.drawLine(
                        ix + (r * 0.62f * cos(a)).toFloat(), iy + (r * 0.62f * sin(a)).toFloat(),
                        ix + (r * 0.86f * cos(a)).toFloat(), iy + (r * 0.86f * sin(a)).toFloat(),
                        borderPaint
                    )
                }
            }
        }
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
