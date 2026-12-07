package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader

internal object DotAndDigitalRenderers {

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
            "nothing_dot_stacked" -> {
                p.drawTopDate(canvas, s, 0.14f)
                val dotStep = u * 0.030f
                val dotR = dotStep * 0.38f
                p.drawDotMatrixString(canvas, s.hhStr, cx, cy - u * 0.17f, dotStep, dotR, Color.WHITE)
                // Subtle dotted divider
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(cx - dotStep * 1.1f, cy, dotR * 0.8f, p.fillPaint)
                canvas.drawCircle(cx + dotStep * 1.1f, cy, dotR * 0.8f, p.fillPaint)
                p.drawDotMatrixString(canvas, s.mmStr, cx, cy + u * 0.17f, dotStep, dotR, Color.WHITE)
                if (s.showSeconds) {
                    p.textPaint.typeface = p.monoBold
                    p.textPaint.textSize = u * 0.042f
                    p.textPaint.color = s.accentColor
                    p.textPaint.textAlign = Paint.Align.CENTER
                    canvas.drawText(s.ssStr, cx, cy + u * 0.41f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.88f)
            }

            "nothing_dot_horizontal" -> {
                val leftX = s.width * 0.14f + s.shiftX
                val step = u * 0.022f
                val dotR = step * 0.38f
                val timeStr = "${s.hhStr}:${s.mmStr}"
                // Center dot string horizontally near left margin
                val totalCols = timeStr.length * 5 + (timeStr.length - 1) * 1.4f
                val w = (totalCols - 1f) * step
                p.drawDotMatrixString(
                    canvas,
                    timeStr,
                    leftX + w * 0.5f,
                    s.height * 0.34f + s.shiftY,
                    step,
                    dotR,
                    Color.WHITE
                )
                if (s.showDate) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.038f
                    p.textPaint.color = Color.argb(170, 255, 255, 255)
                    p.textPaint.textAlign = Paint.Align.LEFT
                    canvas.drawText(s.dateUpper, leftX, s.height * 0.43f + s.shiftY, p.textPaint)
                }
                if (s.showSeconds) {
                    p.textPaint.typeface = p.monoBold
                    p.textPaint.textSize = u * 0.04f
                    p.textPaint.color = s.accentColor
                    p.textPaint.textAlign = Paint.Align.LEFT
                    canvas.drawText("${s.ssStr}s", leftX, s.height * 0.48f + s.shiftY, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.88f)
            }

            "pixel_retro_horizontal" -> {
                p.drawTopDate(canvas, s, 0.14f)
                val step = u * 0.024f
                val sq = step * 0.43f
                p.drawDotMatrixString(
                    canvas,
                    "${s.hhStr}:${s.mmStr}",
                    cx,
                    cy - u * 0.08f,
                    step,
                    sq,
                    Color.WHITE,
                    squarePixels = true
                )
                if (s.showSeconds) {
                    p.drawDotMatrixString(
                        canvas,
                        s.ssStr,
                        cx,
                        cy + u * 0.16f,
                        step * 0.55f,
                        sq * 0.55f,
                        s.accentColor,
                        squarePixels = true
                    )
                }
                p.drawFooterInfo(canvas, s, 0.88f)
            }

            "neon_wireframe_flip" -> {
                p.drawTopDate(canvas, s, 0.12f)
                val cardW = u * 0.50f
                val cardH = u * 0.34f
                val corner = u * 0.04f
                val gap = u * 0.035f

                // Top flip card
                p.cardPaint.color = Color.parseColor("#131418")
                p.rectF.set(cx - cardW * 0.5f, cy - cardH - gap * 0.5f, cx + cardW * 0.5f, cy - gap * 0.5f)
                canvas.drawRoundRect(p.rectF, corner, corner, p.cardPaint)
                p.strokePaint.color = Color.argb(40, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.5f
                canvas.drawLine(p.rectF.left, p.rectF.centerY(), p.rectF.right, p.rectF.centerY(), p.strokePaint)
                p.drawMultiLineWireframeText(canvas, s.hhStr, cx, p.rectF.centerY() + u * 0.11f, u * 0.30f, s.accentColor)

                // Bottom flip card
                p.rectF2.set(cx - cardW * 0.5f, cy + gap * 0.5f, cx + cardW * 0.5f, cy + cardH + gap * 0.5f)
                canvas.drawRoundRect(p.rectF2, corner, corner, p.cardPaint)
                canvas.drawLine(p.rectF2.left, p.rectF2.centerY(), p.rectF2.right, p.rectF2.centerY(), p.strokePaint)
                p.drawMultiLineWireframeText(canvas, s.mmStr, cx, p.rectF2.centerY() + u * 0.11f, u * 0.30f, Color.WHITE)

                p.drawFooterInfo(canvas, s, 0.90f)
            }

            "heart_inline_digital" -> {
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.15f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(s.hhStr, cx - u * 0.06f, cy - u * 0.18f, p.textPaint)

                p.textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(s.mmStr, cx + u * 0.06f, cy - u * 0.18f, p.textPaint)

                // Crisp geometric heart in center
                val hy = cy - u * 0.225f
                val hs = u * 0.025f
                p.path.reset()
                p.path.moveTo(cx, hy + hs * 1.15f)
                p.path.cubicTo(cx - hs * 1.7f, hy + hs * 0.1f, cx - hs * 1.3f, hy - hs * 1.3f, cx, hy - hs * 0.35f)
                p.path.cubicTo(cx + hs * 1.3f, hy - hs * 1.3f, cx + hs * 1.7f, hy + hs * 0.1f, cx, hy + hs * 1.15f)
                p.path.close()
                p.accentPaint.color = s.accentColor
                canvas.drawPath(p.path, p.accentPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.textAlign = Paint.Align.CENTER
                    p.textPaint.color = Color.argb(170, 255, 255, 255)
                    canvas.drawText(s.dateFull, cx, cy - u * 0.11f, p.textPaint)
                }
                if (s.showSeconds) {
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.color = s.accentColor
                    canvas.drawText(s.ssStr, cx, cy - u * 0.05f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.88f)
            }

            "vertical_edge_clock" -> {
                canvas.save()
                val anchorX = s.width * 0.16f + s.shiftX
                val anchorY = s.height * 0.78f + s.shiftY
                canvas.rotate(-90f, anchorX, anchorY)
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.115f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText("${s.hhStr}:${s.mmStr}", anchorX, anchorY, p.textPaint)

                if (s.showDate) {
                    val timeW = p.textPaint.measureText("${s.hhStr}:${s.mmStr}   ")
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.042f
                    p.textPaint.color = s.accentColor
                    canvas.drawText(s.dateUpper, anchorX + timeW, anchorY - u * 0.01f, p.textPaint)
                }
                canvas.restore()
                p.drawFooterInfo(canvas, s, 0.90f)
            }

            "bold_stacked_minimal" -> {
                p.drawTopDate(canvas, s, 0.13f, uppercase = false)
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.27f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(s.hhStr, cx, cy - u * 0.05f, p.textPaint)
                canvas.drawText(s.mmStr, cx, cy + u * 0.21f, p.textPaint)
                if (s.showSeconds) {
                    p.textPaint.textSize = u * 0.045f
                    p.textPaint.color = s.accentColor
                    canvas.drawText(s.ssStr, cx, cy + u * 0.30f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "boxed_minimal_digital" -> {
                p.drawTopDate(canvas, s, 0.14f, uppercase = false)
                val boxW = u * 0.34f
                val boxH = u * 0.44f
                p.rectF.set(cx - boxW * 0.5f, cy - boxH * 0.5f, cx + boxW * 0.5f, cy + boxH * 0.5f)
                p.strokePaint.color = Color.argb(200, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.006f).coerceAtLeast(1.5f)
                canvas.drawRect(p.rectF, p.strokePaint)

                // Middle horizontal rule
                canvas.drawLine(
                    p.rectF.left + boxW * 0.16f,
                    cy,
                    p.rectF.right - boxW * 0.16f,
                    cy,
                    p.strokePaint
                )
                p.textPaint.typeface = p.sansRegular
                p.textPaint.textSize = u * 0.145f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(s.hhStr, cx, cy - u * 0.05f, p.textPaint)
                canvas.drawText(s.mmStr, cx, cy + u * 0.165f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "ultra_thin_stacked" -> {
                if (s.showDate) {
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.038f
                    p.textPaint.color = Color.argb(175, 255, 255, 255)
                    p.textPaint.textAlign = Paint.Align.LEFT
                    canvas.drawText(s.dateUpper, s.width * 0.14f + s.shiftX, s.height * 0.11f + s.shiftY, p.textPaint)
                }
                p.textPaint.typeface = p.sansThin
                p.textPaint.textSize = u * 0.34f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(s.hhStr, cx, cy - u * 0.06f, p.textPaint)
                canvas.drawText(s.mmStr, cx, cy + u * 0.25f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "bold_horizontal_left" -> {
                val leftX = s.width * 0.12f + s.shiftX
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.175f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText("${s.hhStr}:${s.mmStr}", leftX, s.height * 0.28f + s.shiftY, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.color = Color.argb(175, 255, 255, 255)
                    canvas.drawText(s.dateFull.uppercase(), leftX, s.height * 0.335f + s.shiftY, p.textPaint)
                }
                if (s.showSeconds) {
                    p.textPaint.textSize = u * 0.042f
                    p.textPaint.color = s.accentColor
                    canvas.drawText("SEC ${s.ssStr}", leftX, s.height * 0.39f + s.shiftY, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.88f)
            }

            "vertical_gradient_line" -> {
                val topY1 = s.height * 0.18f + s.shiftY
                val topY2 = cy - u * 0.08f
                val botY1 = cy + u * 0.10f
                val botY2 = s.height * 0.78f + s.shiftY
                val lineW = (u * 0.009f).coerceAtLeast(2f)

                p.strokePaint.strokeWidth = lineW
                p.strokePaint.shader = LinearGradient(
                    cx, topY1, cx, topY2,
                    Color.TRANSPARENT, Color.parseColor("#FFB48A"),
                    Shader.TileMode.CLAMP
                )
                canvas.drawLine(cx, topY1, cx, topY2, p.strokePaint)

                p.strokePaint.shader = LinearGradient(
                    cx, botY1, cx, botY2,
                    s.accentColor, Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
                canvas.drawLine(cx, botY1, cx, botY2, p.strokePaint)
                p.strokePaint.shader = null

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.115f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.01f, p.textPaint)
                if (s.showDate) {
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.color = Color.argb(175, 255, 255, 255)
                    canvas.drawText(s.dateFull, cx, cy + u * 0.065f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "coral_white_stacked" -> {
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.25f
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.color = s.accentColor
                canvas.drawText(s.hhStr, cx, cy - u * 0.06f, p.textPaint)
                p.textPaint.color = Color.WHITE
                canvas.drawText(s.mmStr, cx, cy + u * 0.18f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.86f, includeDate = true)
            }

            "neon_pill_digital" -> {
                val pillW = u * 0.56f
                val pillH = u * 0.22f
                p.rectF.set(cx - pillW * 0.5f, cy - pillH * 0.5f - u * 0.04f, cx + pillW * 0.5f, cy + pillH * 0.5f - u * 0.04f)
                p.accentStrokePaint.color = s.accentColor
                p.accentStrokePaint.strokeWidth = (u * 0.010f).coerceAtLeast(2f)
                canvas.drawRoundRect(p.rectF, pillH * 0.5f, pillH * 0.5f, p.accentStrokePaint)

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.135f
                p.textPaint.color = s.accentColor
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, p.rectF.centerY() + u * 0.047f, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.color = Color.WHITE
                    canvas.drawText(s.dateUpper, cx, p.rectF.bottom + u * 0.08f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "pill_status_stack" -> {
                val leftX = s.width * 0.15f + s.shiftX
                val topY = s.height * 0.20f + s.shiftY
                val pillW = u * 0.34f
                val pillH = u * 0.11f
                p.rectF.set(leftX, topY, leftX + pillW, topY + pillH)
                p.fillPaint.color = Color.WHITE
                canvas.drawRoundRect(p.rectF, pillH * 0.5f, pillH * 0.5f, p.fillPaint)

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.072f
                p.textPaint.color = Color.BLACK
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", p.rectF.centerX(), p.rectF.centerY() + u * 0.025f, p.textPaint)

                // Telemetry bullets below pill
                p.textPaint.typeface = p.sansCondensed
                p.textPaint.textSize = u * 0.040f
                p.textPaint.textAlign = Paint.Align.LEFT
                p.textPaint.color = Color.WHITE
                var lineY = topY + pillH + u * 0.09f
                if (s.showDate) {
                    canvas.drawText("• ${s.monthShort} ${s.dayOfMonth}, ${s.year}", leftX, lineY, p.textPaint)
                    lineY += u * 0.055f
                    p.textPaint.color = Color.argb(165, 255, 255, 255)
                    canvas.drawText("  ${s.dayOfWeekShort}", leftX, lineY, p.textPaint)
                    lineY += u * 0.075f
                }
                if (s.showBattery) {
                    p.textPaint.color = Color.WHITE
                    val chg = if (s.isCharging) " CHARGING" else ""
                    canvas.drawText("• BATTERY ${s.batteryPercent}%$chg", leftX, lineY, p.textPaint)
                    lineY += u * 0.065f
                }
                if (s.showSeconds) {
                    p.textPaint.color = s.accentColor
                    canvas.drawText("• SEC ${s.ssStr}", leftX, lineY, p.textPaint)
                }
            }

            "squircle_scallop_tiles" -> {
                val tileSize = u * 0.28f
                val gap = u * 0.04f
                val leftCx = cx - tileSize * 0.5f - gap * 0.5f
                val rightCx = cx + tileSize * 0.5f + gap * 0.5f
                val tileCy = cy - u * 0.04f

                p.rectF.set(leftCx - tileSize * 0.5f, tileCy - tileSize * 0.5f, leftCx + tileSize * 0.5f, tileCy + tileSize * 0.5f)
                p.accentPaint.color = s.accentColor
                canvas.drawRoundRect(p.rectF, tileSize * 0.25f, tileSize * 0.25f, p.accentPaint)

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.135f
                p.textPaint.color = Color.BLACK
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(s.hhStr, leftCx, tileCy + u * 0.048f, p.textPaint)

                // Right scalloped tile
                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.8f)
                p.drawScallopedCircle(canvas, rightCx, tileCy, tileSize * 0.50f, 8, tileSize * 0.045f, p.strokePaint)
                p.textPaint.color = Color.WHITE
                canvas.drawText(s.mmStr, rightCx, tileCy + u * 0.048f, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.color = Color.argb(180, 255, 255, 255)
                    canvas.drawText(s.dateUpper, cx, tileCy + tileSize * 0.5f + u * 0.11f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "rounded_card_pm" -> {
                val cardW = u * 0.62f
                val cardH = u * 0.42f
                p.rectF.set(cx - cardW * 0.5f, cy - cardH * 0.5f - u * 0.04f, cx + cardW * 0.5f, cy + cardH * 0.5f - u * 0.04f)
                p.cardPaint.color = Color.parseColor("#16171B")
                canvas.drawRoundRect(p.rectF, u * 0.08f, u * 0.08f, p.cardPaint)

                p.textPaint.typeface = p.sansCondensed
                p.textPaint.textSize = u * 0.34f
                p.textPaint.color = Color.argb(230, 235, 235, 240)
                p.textPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(s.hhStr, p.rectF.centerX() + u * 0.06f, p.rectF.centerY() + u * 0.12f, p.textPaint)

                p.textPaint.textSize = u * 0.15f
                p.textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(s.mmStr, p.rectF.centerX() + u * 0.08f, p.rectF.centerY() - u * 0.02f, p.textPaint)

                // PM / 24H pill
                p.rectF2.set(
                    p.rectF.centerX() + u * 0.085f,
                    p.rectF.centerY() + u * 0.025f,
                    p.rectF.right - u * 0.055f,
                    p.rectF.centerY() + u * 0.125f
                )
                p.fillPaint.color = Color.argb(60, 255, 255, 255)
                canvas.drawRoundRect(p.rectF2, u * 0.02f, u * 0.02f, p.fillPaint)
                p.textPaint.textSize = u * 0.052f
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.color = s.accentColor
                canvas.drawText(s.amPmStr, p.rectF2.centerX(), p.rectF2.centerY() + u * 0.018f, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.color = Color.argb(180, 255, 255, 255)
                    canvas.drawText(s.dateUpper, cx, p.rectF.bottom + u * 0.08f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "hairline_rounded_thin" -> {
                p.drawTopDate(canvas, s, 0.12f, uppercase = false)
                p.textPaint.typeface = p.sansThin
                p.textPaint.textSize = u * 0.31f
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.color = s.accentColor
                canvas.drawText(s.hhStr, cx, cy - u * 0.04f, p.textPaint)
                canvas.drawText(s.mmStr, cx, cy + u * 0.25f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            "clean_rounded_stack" -> {
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.25f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(s.hhStr, cx, cy - u * 0.05f, p.textPaint)
                canvas.drawText(s.mmStr, cx, cy + u * 0.19f, p.textPaint)
                if (s.showDate) {
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.035f
                    p.textPaint.color = Color.argb(175, 255, 255, 255)
                    canvas.drawText(s.dateUpper, cx, cy + u * 0.29f, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
            }

            else -> return false
        }
        return true
    }
}
