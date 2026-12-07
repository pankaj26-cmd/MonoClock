package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal object DragonAndGodzillaRenderer {

    private val bodyPath = Path()
    private val wingPath = Path()
    private val finPath = Path()

    fun drawRealisticDragon(
        variant: Int,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale
        val sc = u * 0.145f
        val flap = sin(s.continuousSecond * 3.2 + variant).toFloat()

        // Scene backdrop per artIdx
        when (artIdx) {
            1 -> {
                // Full moon & mountain peak behind dragon
                p.fillPaint.color = Color.argb(145, 220, 232, 255)
                canvas.drawCircle(ax + sc * 0.75f, ay - sc * 0.65f, sc * 0.55f, p.fillPaint)
                p.fillPaint.color = Color.parseColor("#13151D")
                bodyPath.reset()
                bodyPath.moveTo(ax - sc * 1.6f, ay + sc * 1.15f)
                bodyPath.lineTo(ax - sc * 0.4f, ay + sc * 0.35f)
                bodyPath.lineTo(ax + sc * 0.5f, ay + sc * 0.65f)
                bodyPath.lineTo(ax + sc * 1.6f, ay + sc * 1.15f)
                bodyPath.close()
                canvas.drawPath(bodyPath, p.fillPaint)
            }
            3 -> {
                // Eclipse flame ring
                p.strokePaint.color = Color.argb(165, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                p.strokePaint.strokeWidth = (sc * 0.09f).coerceAtLeast(1.8f)
                canvas.drawCircle(ax, ay, sc * 1.25f, p.strokePaint)
            }
        }

        // Subtle aura behind dragon
        p.fillPaint.shader = RadialGradient(
            ax, ay, sc * 1.85f,
            intArrayOf(Color.argb(65, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(ax, ay, sc * 1.85f, p.fillPaint)
        p.fillPaint.shader = null

        val tiltDeg = if (artIdx == 2) -18f else 0f
        canvas.save()
        canvas.rotate(tiltDeg, ax, ay)

        // 1. Bat-like Skeletal Webbed Dragon Wings (Left & Right)
        val wingLift = flap * sc * 0.38f
        // Far wing (slightly darker)
        wingPath.reset()
        wingPath.moveTo(ax - sc * 0.05f, ay - sc * 0.15f)
        wingPath.lineTo(ax + sc * 0.72f, ay - sc * 1.15f + wingLift * 0.8f)
        wingPath.lineTo(ax + sc * 1.18f, ay - sc * 0.55f + wingLift)
        wingPath.quadTo(ax + sc * 0.80f, ay - sc * 0.40f + wingLift * 0.6f, ax + sc * 0.68f, ay - sc * 0.08f)
        wingPath.quadTo(ax + sc * 0.35f, ay - sc * 0.15f, ax - sc * 0.05f, ay - sc * 0.02f)
        wingPath.close()
        p.fillPaint.color = Color.argb(165, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
        canvas.drawPath(wingPath, p.fillPaint)

        // Near dominant wing with finger ribs
        wingPath.reset()
        wingPath.moveTo(ax + sc * 0.08f, ay - sc * 0.10f)
        wingPath.lineTo(ax + sc * 0.52f, ay - sc * 1.35f - wingLift)
        wingPath.lineTo(ax + sc * 1.35f, ay - sc * 0.90f - wingLift * 1.1f)
        wingPath.quadTo(ax + sc * 1.02f, ay - sc * 0.52f - wingLift * 0.5f, ax + sc * 0.95f, ay - sc * 0.15f)
        wingPath.quadTo(ax + sc * 0.62f, ay - sc * 0.28f, ax + sc * 0.45f, ay + sc * 0.15f)
        wingPath.quadTo(ax + sc * 0.25f, ay - sc * 0.02f, ax + sc * 0.08f, ay + sc * 0.08f)
        wingPath.close()
        p.fillPaint.color = Color.argb(225, 22, 24, 32)
        canvas.drawPath(wingPath, p.fillPaint)
        p.strokePaint.color = s.accentColor
        p.strokePaint.strokeWidth = (sc * 0.055f).coerceAtLeast(1.3f)
        canvas.drawPath(wingPath, p.strokePaint)

        // Wing skeletal struts
        canvas.drawLine(ax + sc * 0.48f, ay - sc * 1.25f - wingLift, ax + sc * 0.45f, ay + sc * 0.10f, p.strokePaint)
        canvas.drawLine(ax + sc * 0.48f, ay - sc * 1.25f - wingLift, ax + sc * 0.92f, ay - sc * 0.16f, p.strokePaint)

        // 2. Sculpted Dragon Body, Muscular Neck, Horned Skull & Tail
        bodyPath.reset()
        // Sweeping barbed tail from lower right curving up to torso
        bodyPath.moveTo(ax + sc * 1.45f, ay + sc * 0.85f)
        bodyPath.cubicTo(
            ax + sc * 1.15f, ay + sc * 1.18f,
            ax + sc * 0.55f, ay + sc * 0.82f,
            ax + sc * 0.30f, ay + sc * 0.42f
        )
        // Lower belly & chest
        bodyPath.quadTo(ax + sc * 0.02f, ay + sc * 0.45f, ax - sc * 0.22f, ay + sc * 0.14f)
        // Curved neck up to horned jaw
        bodyPath.quadTo(ax - sc * 0.35f, ay - sc * 0.25f, ax - sc * 0.55f, ay - sc * 0.42f)
        // Lower jaw & open roaring mouth
        bodyPath.lineTo(ax - sc * 0.92f, ay - sc * 0.28f)
        bodyPath.lineTo(ax - sc * 0.68f, ay - sc * 0.46f)
        // Upper snout & sharp nose horn
        bodyPath.lineTo(ax - sc * 1.02f, ay - sc * 0.52f)
        bodyPath.lineTo(ax - sc * 0.88f, ay - sc * 0.62f)
        // Swept-back fierce dragon horns
        bodyPath.lineTo(ax - sc * 0.58f, ay - sc * 0.68f)
        bodyPath.lineTo(ax - sc * 0.24f, ay - sc * 0.96f)
        bodyPath.lineTo(ax - sc * 0.42f, ay - sc * 0.62f)
        // Neck & spine ridge back to tail
        bodyPath.quadTo(ax - sc * 0.08f, ay - sc * 0.28f, ax + sc * 0.22f, ay + sc * 0.02f)
        bodyPath.cubicTo(
            ax + sc * 0.65f, ay + sc * 0.36f,
            ax + sc * 1.10f, ay + sc * 0.96f,
            ax + sc * 1.45f, ay + sc * 0.85f
        )
        bodyPath.close()

        p.fillPaint.color = Color.WHITE
        canvas.drawPath(bodyPath, p.fillPaint)

        // Tail barbed spade tip
        finPath.reset()
        finPath.moveTo(ax + sc * 1.42f, ay + sc * 0.85f)
        finPath.lineTo(ax + sc * 1.66f, ay + sc * 0.72f)
        finPath.lineTo(ax + sc * 1.56f, ay + sc * 0.98f)
        finPath.close()
        p.fillPaint.color = s.accentColor
        canvas.drawPath(finPath, p.fillPaint)

        // Clawed forelimb & hindlimb
        p.strokePaint.color = Color.WHITE
        p.strokePaint.strokeWidth = (sc * 0.12f).coerceAtLeast(2f)
        canvas.drawLine(ax - sc * 0.14f, ay + sc * 0.20f, ax - sc * 0.35f, ay + sc * 0.58f, p.strokePaint)
        canvas.drawLine(ax + sc * 0.18f, ay + sc * 0.36f, ax + sc * 0.06f, ay + sc * 0.78f, p.strokePaint)

        // Glowing Dragon Eye Slit
        p.fillPaint.color = s.accentColor
        canvas.drawCircle(ax - sc * 0.66f, ay - sc * 0.56f, (sc * 0.06f).coerceAtLeast(1.4f), p.fillPaint)

        // Roaring Flame Stream from Dragon Jaw (on Fire variants)
        if (artIdx == 0 || artIdx == 3) {
            val firePhase = (s.continuousSecond * 1.6f) % 1f
            val mouthX = ax - sc * 0.96f
            val mouthY = ay - sc * 0.40f
            finPath.reset()
            finPath.moveTo(mouthX, mouthY)
            finPath.lineTo(mouthX - sc * 0.95f, mouthY - sc * 0.16f - flap * sc * 0.12f)
            finPath.lineTo(mouthX - sc * 0.82f, mouthY + sc * 0.22f)
            finPath.close()
            p.fillPaint.shader = LinearGradient(
                mouthX, mouthY, mouthX - sc * 0.95f, mouthY,
                Color.parseColor("#FFF099"), Color.argb(40, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(finPath, p.fillPaint)
            p.fillPaint.shader = null

            for (sp in 0..3) {
                val f = (firePhase + sp * 0.25f) % 1f
                p.fillPaint.color = Color.argb(((1f - f) * 235).toInt(), 255, 195, 70)
                canvas.drawCircle(mouthX - f * sc * 1.1f, mouthY + (sp - 1.5f) * sc * 0.09f, (sc * 0.055f).coerceAtLeast(1.4f), p.fillPaint)
            }
        }
        canvas.restore()
    }

    fun drawGodzilla(
        variant: Int,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale
        val sc = u * 0.14f

        val pulse = 0.65f + 0.35f * sin(s.continuousSecond * 3.5).toFloat()

        canvas.save()
        if (variant % 2 == 1) canvas.scale(-1f, 1f, ax, ay)

        // Optional city skyline silhouettes or ocean horizon
        if (artIdx == 1 || artIdx == 2) {
            p.fillPaint.color = Color.argb(45, 255, 255, 255)
            p.rectF.set(ax - sc * 1.75f, ay + sc * 0.15f, ax - sc * 1.25f, ay + sc * 1.05f)
            canvas.drawRect(p.rectF, p.fillPaint)
            p.rectF2.set(ax + sc * 1.15f, ay - sc * 0.10f, ax + sc * 1.65f, ay + sc * 1.05f)
            canvas.drawRect(p.rectF2, p.fillPaint)
        }

        // Ground line
        p.strokePaint.color = Color.argb(75, 255, 255, 255)
        p.strokePaint.strokeWidth = 1.6f
        canvas.drawLine(ax - sc * 1.85f, ay + sc * 1.05f, ax + sc * 1.85f, ay + sc * 1.05f, p.strokePaint)

        // 1. Atomic Dorsal Fins Charging Glow (tail -> spine -> neck)
        val finPositions = arrayOf(
            -0.42f to -0.68f,
            -0.55f to -0.42f,
            -0.65f to -0.10f,
            -0.72f to 0.22f,
            -0.88f to 0.52f,
            -1.15f to 0.78f
        )
        finPositions.forEachIndexed { idx, (fx, fy) ->
            val chargeLit = ((s.continuousSecond * 4f).toInt() % 6) <= (5 - idx)
            val finScale = if (idx == 2 || idx == 3) 1.35f else 0.90f
            finPath.reset()
            finPath.moveTo(ax + fx * sc, ay + fy * sc - sc * 0.10f)
            finPath.lineTo(ax + (fx - 0.32f * finScale) * sc, ay + (fy - 0.16f * finScale) * sc)
            finPath.lineTo(ax + (fx - 0.05f) * sc, ay + (fy + 0.14f) * sc)
            finPath.close()

            p.fillPaint.color = if (chargeLit) {
                Color.argb((235 * pulse).toInt().coerceIn(120, 255), Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
            } else {
                Color.argb(120, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
            }
            canvas.drawPath(finPath, p.fillPaint)
        }

        // 2. Massive Godzilla Kaiju Body Silhouette
        bodyPath.reset()
        // Tail tip curling along ground
        bodyPath.moveTo(ax - sc * 1.65f, ay + sc * 0.95f)
        bodyPath.cubicTo(
            ax - sc * 1.15f, ay + sc * 1.08f,
            ax - sc * 0.80f, ay + sc * 0.85f,
            ax - sc * 0.52f, ay + sc * 0.65f
        )
        // Heavy muscular leg & foot
        bodyPath.lineTo(ax - sc * 0.42f, ay + sc * 1.04f)
        bodyPath.lineTo(ax - sc * 0.05f, ay + sc * 1.04f)
        bodyPath.lineTo(ax - sc * 0.12f, ay + sc * 0.66f)
        // Front leg
        bodyPath.lineTo(ax + sc * 0.08f, ay + sc * 1.04f)
        bodyPath.lineTo(ax + sc * 0.42f, ay + sc * 1.04f)
        bodyPath.lineTo(ax + sc * 0.25f, ay + sc * 0.55f)
        // Broad chest + short clawed arm
        bodyPath.lineTo(ax + sc * 0.32f, ay + sc * 0.05f)
        bodyPath.lineTo(ax + sc * 0.58f, ay + sc * 0.12f)
        bodyPath.lineTo(ax + sc * 0.22f, ay - sc * 0.12f)
        // Thick Kaiju neck & roaring jaws
        bodyPath.lineTo(ax + sc * 0.15f, ay - sc * 0.52f)
        bodyPath.lineTo(ax + sc * 0.65f, ay - sc * 0.42f) // Lower jaw
        bodyPath.lineTo(ax + sc * 0.28f, ay - sc * 0.62f) // Open mouth hinge
        bodyPath.lineTo(ax + sc * 0.72f, ay - sc * 0.74f) // Upper snout
        bodyPath.lineTo(ax + sc * 0.28f, ay - sc * 0.92f) // Brow ridge
        bodyPath.lineTo(ax - sc * 0.18f, ay - sc * 0.86f) // Back of skull
        // Back spine curve down to tail
        bodyPath.quadTo(ax - sc * 0.55f, ay - sc * 0.30f, ax - sc * 0.75f, ay + sc * 0.35f)
        bodyPath.quadTo(ax - sc * 1.15f, ay + sc * 0.85f, ax - sc * 1.65f, ay + sc * 0.95f)
        bodyPath.close()

        p.fillPaint.color = Color.parseColor("#1D212B")
        canvas.drawPath(bodyPath, p.fillPaint)
        p.strokePaint.color = Color.argb(185, 255, 255, 255)
        p.strokePaint.strokeWidth = (sc * 0.045f).coerceAtLeast(1.2f)
        canvas.drawPath(bodyPath, p.strokePaint)

        // Glowing Kaiju Eye
        p.fillPaint.color = s.accentColor
        canvas.drawCircle(ax + sc * 0.26f, ay - sc * 0.76f, (sc * 0.06f).coerceAtLeast(1.4f), p.fillPaint)

        // 3. Atomic Heat Breath Beam (on Atomic Breath / Roar variants)
        if (artIdx == 0 || artIdx == 3) {
            val mouthX = ax + sc * 0.56f
            val mouthY = ay - sc * 0.58f
            val beamEndX = ax + sc * 1.85f
            val beamEndY = if (artIdx == 3) ay - sc * 1.25f else ay - sc * 0.58f

            // Outer glowing beam aura
            p.strokePaint.shader = LinearGradient(
                mouthX, mouthY, beamEndX, beamEndY,
                Color.WHITE, Color.argb(30, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                Shader.TileMode.CLAMP
            )
            p.strokePaint.strokeWidth = (sc * 0.24f * pulse).coerceAtLeast(3f)
            p.strokePaint.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(mouthX, mouthY, beamEndX, beamEndY, p.strokePaint)
            p.strokePaint.shader = null

            // Inner white-hot plasma core
            p.strokePaint.color = Color.WHITE
            p.strokePaint.strokeWidth = (sc * 0.08f).coerceAtLeast(1.5f)
            canvas.drawLine(mouthX, mouthY, beamEndX * 0.95f + mouthX * 0.05f, beamEndY * 0.95f + mouthY * 0.05f, p.strokePaint)
        }
        canvas.restore()
    }
}
