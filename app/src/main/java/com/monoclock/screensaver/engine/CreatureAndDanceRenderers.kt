package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal object CreatureAndDanceRenderers {

    fun drawDotAnimal(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy
        val altFrame = s.showSeconds && (s.second % 2 == 1)

        p.drawTopDate(canvas, s, 0.13f)

        val dotStep = u * 0.036f
        val dotR = dotStep * 0.38f
        DotMatrixAnimals.drawSprite(
            canvas = canvas,
            index = variant,
            cx = cx,
            cy = cy - u * 0.10f,
            dotStep = dotStep,
            dotRadius = dotR,
            color = Color.WHITE,
            accentColor = s.accentColor,
            altFrame = altFrame,
            p = p
        )

        // Crisp Nothing dot-matrix or clean digital clock below creature
        if (variant % 2 == 0) {
            p.drawDotMatrixString(canvas, "${s.hhStr}:${s.mmStr}", cx, cy + u * 0.24f, u * 0.020f, u * 0.008f, Color.WHITE)
        } else {
            p.textPaint.typeface = p.monoBold
            p.textPaint.textSize = u * 0.135f
            p.textPaint.color = Color.WHITE
            p.textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.27f, p.textPaint)
        }
        p.drawFooterInfo(canvas, s, 0.90f)
    }

    fun drawDragon(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy

        p.drawTopDate(canvas, s, 0.12f)
        p.textPaint.typeface = p.sansBold
        p.textPaint.textSize = u * 0.145f
        p.textPaint.color = Color.WHITE
        p.textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.26f + s.shiftY, p.textPaint)

        // Undulating celestial dragon serpent + wings + ember breath
        val dCy = cy + u * 0.12f
        val phase = s.continuousSecond * 2.4 + variant * 0.6
        val segs = 14
        val span = u * 0.56f

        for (i in segs downTo 0) {
            val f = i / segs.toFloat()
            val sx = cx - span * 0.45f + f * span * 0.85f
            val sy = dCy + (sin(phase - f * 4.5) * u * 0.085).toFloat()
            val r = (u * (0.042f * (1f - f * 0.65f))).coerceAtLeast(2.2f)

            // Dorsal spikes
            if (i % 2 == 0 && i < segs - 1) {
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(sx, sy - r * 1.15f, (r * 0.40f).coerceAtLeast(1.4f), p.fillPaint)
            }
            p.fillPaint.color = if (i == 0) Color.WHITE else Color.argb(235 - i * 8, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
            canvas.drawCircle(sx, sy, r, p.fillPaint)
        }

        // Flapping wings near front torso
        val headX = cx - span * 0.45f
        val headY = dCy + (sin(phase) * u * 0.085).toFloat()
        val wingFlap = (sin(phase * 1.5) * u * 0.08).toFloat()
        p.strokePaint.color = Color.argb(195, 255, 255, 255)
        p.strokePaint.strokeWidth = (u * 0.010f).coerceAtLeast(1.8f)
        p.path.reset()
        p.path.moveTo(headX + u * 0.07f, headY)
        p.path.quadTo(headX + u * 0.02f, headY - u * 0.16f + wingFlap, headX + u * 0.19f, headY - u * 0.11f + wingFlap)
        canvas.drawPath(p.path, p.strokePaint)

        // Glowing ember particles breathing forward
        for (e in 0..3) {
            val ef = ((s.continuousSecond * 1.5f + e * 0.25f) % 1f)
            p.fillPaint.color = Color.argb(((1f - ef) * 230).toInt(), 255, 195, 70)
            canvas.drawCircle(headX - u * 0.04f - ef * u * 0.16f, headY + (sin(ef * 6f + e) * u * 0.02f), (u * 0.014f * (1f - ef * 0.5f)).coerceAtLeast(1.4f), p.fillPaint)
        }

        p.drawFooterInfo(canvas, s, 0.90f)
    }

    fun drawBirds(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy

        // Soft sun/moon halo behind flock
        p.fillPaint.color = Color.argb(55, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
        canvas.drawCircle(cx, cy - u * 0.05f, u * 0.22f, p.fillPaint)

        p.textPaint.typeface = p.sansBold
        p.textPaint.textSize = u * 0.145f
        p.textPaint.color = Color.WHITE
        p.textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.24f, p.textPaint)

        // Flock of 5 animated flapping birds
        val baseFlap = s.continuousSecond * 5.0 + variant
        val offsets = arrayOf(
            0f to -0.10f,
            -0.16f to -0.02f,
            0.16f to -0.04f,
            -0.25f to -0.15f,
            0.24f to -0.17f
        )
        offsets.forEachIndexed { idx, (ox, oy) ->
            val bx = cx + ox * u + (sin(s.continuousSecond * 0.7 + idx) * u * 0.025).toFloat()
            val by = cy + oy * u + (cos(s.continuousSecond * 0.9 + idx) * u * 0.020).toFloat()
            val span = u * (if (idx == 0) 0.11f else 0.068f)
            val flap = (sin(baseFlap + idx * 0.9) * span * 0.45).toFloat()

            p.strokePaint.color = if (idx == 0) s.accentColor else Color.WHITE
            p.strokePaint.strokeWidth = (u * (if (idx == 0) 0.014f else 0.009f)).coerceAtLeast(1.6f)
            p.strokePaint.strokeCap = Paint.Cap.ROUND
            p.path.reset()
            p.path.moveTo(bx - span, by - flap)
            p.path.quadTo(bx - span * 0.45f, by - span * 0.35f - flap * 0.4f, bx, by)
            p.path.quadTo(bx + span * 0.45f, by - span * 0.35f - flap * 0.4f, bx + span, by - flap)
            canvas.drawPath(p.path, p.strokePaint)
        }
        p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
    }

    fun drawElephant(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy

        p.drawTopDate(canvas, s, 0.13f)
        p.textPaint.typeface = p.sansBold
        p.textPaint.textSize = u * 0.145f
        p.textPaint.color = Color.WHITE
        p.textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.27f + s.shiftY, p.textPaint)

        // Sculpted walking Elephant silhouette with swinging trunk & water spray
        val eCy = cy + u * 0.10f
        val sc = u * 0.15f
        val walk = sin(s.continuousSecond * 2.4 + variant).toFloat()
        val trunkSwing = sin(s.continuousSecond * 2.8 + variant).toFloat() * sc * 0.20f

        // Ground shadow line
        p.strokePaint.color = Color.argb(55, 255, 255, 255)
        p.strokePaint.strokeWidth = 1.6f
        canvas.drawLine(cx - sc * 1.4f, eCy + sc * 0.92f, cx + sc * 1.4f, eCy + sc * 0.92f, p.strokePaint)

        // Body oval
        p.fillPaint.color = s.accentColor
        p.rectF.set(cx - sc * 0.92f, eCy - sc * 0.52f, cx + sc * 0.35f, eCy + sc * 0.38f)
        canvas.drawOval(p.rectF, p.fillPaint)

        // Head
        val headX = cx + sc * 0.42f
        val headY = eCy - sc * 0.26f
        canvas.drawCircle(headX, headY, sc * 0.42f, p.fillPaint)

        // Flapping Ear
        p.fillPaint.color = Color.argb(180, 20, 22, 30)
        canvas.drawOval(headX - sc * 0.34f, headY - sc * 0.24f, headX + sc * 0.05f, headY + sc * 0.26f, p.fillPaint)

        // Cute white eye + tusk
        p.fillPaint.color = Color.WHITE
        canvas.drawCircle(headX + sc * 0.18f, headY - sc * 0.08f, (sc * 0.06f).coerceAtLeast(1.4f), p.fillPaint)
        p.strokePaint.color = Color.WHITE
        p.strokePaint.strokeWidth = (sc * 0.07f).coerceAtLeast(1.4f)
        p.path.reset()
        p.path.moveTo(headX + sc * 0.24f, headY + sc * 0.12f)
        p.path.quadTo(headX + sc * 0.56f, headY + sc * 0.25f, headX + sc * 0.65f, headY + sc * 0.05f)
        canvas.drawPath(p.path, p.strokePaint)

        // Swinging Trunk
        p.strokePaint.color = s.accentColor
        p.strokePaint.strokeWidth = (sc * 0.20f).coerceAtLeast(3f)
        p.strokePaint.strokeCap = Paint.Cap.ROUND
        p.path.reset()
        p.path.moveTo(headX + sc * 0.32f, headY + sc * 0.02f)
        p.path.cubicTo(
            headX + sc * 0.78f, headY + sc * 0.16f,
            headX + sc * 0.90f + trunkSwing, headY - sc * 0.10f,
            headX + sc * 0.74f + trunkSwing, headY - sc * 0.40f
        )
        canvas.drawPath(p.path, p.strokePaint)

        // Water spray droplets on even variants
        if (variant % 2 == 0) {
            for (d in 0..2) {
                val df = ((s.continuousSecond * 1.4f + d * 0.33f) % 1f)
                p.fillPaint.color = Color.argb(((1f - df) * 200).toInt(), 127, 229, 255)
                canvas.drawCircle(headX + sc * 0.74f + trunkSwing + df * sc * 0.28f * (d - 1), headY - sc * 0.45f - df * sc * 0.40f, (sc * 0.05f).coerceAtLeast(1.4f), p.fillPaint)
            }
        }

        // Animated walking legs (4 pillars)
        p.strokePaint.color = s.accentColor
        p.strokePaint.strokeWidth = (sc * 0.22f).coerceAtLeast(3f)
        canvas.drawLine(cx - sc * 0.62f, eCy + sc * 0.20f, cx - sc * 0.62f - walk * sc * 0.14f, eCy + sc * 0.88f, p.strokePaint)
        canvas.drawLine(cx - sc * 0.30f, eCy + sc * 0.22f, cx - sc * 0.30f + walk * sc * 0.14f, eCy + sc * 0.88f, p.strokePaint)
        canvas.drawLine(cx + sc * 0.05f, eCy + sc * 0.22f, cx + sc * 0.05f - walk * sc * 0.14f, eCy + sc * 0.88f, p.strokePaint)
        canvas.drawLine(cx + sc * 0.32f, eCy + sc * 0.20f, cx + sc * 0.32f + walk * sc * 0.14f, eCy + sc * 0.88f, p.strokePaint)

        p.drawFooterInfo(canvas, s, 0.90f)
    }

    fun drawGirlDancing(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val u = s.unit
        val cx = s.cx
        val cy = s.cy

        p.drawTopDate(canvas, s, 0.12f)
        p.textPaint.typeface = p.sansBold
        p.textPaint.textSize = u * 0.145f
        p.textPaint.color = Color.WHITE
        p.textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.26f + s.shiftY, p.textPaint)

        val dCy = cy + u * 0.10f
        val sc = u * 0.15f
        val sway = sin(s.continuousSecond * 2.8 + variant).toFloat()
        val skirtSpin = cos(s.continuousSecond * 2.8 + variant).toFloat()

        // Soft stage spotlight glow behind dancer
        p.fillPaint.shader = RadialGradient(
            cx, dCy, sc * 1.9f,
            intArrayOf(Color.argb(70, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, dCy, sc * 1.9f, p.fillPaint)
        p.fillPaint.shader = null

        // Flowing ribbon arc sweeping behind dancer
        p.strokePaint.color = Color.argb(170, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
        p.strokePaint.strokeWidth = (sc * 0.07f).coerceAtLeast(1.4f)
        p.strokePaint.strokeCap = Paint.Cap.ROUND
        p.path.reset()
        p.path.moveTo(cx - sc * 1.15f, dCy - sc * 0.25f + sway * sc * 0.22f)
        p.path.cubicTo(
            cx - sc * 0.45f, dCy - sc * 0.95f,
            cx + sc * 0.55f, dCy + sc * 0.35f,
            cx + sc * 1.15f, dCy - sc * 0.45f - sway * sc * 0.22f
        )
        canvas.drawPath(p.path, p.strokePaint)

        // Head & hair bun
        val headX = cx + sway * sc * 0.08f
        val headY = dCy - sc * 0.72f
        p.fillPaint.color = Color.WHITE
        canvas.drawCircle(headX, headY, sc * 0.19f, p.fillPaint)
        canvas.drawCircle(headX - sc * 0.15f, headY - sc * 0.12f, sc * 0.09f, p.fillPaint)

        // Raised graceful dancing arms
        p.strokePaint.color = Color.WHITE
        p.strokePaint.strokeWidth = (sc * 0.10f).coerceAtLeast(1.8f)
        p.path.reset()
        p.path.moveTo(headX - sc * 0.04f, headY + sc * 0.25f)
        p.path.quadTo(headX - sc * 0.52f, headY - sc * 0.10f + sway * sc * 0.15f, headX - sc * 0.65f, headY - sc * 0.42f + sway * sc * 0.20f)
        p.path.moveTo(headX + sc * 0.04f, headY + sc * 0.25f)
        p.path.quadTo(headX + sc * 0.55f, headY + sc * 0.10f - sway * sc * 0.15f, headX + sc * 0.72f, headY - sc * 0.25f - sway * sc * 0.20f)
        canvas.drawPath(p.path, p.strokePaint)

        // Twirling flared dance skirt
        p.path.reset()
        p.path.moveTo(headX - sc * 0.10f, headY + sc * 0.25f)
        p.path.lineTo(headX + sc * 0.10f, headY + sc * 0.25f)
        p.path.lineTo(cx + sc * 0.65f + skirtSpin * sc * 0.16f, dCy + sc * 0.35f)
        p.path.quadTo(cx, dCy + sc * 0.48f, cx - sc * 0.65f + skirtSpin * sc * 0.16f, dCy + sc * 0.35f)
        p.path.close()
        p.fillPaint.color = s.accentColor
        canvas.drawPath(p.path, p.fillPaint)

        // Pointe dancing legs
        p.strokePaint.color = Color.WHITE
        p.strokePaint.strokeWidth = (sc * 0.10f).coerceAtLeast(1.8f)
        canvas.drawLine(cx - sc * 0.12f, dCy + sc * 0.36f, cx - sc * 0.08f, dCy + sc * 1.02f, p.strokePaint)
        canvas.drawLine(cx + sc * 0.12f, dCy + sc * 0.36f, cx + sc * 0.42f + sway * sc * 0.14f, dCy + sc * 0.85f, p.strokePaint)

        p.drawFooterInfo(canvas, s, 0.90f)
    }
}
