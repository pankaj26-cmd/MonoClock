package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.sin

internal object BalHanumanRenderer {

    private val workPath = Path()
    private val maskPath = Path()
    private val starPoints = floatArrayOf(
        0.10f, 0.12f, 0.88f, 0.14f, 0.22f, 0.22f, 0.78f, 0.24f,
        0.13f, 0.70f, 0.86f, 0.66f, 0.30f, 0.78f, 0.72f, 0.76f,
        0.91f, 0.41f, 0.08f, 0.44f, 0.50f, 0.10f, 0.42f, 0.84f
    )

    fun draw(canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy

        // Starfield
        p.fillPaint.color = Color.argb(95, 255, 255, 255)
        for (i in starPoints.indices step 2) {
            canvas.drawCircle(
                s.width * starPoints[i] + s.shiftX,
                s.height * starPoints[i + 1] + s.shiftY,
                (u * if (i % 4 == 0) 0.0042f else 0.0026f).coerceAtLeast(1f),
                p.fillPaint
            )
        }

        val sceneCy = cy - u * 0.07f
        val bob = if (s.showSeconds) (sin(s.continuousSecond * 2.0) * u * 0.011).toFloat() else 0f
        val sashWave = if (s.showSeconds) (sin(s.continuousSecond * 3.2) * u * 0.014).toFloat() else 0f

        // 1. Glowing Sun positioned upper-right
        val sunCx = cx + u * 0.15f
        val sunCy = sceneCy - u * 0.08f
        val sunR = u * 0.155f

        // Warm outer divine aura around the Sun
        p.fillPaint.shader = RadialGradient(
            sunCx, sunCy, sunR * 2.25f,
            intArrayOf(
                Color.argb(120, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                Color.argb(35, 255, 110, 30),
                Color.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(sunCx, sunCy, sunR * 2.25f, p.fillPaint)
        p.fillPaint.shader = null

        // Rotating shimmering solar rays
        val raySpin = Math.toRadians(s.continuousSecond * 4.5)
        p.strokePaint.strokeCap = Paint.Cap.ROUND
        for (i in 0 until 20) {
            val rad = raySpin + Math.toRadians(i * 18.0)
            val rEnd = sunR * (if (i % 2 == 0) 1.54f else 1.28f)
            p.strokePaint.color = Color.argb(if (i % 2 == 0) 140 else 70, 255, 210, 102)
            p.strokePaint.strokeWidth = (u * if (i % 2 == 0) 0.007f else 0.004f).coerceAtLeast(1.2f)
            canvas.drawLine(
                sunCx + (sunR * 1.04f * cos(rad)).toFloat(),
                sunCy + (sunR * 1.04f * sin(rad)).toFloat(),
                sunCx + (rEnd * cos(rad)).toFloat(),
                sunCy + (rEnd * sin(rad)).toFloat(),
                p.strokePaint
            )
        }

        // Main Sun sphere
        p.fillPaint.shader = RadialGradient(
            sunCx + sunR * 0.2f, sunCy - sunR * 0.25f, sunR * 1.35f,
            intArrayOf(Color.parseColor("#FFF7B2"), s.accentColor, Color.parseColor("#E65C00")),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(sunCx, sunCy, sunR, p.fillPaint)
        p.fillPaint.shader = null

        // 2. Soft backlit clouds beneath Bal Hanuman
        val hCx = cx - u * 0.11f
        val hCy = sceneCy + u * 0.05f + bob
        val sc = u * 0.115f

        drawCloud(canvas, cx - u * 0.16f, sceneCy + u * 0.20f, u * 0.058f, p)
        drawCloud(canvas, cx + u * 0.08f, sceneCy + u * 0.22f, u * 0.044f, p)

        // 3. Bal Hanuman — Hero Vector Illustration
        // Subtle warm golden halo behind Bal Hanuman
        p.fillPaint.shader = RadialGradient(
            hCx, hCy - sc * 0.2f, sc * 1.85f,
            intArrayOf(Color.argb(55, 255, 179, 71), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(hCx, hCy - sc * 0.2f, sc * 1.85f, p.fillPaint)
        p.fillPaint.shader = null

        // Graceful S-curved tail with spiral curl
        workPath.reset()
        workPath.moveTo(hCx - sc * 0.45f, hCy + sc * 0.55f)
        workPath.cubicTo(
            hCx - sc * 1.35f, hCy + sc * 0.95f + sashWave * 0.4f,
            hCx - sc * 1.95f, hCy + sc * 0.05f,
            hCx - sc * 1.48f, hCy - sc * 0.55f + sashWave * 0.5f
        )
        workPath.cubicTo(
            hCx - sc * 1.22f, hCy - sc * 0.88f,
            hCx - sc * 0.85f, hCy - sc * 0.65f,
            hCx - sc * 1.05f, hCy - sc * 0.35f
        )
        p.strokePaint.color = Color.parseColor("#E5935A")
        p.strokePaint.strokeWidth = (sc * 0.14f).coerceAtLeast(2.4f)
        canvas.drawPath(workPath, p.strokePaint)

        // Fluttering saffron scarf (Angavastram) trailing in flight
        workPath.reset()
        workPath.moveTo(hCx - sc * 0.18f, hCy - sc * 0.08f)
        workPath.cubicTo(
            hCx - sc * 0.85f, hCy - sc * 0.05f + sashWave,
            hCx - sc * 1.32f, hCy + sc * 0.38f + sashWave,
            hCx - sc * 1.52f, hCy + sc * 0.22f + sashWave * 1.2f
        )
        workPath.lineTo(hCx - sc * 1.35f, hCy + sc * 0.48f + sashWave)
        workPath.cubicTo(
            hCx - sc * 0.95f, hCy + sc * 0.48f + sashWave * 0.6f,
            hCx - sc * 0.55f, hCy + sc * 0.24f,
            hCx - sc * 0.10f, hCy + sc * 0.15f
        )
        workPath.close()
        p.fillPaint.shader = LinearGradient(
            hCx - sc * 1.5f, hCy, hCx, hCy,
            Color.parseColor("#FF8822"), Color.parseColor("#FF4E1A"),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(workPath, p.fillPaint)
        p.fillPaint.shader = null

        // Trailing & bent flying legs
        p.strokePaint.color = Color.parseColor("#EB9E68")
        p.strokePaint.strokeWidth = (sc * 0.24f).coerceAtLeast(3.2f)
        // Back leg trailing
        canvas.drawLine(hCx - sc * 0.26f, hCy + sc * 0.58f, hCx - sc * 0.82f, hCy + sc * 0.98f, p.strokePaint)
        // Front bent knee
        workPath.reset()
        workPath.moveTo(hCx + sc * 0.08f, hCy + sc * 0.52f)
        workPath.lineTo(hCx + sc * 0.36f, hCy + sc * 0.78f)
        workPath.lineTo(hCx - sc * 0.05f, hCy + sc * 1.05f)
        canvas.drawPath(workPath, p.strokePaint)

        // Golden anklets (Nupur)
        p.fillPaint.color = Color.parseColor("#FFD166")
        canvas.drawCircle(hCx - sc * 0.78f, hCy + sc * 0.95f, (sc * 0.09f).coerceAtLeast(1.6f), p.fillPaint)
        canvas.drawCircle(hCx - sc * 0.03f, hCy + sc * 1.02f, (sc * 0.09f).coerceAtLeast(1.6f), p.fillPaint)

        // Draped saffron Dhoti with gold border
        workPath.reset()
        workPath.moveTo(hCx - sc * 0.44f, hCy + sc * 0.26f)
        workPath.lineTo(hCx + sc * 0.28f, hCy + sc * 0.22f)
        workPath.quadTo(hCx + sc * 0.34f, hCy + sc * 0.68f, hCx + sc * 0.02f, hCy + sc * 0.84f)
        workPath.lineTo(hCx - sc * 0.58f, hCy + sc * 0.78f)
        workPath.close()
        p.fillPaint.color = Color.parseColor("#FF5E1A")
        canvas.drawPath(workPath, p.fillPaint)

        // Golden waistband on dhoti
        p.strokePaint.color = Color.parseColor("#FFD166")
        p.strokePaint.strokeWidth = (sc * 0.08f).coerceAtLeast(1.5f)
        canvas.drawLine(hCx - sc * 0.42f, hCy + sc * 0.28f, hCx + sc * 0.26f, hCy + sc * 0.24f, p.strokePaint)

        // Torso
        workPath.reset()
        workPath.moveTo(hCx - sc * 0.35f, hCy - sc * 0.16f)
        workPath.lineTo(hCx + sc * 0.28f, hCy - sc * 0.14f)
        workPath.lineTo(hCx + sc * 0.25f, hCy + sc * 0.27f)
        workPath.lineTo(hCx - sc * 0.40f, hCy + sc * 0.28f)
        workPath.close()
        p.fillPaint.color = Color.parseColor("#F4AD77")
        canvas.drawPath(workPath, p.fillPaint)

        // Sacred Janeu (diagonal thread) & pearl garland
        p.strokePaint.color = Color.argb(210, 255, 245, 220)
        p.strokePaint.strokeWidth = (sc * 0.045f).coerceAtLeast(1.1f)
        canvas.drawLine(hCx - sc * 0.22f, hCy - sc * 0.14f, hCx + sc * 0.22f, hCy + sc * 0.24f, p.strokePaint)

        p.strokePaint.color = Color.parseColor("#FFD166")
        p.strokePaint.strokeWidth = (sc * 0.075f).coerceAtLeast(1.5f)
        canvas.drawArc(
            hCx - sc * 0.22f, hCy - sc * 0.22f,
            hCx + sc * 0.22f, hCy + sc * 0.12f,
            15f, 150f, false, p.strokePaint
        )

        // Reaching arms holding/cradling the Sun
        val handTopX = sunCx - sunR * 0.78f
        val handTopY = sunCy + sunR * 0.15f
        val handBotX = sunCx - sunR * 0.62f
        val handBotY = sunCy + sunR * 0.54f

        p.strokePaint.color = Color.parseColor("#E3925B")
        p.strokePaint.strokeWidth = (sc * 0.21f).coerceAtLeast(3f)
        canvas.drawLine(hCx + sc * 0.16f, hCy - sc * 0.06f, handTopX, handTopY, p.strokePaint)

        p.strokePaint.color = Color.parseColor("#F4AD77")
        canvas.drawLine(hCx + sc * 0.06f, hCy + sc * 0.12f, handBotX, handBotY, p.strokePaint)

        // Golden wrist bracelets (Kadas) & palms
        p.fillPaint.color = Color.parseColor("#FFD166")
        canvas.drawCircle(handTopX - sc * 0.08f, handTopY + sc * 0.02f, (sc * 0.10f).coerceAtLeast(1.8f), p.fillPaint)
        canvas.drawCircle(handBotX - sc * 0.08f, handBotY - sc * 0.02f, (sc * 0.10f).coerceAtLeast(1.8f), p.fillPaint)
        p.fillPaint.color = Color.parseColor("#FAD3AE")
        canvas.drawCircle(handTopX, handTopY, (sc * 0.12f).coerceAtLeast(2f), p.fillPaint)
        canvas.drawCircle(handBotX, handBotY, (sc * 0.12f).coerceAtLeast(2f), p.fillPaint)

        // Head & Ears
        val headX = hCx + sc * 0.16f
        val headY = hCy - sc * 0.56f
        val headR = sc * 0.49f

        // Back ear & Kundal earring
        p.fillPaint.color = Color.parseColor("#E3925B")
        canvas.drawCircle(headX - headR * 0.90f, headY + headR * 0.08f, headR * 0.26f, p.fillPaint)
        p.strokePaint.color = Color.parseColor("#FFD166")
        p.strokePaint.strokeWidth = (headR * 0.09f).coerceAtLeast(1.4f)
        canvas.drawCircle(headX - headR * 0.90f, headY + headR * 0.36f, headR * 0.17f, p.strokePaint)

        // Dark curly hair tuft behind crown
        p.fillPaint.color = Color.parseColor("#1B181E")
        canvas.drawCircle(headX - headR * 0.35f, headY - headR * 0.48f, headR * 0.52f, p.fillPaint)
        canvas.drawCircle(headX - headR * 0.66f, headY - headR * 0.18f, headR * 0.34f, p.fillPaint)

        // Main head sphere
        p.fillPaint.color = Color.parseColor("#F4AD77")
        canvas.drawCircle(headX, headY, headR, p.fillPaint)

        // Heart/oval cream facial mask + cute puffed cheek
        maskPath.reset()
        maskPath.addOval(
            headX - headR * 0.42f, headY - headR * 0.48f,
            headX + headR * 0.92f, headY + headR * 0.56f,
            Path.Direction.CW
        )
        p.fillPaint.color = Color.parseColor("#FCE0C2")
        canvas.drawPath(maskPath, p.fillPaint)

        // Cute rounded puffed cheek
        p.fillPaint.color = Color.argb(115, 255, 130, 110)
        canvas.drawCircle(headX + headR * 0.22f, headY + headR * 0.22f, headR * 0.20f, p.fillPaint)

        // Playful open mouth taking a nibble near the glowing Sun
        p.fillPaint.color = Color.parseColor("#C93428")
        canvas.drawOval(
            headX + headR * 0.46f, headY + headR * 0.18f,
            headX + headR * 0.88f, headY + headR * 0.46f,
            p.fillPaint
        )

        // Big expressive sparkling eye looking at the Sun
        val eyeX = headX + headR * 0.38f
        val eyeY = headY - headR * 0.08f
        p.fillPaint.color = Color.parseColor("#181312")
        canvas.drawCircle(eyeX, eyeY, (headR * 0.18f).coerceAtLeast(2f), p.fillPaint)
        p.fillPaint.color = Color.WHITE
        canvas.drawCircle(eyeX + headR * 0.06f, eyeY - headR * 0.06f, (headR * 0.07f).coerceAtLeast(1f), p.fillPaint)
        canvas.drawCircle(eyeX - headR * 0.05f, eyeY + headR * 0.06f, (headR * 0.035f).coerceAtLeast(0.6f), p.fillPaint)

        // Cute raised eyebrow
        p.strokePaint.color = Color.parseColor("#3B2418")
        p.strokePaint.strokeWidth = (headR * 0.07f).coerceAtLeast(1.2f)
        canvas.drawArc(
            eyeX - headR * 0.20f, eyeY - headR * 0.34f,
            eyeX + headR * 0.20f, eyeY - headR * 0.12f,
            200f, 140f, false, p.strokePaint
        )

        // Sacred bright red Tilak on forehead
        workPath.reset()
        workPath.moveTo(headX + headR * 0.16f, headY - headR * 0.26f)
        workPath.lineTo(headX + headR * 0.06f, headY - headR * 0.58f)
        workPath.lineTo(headX + headR * 0.26f, headY - headR * 0.56f)
        workPath.close()
        p.fillPaint.color = Color.parseColor("#FF3B30")
        canvas.drawPath(workPath, p.fillPaint)

        // Ornate Golden Mukut (Crown) with ruby jewel
        canvas.save()
        canvas.rotate(-14f, headX, headY)
        workPath.reset()
        workPath.moveTo(headX - headR * 0.72f, headY - headR * 0.52f)
        workPath.lineTo(headX - headR * 0.50f, headY - headR * 1.15f)
        workPath.lineTo(headX - headR * 0.20f, headY - headR * 0.92f)
        workPath.lineTo(headX, headY - headR * 1.62f)
        workPath.lineTo(headX + headR * 0.24f, headY - headR * 0.92f)
        workPath.lineTo(headX + headR * 0.54f, headY - headR * 1.12f)
        workPath.lineTo(headX + headR * 0.70f, headY - headR * 0.52f)
        workPath.close()
        p.fillPaint.shader = LinearGradient(
            headX, headY - headR * 1.6f, headX, headY - headR * 0.5f,
            Color.parseColor("#FFF099"), Color.parseColor("#D98A1C"),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(workPath, p.fillPaint)
        p.fillPaint.shader = null

        // Crown base band & center ruby
        p.fillPaint.color = Color.parseColor("#FF3B30")
        canvas.drawCircle(headX, headY - headR * 0.85f, (headR * 0.13f).coerceAtLeast(1.6f), p.fillPaint)
        canvas.restore()

        // 4. Crisp AMOLED Clock & Date/Battery below
        p.textPaint.typeface = p.sansBold
        p.textPaint.textSize = if (s.showSeconds) u * 0.105f else u * 0.125f
        p.textPaint.color = Color.WHITE
        p.textPaint.textAlign = Paint.Align.CENTER
        val timeText = if (s.showSeconds) "${s.hhStr}:${s.mmStr}:${s.ssStr}" else "${s.hhStr}:${s.mmStr}"
        canvas.drawText(timeText, cx, sceneCy + u * 0.35f, p.textPaint)
        p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
    }

    private fun drawCloud(canvas: Canvas, cx: Float, cy: Float, r: Float, p: ClockCanvasPrimitives) {
        p.fillPaint.color = Color.argb(48, 255, 226, 185)
        canvas.drawCircle(cx, cy, r, p.fillPaint)
        canvas.drawCircle(cx - r * 0.8f, cy + r * 0.18f, r * 0.72f, p.fillPaint)
        canvas.drawCircle(cx + r * 0.82f, cy + r * 0.16f, r * 0.74f, p.fillPaint)
    }
}
