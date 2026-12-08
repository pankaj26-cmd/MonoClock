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
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale
        val sc = u * 0.145f
        val flap = sin(s.continuousSecond * 3.2 + variant).toFloat()

        // Subtle aura behind dragon
        p.fillPaint.shader = RadialGradient(
            ax, ay, sc * 1.95f,
            intArrayOf(Color.argb(65, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(ax, ay, sc * 1.95f, p.fillPaint)
        p.fillPaint.shader = null

        canvas.save()
        if (variant % 2 == 1 && variant != 7) canvas.scale(-1f, 1f, ax, ay)

        when (variant) {
            0, 4, 9, 13, 17, 18 -> drawEasternLungDragon(variant, canvas, ax, ay, sc, flap, s, p)
            5, 15 -> drawCrystalIceDragon(canvas, ax, ay, sc, flap, s, p)
            6, 12, 16 -> drawStormHydraDragon(canvas, ax, ay, sc, flap, s, p)
            7, 19 -> drawTwinOrbitalDragons(canvas, ax, ay, sc, s, p)
            else -> drawEuropeanFireDragon(variant, canvas, ax, ay, sc, flap, s, p)
        }

        canvas.restore()
    }

    private fun drawEuropeanFireDragon(
        variant: Int,
        canvas: Canvas,
        ax: Float,
        ay: Float,
        sc: Float,
        flap: Float,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val artIdx = (variant / 5) % 4
        if (artIdx == 1 || variant == 3) {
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
        } else if (artIdx == 2 || variant == 10) {
            p.strokePaint.color = Color.argb(175, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
            p.strokePaint.strokeWidth = (sc * 0.09f).coerceAtLeast(1.8f)
            canvas.drawCircle(ax, ay, sc * 1.25f, p.strokePaint)
        }

        val tiltDeg = if (artIdx == 2) -14f else 0f
        canvas.save()
        canvas.rotate(tiltDeg, ax, ay)

        val wingLift = flap * sc * 0.38f
        // Far wing
        wingPath.reset()
        wingPath.moveTo(ax - sc * 0.05f, ay - sc * 0.15f)
        wingPath.lineTo(ax + sc * 0.72f, ay - sc * 1.15f + wingLift * 0.8f)
        wingPath.lineTo(ax + sc * 1.18f, ay - sc * 0.55f + wingLift)
        wingPath.quadTo(ax + sc * 0.80f, ay - sc * 0.40f + wingLift * 0.6f, ax + sc * 0.68f, ay - sc * 0.08f)
        wingPath.quadTo(ax + sc * 0.35f, ay - sc * 0.15f, ax - sc * 0.05f, ay - sc * 0.02f)
        wingPath.close()
        p.fillPaint.color = Color.argb(165, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
        canvas.drawPath(wingPath, p.fillPaint)

        // Near dominant webbed wing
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

        canvas.drawLine(ax + sc * 0.48f, ay - sc * 1.25f - wingLift, ax + sc * 0.45f, ay + sc * 0.10f, p.strokePaint)
        canvas.drawLine(ax + sc * 0.48f, ay - sc * 1.25f - wingLift, ax + sc * 0.92f, ay - sc * 0.16f, p.strokePaint)

        // Sculpted Dragon Body, Horned Skull & Barbed Tail
        bodyPath.reset()
        bodyPath.moveTo(ax + sc * 1.45f, ay + sc * 0.85f)
        bodyPath.cubicTo(ax + sc * 1.15f, ay + sc * 1.18f, ax + sc * 0.55f, ay + sc * 0.82f, ax + sc * 0.30f, ay + sc * 0.42f)
        bodyPath.quadTo(ax + sc * 0.02f, ay + sc * 0.45f, ax - sc * 0.22f, ay + sc * 0.14f)
        bodyPath.quadTo(ax - sc * 0.35f, ay - sc * 0.25f, ax - sc * 0.55f, ay - sc * 0.42f)
        bodyPath.lineTo(ax - sc * 0.92f, ay - sc * 0.28f)
        bodyPath.lineTo(ax - sc * 0.68f, ay - sc * 0.46f)
        bodyPath.lineTo(ax - sc * 1.02f, ay - sc * 0.52f)
        bodyPath.lineTo(ax - sc * 0.88f, ay - sc * 0.62f)
        bodyPath.lineTo(ax - sc * 0.58f, ay - sc * 0.68f)
        bodyPath.lineTo(ax - sc * 0.24f, ay - sc * 0.96f)
        bodyPath.lineTo(ax - sc * 0.42f, ay - sc * 0.62f)
        bodyPath.quadTo(ax - sc * 0.08f, ay - sc * 0.28f, ax + sc * 0.22f, ay + sc * 0.02f)
        bodyPath.cubicTo(ax + sc * 0.65f, ay + sc * 0.36f, ax + sc * 1.10f, ay + sc * 0.96f, ax + sc * 1.45f, ay + sc * 0.85f)
        bodyPath.close()
        p.fillPaint.color = Color.WHITE
        canvas.drawPath(bodyPath, p.fillPaint)

        finPath.reset()
        finPath.moveTo(ax + sc * 1.42f, ay + sc * 0.85f)
        finPath.lineTo(ax + sc * 1.66f, ay + sc * 0.72f)
        finPath.lineTo(ax + sc * 1.56f, ay + sc * 0.98f)
        finPath.close()
        p.fillPaint.color = s.accentColor
        canvas.drawPath(finPath, p.fillPaint)

        p.strokePaint.color = Color.WHITE
        p.strokePaint.strokeWidth = (sc * 0.12f).coerceAtLeast(2f)
        canvas.drawLine(ax - sc * 0.14f, ay + sc * 0.20f, ax - sc * 0.35f, ay + sc * 0.58f, p.strokePaint)
        canvas.drawLine(ax + sc * 0.18f, ay + sc * 0.36f, ax + sc * 0.06f, ay + sc * 0.78f, p.strokePaint)

        p.fillPaint.color = s.accentColor
        canvas.drawCircle(ax - sc * 0.66f, ay - sc * 0.56f, (sc * 0.06f).coerceAtLeast(1.4f), p.fillPaint)

        // Roaring Flame Stream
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
        canvas.restore()
    }

    /** Eastern Celestial Chinese Lung: Wingless undulating serpent body, stag antlers, whiskers & Floating Dragon Pearl */
    private fun drawEasternLungDragon(
        variant: Int,
        canvas: Canvas,
        ax: Float,
        ay: Float,
        sc: Float,
        flap: Float,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        // Luminous Dragon Pearl held above snout
        val px = ax - sc * 0.95f
        val py = ay - sc * 0.52f + flap * sc * 0.10f
        p.fillPaint.shader = RadialGradient(
            px, py, sc * 0.42f,
            intArrayOf(Color.WHITE, s.accentColor, Color.TRANSPARENT),
            floatArrayOf(0.22f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(px, py, sc * 0.42f, p.fillPaint)
        p.fillPaint.shader = null
        p.fillPaint.color = Color.WHITE
        canvas.drawCircle(px, py, sc * 0.14f, p.fillPaint)

        // Sinuous tapered S-curved body spine (tail -> coils -> neck)
        val segs = 28
        for (i in segs downTo 0) {
            val f = i / segs.toFloat()
            val bx = ax + (f - 0.38f) * sc * 2.15f
            val by = ay + (sin(f * Math.PI * 2.4 + s.continuousSecond * 2.2 + variant) * sc * 0.45).toFloat()
            val br = sc * (0.04f + 0.22f * sin(f * Math.PI).toFloat() + (1f - f) * 0.10f)
            p.fillPaint.color = if (i % 3 == 0) s.accentColor else Color.WHITE
            canvas.drawCircle(bx, by, br, p.fillPaint)
            // Dorsal flame mane spine ticks
            if (i % 2 == 0) {
                p.strokePaint.color = s.accentColor
                p.strokePaint.strokeWidth = (sc * 0.045f).coerceAtLeast(1.2f)
                canvas.drawLine(bx, by - br * 0.8f, bx + sc * 0.08f, by - br * 1.45f, p.strokePaint)
            }
        }

        // Fierce Eastern Dragon Head + Stag Antlers + Long Flowing Whiskers
        val hx = ax - sc * 0.82f
        val hy = ay + (sin(s.continuousSecond * 2.2 + variant) * sc * 0.25).toFloat()
        bodyPath.reset()
        bodyPath.moveTo(hx + sc * 0.28f, hy - sc * 0.18f)
        bodyPath.lineTo(hx - sc * 0.34f, hy - sc * 0.16f)
        bodyPath.lineTo(hx - sc * 0.18f, hy + sc * 0.04f)
        bodyPath.lineTo(hx - sc * 0.30f, hy + sc * 0.18f)
        bodyPath.lineTo(hx + sc * 0.22f, hy + sc * 0.16f)
        bodyPath.close()
        p.fillPaint.color = Color.WHITE
        canvas.drawPath(bodyPath, p.fillPaint)

        // Branching Stag Antlers
        p.strokePaint.color = s.accentColor
        p.strokePaint.strokeWidth = (sc * 0.06f).coerceAtLeast(1.5f)
        canvas.drawLine(hx + sc * 0.14f, hy - sc * 0.15f, hx + sc * 0.46f, hy - sc * 0.56f, p.strokePaint)
        canvas.drawLine(hx + sc * 0.32f, hy - sc * 0.36f, hx + sc * 0.26f, hy - sc * 0.54f, p.strokePaint)
        // Whiskers
        p.strokePaint.color = Color.argb(200, 255, 255, 255)
        p.strokePaint.strokeWidth = (sc * 0.035f).coerceAtLeast(1.1f)
        wingPath.reset()
        wingPath.moveTo(hx - sc * 0.26f, hy - sc * 0.08f)
        wingPath.quadTo(hx - sc * 0.55f, hy - sc * 0.32f + flap * sc * 0.12f, hx - sc * 0.72f, hy - sc * 0.15f)
        canvas.drawPath(wingPath, p.strokePaint)
    }

    /** Crystal Ice Wyrm: Jagged glacier dorsal shards + crystalline frost wings & freezing mist */
    private fun drawCrystalIceDragon(
        canvas: Canvas,
        ax: Float,
        ay: Float,
        sc: Float,
        flap: Float,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val iceCyan = Color.parseColor("#7FE5FF")
        val wingLift = flap * sc * 0.34f
        // Crystalline angular glacier wings
        wingPath.reset()
        wingPath.moveTo(ax + sc * 0.05f, ay - sc * 0.08f)
        wingPath.lineTo(ax + sc * 0.48f, ay - sc * 1.32f - wingLift)
        wingPath.lineTo(ax + sc * 1.42f, ay - sc * 0.75f - wingLift)
        wingPath.lineTo(ax + sc * 0.96f, ay - sc * 0.28f)
        wingPath.lineTo(ax + sc * 1.15f, ay + sc * 0.05f)
        wingPath.lineTo(ax + sc * 0.45f, ay + sc * 0.12f)
        wingPath.close()
        p.fillPaint.shader = LinearGradient(
            ax, ay - sc * 1.2f, ax + sc * 1.3f, ay + sc * 0.1f,
            Color.WHITE, iceCyan, Shader.TileMode.CLAMP
        )
        canvas.drawPath(wingPath, p.fillPaint)
        p.fillPaint.shader = null

        drawEuropeanFireDragon(5, canvas, ax, ay, sc * 0.92f, flap, s, p)

        // Frost crystal diamond shards ahead of jaws
        val frostPhase = (s.continuousSecond * 1.8f) % 1f
        for (i in 0..4) {
            val f = (frostPhase + i * 0.2f) % 1f
            val sx = ax - sc * 0.98f - f * sc * 1.05f
            val sy = ay - sc * 0.40f + (i - 2) * sc * 0.14f
            p.fillPaint.color = Color.argb(((1f - f) * 230).toInt(), 186, 230, 253)
            canvas.drawCircle(sx, sy, (sc * 0.06f).coerceAtLeast(1.4f), p.fillPaint)
        }
    }

    /** Two-Headed Imperial Storm Hydra: Dual fierce heads breathing forked lightning */
    private fun drawStormHydraDragon(
        canvas: Canvas,
        ax: Float,
        ay: Float,
        sc: Float,
        flap: Float,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        // Towering winged body core
        wingPath.reset()
        wingPath.moveTo(ax, ay)
        wingPath.lineTo(ax + sc * 1.25f, ay - sc * 1.05f - flap * sc * 0.25f)
        wingPath.lineTo(ax + sc * 0.92f, ay + sc * 0.15f)
        wingPath.lineTo(ax - sc * 0.92f, ay + sc * 0.15f)
        wingPath.lineTo(ax - sc * 1.25f, ay - sc * 1.05f - flap * sc * 0.25f)
        wingPath.close()
        p.fillPaint.color = Color.argb(185, 22, 26, 36)
        canvas.drawPath(wingPath, p.fillPaint)
        p.strokePaint.color = s.accentColor
        p.strokePaint.strokeWidth = (sc * 0.05f).coerceAtLeast(1.4f)
        canvas.drawPath(wingPath, p.strokePaint)

        // Twin arching serpent necks & fierce crowned heads
        for (side in listOf(-1f, 1f)) {
            p.strokePaint.color = Color.WHITE
            p.strokePaint.strokeWidth = (sc * 0.22f).coerceAtLeast(3f)
            bodyPath.reset()
            bodyPath.moveTo(ax + side * sc * 0.16f, ay + sc * 0.35f)
            bodyPath.cubicTo(
                ax + side * sc * 0.62f, ay - sc * 0.12f,
                ax + side * sc * 0.28f, ay - sc * 0.58f,
                ax + side * sc * 0.72f, ay - sc * 0.85f + side * flap * sc * 0.10f
            )
            canvas.drawPath(bodyPath, p.strokePaint)

            val hx = ax + side * sc * 0.72f
            val hy = ay - sc * 0.85f + side * flap * sc * 0.10f
            p.fillPaint.color = Color.WHITE
            canvas.drawCircle(hx, hy, sc * 0.18f, p.fillPaint)
            p.fillPaint.color = s.accentColor
            canvas.drawCircle(hx + side * sc * 0.06f, hy - sc * 0.04f, sc * 0.055f, p.fillPaint)

            // Forked Storm Lightning Beam
            p.strokePaint.color = Color.parseColor("#FFD166")
            p.strokePaint.strokeWidth = (sc * 0.055f).coerceAtLeast(1.4f)
            p.path.reset()
            p.path.moveTo(hx + side * sc * 0.18f, hy)
            p.path.lineTo(hx + side * sc * 0.55f, hy - sc * 0.24f)
            p.path.lineTo(hx + side * sc * 0.45f, hy + sc * 0.04f)
            p.path.lineTo(hx + side * sc * 0.88f, hy - sc * 0.18f)
            canvas.drawPath(p.path, p.strokePaint)
        }
        // Lower armored chest & tail
        p.fillPaint.color = Color.WHITE
        canvas.drawOval(ax - sc * 0.35f, ay + sc * 0.15f, ax + sc * 0.35f, ay + sc * 0.92f, p.fillPaint)
    }

    /** Twin Orbital Dragons chasing luminous Ying-Yang Pearl */
    private fun drawTwinOrbitalDragons(
        canvas: Canvas,
        ax: Float,
        ay: Float,
        sc: Float,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val rot = s.continuousSecond * 1.8f
        p.fillPaint.shader = RadialGradient(
            ax, ay, sc * 0.45f,
            intArrayOf(Color.WHITE, s.accentColor, Color.TRANSPARENT),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(ax, ay, sc * 0.45f, p.fillPaint)
        p.fillPaint.shader = null
        p.fillPaint.color = Color.WHITE
        canvas.drawCircle(ax, ay, sc * 0.15f, p.fillPaint)

        for (dragon in 0..1) {
            val baseA = rot + dragon * Math.PI
            val col = if (dragon == 0) Color.WHITE else s.accentColor
            for (i in 0..20) {
                val f = i / 20f
                val a = baseA - f * 2.4
                val r = sc * (0.85f + 0.22f * sin(f * Math.PI).toFloat())
                val dx = ax + (r * cos(a)).toFloat()
                val dy = ay + (r * sin(a)).toFloat()
                val dr = sc * (0.04f + (1f - f) * 0.13f)
                p.fillPaint.color = col
                canvas.drawCircle(dx, dy, dr, p.fillPaint)
            }
        }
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
