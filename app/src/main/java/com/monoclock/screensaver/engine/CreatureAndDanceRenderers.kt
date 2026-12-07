package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

internal object CreatureAndDanceRenderers {

    private val birdPath = Path()
    private val tailPath = Path()

    fun drawDotAnimal(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale
        val altFrame = s.showSeconds && (s.second % 2 == 1)

        val dotStep = u * 0.030f
        val dotR = dotStep * 0.38f
        DotMatrixAnimals.drawSprite(
            canvas = canvas,
            index = variant,
            cx = ax,
            cy = ay,
            dotStep = dotStep,
            dotRadius = dotR,
            color = Color.WHITE,
            accentColor = s.accentColor,
            altFrame = altFrame,
            p = p
        )
    }

    fun drawDragon(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        DragonAndGodzillaRenderer.drawRealisticDragon(variant, canvas, s, p)
    }

    fun drawBirds(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale
        val flapPhase = s.continuousSecond * 4.5 + variant

        canvas.save()
        if (variant % 2 == 1) canvas.scale(-1f, 1f, ax, ay)

        when (artIdx) {
            0 -> {
                // Art 0: Soaring Eagle / Hawk Silhouette with Splayed Wingtip Feathers + Sun Halo
                p.fillPaint.shader = RadialGradient(
                    ax, ay - u * 0.04f, u * 0.24f,
                    intArrayOf(Color.argb(95, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(ax, ay - u * 0.04f, u * 0.24f, p.fillPaint)
                p.fillPaint.shader = null

                // Hero Eagle
                drawRealisticSoaringBird(
                    canvas = canvas,
                    cx = ax,
                    cy = ay - u * 0.02f + (sin(s.continuousSecond * 1.4) * u * 0.015).toFloat(),
                    sc = u * 0.145f,
                    flapSin = sin(flapPhase).toFloat(),
                    bodyColor = Color.WHITE,
                    accentColor = s.accentColor,
                    p = p
                )
                // Distant smaller escort birds in V-formation
                drawRealisticSoaringBird(canvas, ax - u * 0.21f, ay - u * 0.11f, u * 0.062f, sin(flapPhase + 1.0).toFloat(), Color.argb(180, 255, 255, 255), s.accentColor, p)
                drawRealisticSoaringBird(canvas, ax + u * 0.22f, ay - u * 0.09f, u * 0.058f, sin(flapPhase + 2.0).toFloat(), Color.argb(170, 255, 255, 255), s.accentColor, p)
            }

            1 -> {
                // Art 1: Rising Phoenix with Flowing Flame Plumage Tail & Embers
                val lift = (sin(s.continuousSecond * 2.0) * u * 0.022).toFloat()
                val py = ay - u * 0.03f + lift
                val sc = u * 0.135f

                // Flowing multi-strand flame tail plumes
                for (t in -1..1) {
                    tailPath.reset()
                    tailPath.moveTo(ax, py + sc * 0.22f)
                    tailPath.cubicTo(
                        ax + t * sc * 0.45f, py + sc * 0.65f,
                        ax - t * sc * 0.25f, py + sc * 1.05f,
                        ax + t * sc * 0.35f, py + sc * 1.40f
                    )
                    p.strokePaint.color = if (t == 0) Color.parseColor("#FFF099") else s.accentColor
                    p.strokePaint.strokeWidth = (sc * (if (t == 0) 0.11f else 0.08f)).coerceAtLeast(1.6f)
                    p.strokePaint.strokeCap = Paint.Cap.ROUND
                    canvas.drawPath(tailPath, p.strokePaint)
                }

                // Rising Phoenix anatomical body & swept wings
                drawRealisticSoaringBird(canvas, ax, py, sc, sin(flapPhase * 1.1).toFloat(), s.accentColor, Color.parseColor("#FFF099"), p)

                // Rising embers
                for (e in 0..3) {
                    val ef = ((s.continuousSecond * 1.2f + e * 0.25f) % 1f)
                    p.fillPaint.color = Color.argb(((1f - ef) * 220).toInt(), 255, 220, 120)
                    canvas.drawCircle(ax + (e - 1.5f) * sc * 0.35f, py + sc * 1.1f - ef * sc * 0.9f, (sc * 0.055f).coerceAtLeast(1.3f), p.fillPaint)
                }
            }

            2 -> {
                // Art 2: Hovering Hummingbird with Long Needle Beak & Blossom Nectar
                val sc = u * 0.125f
                val hx = ax - sc * 0.35f
                val hy = ay + (sin(s.continuousSecond * 4.0) * sc * 0.12).toFloat()
                val rapidFlap = sin(s.continuousSecond * 16.0).toFloat()

                // Rapid blurred upper & back wings
                birdPath.reset()
                birdPath.moveTo(hx - sc * 0.08f, hy - sc * 0.10f)
                birdPath.quadTo(hx - sc * 0.95f, hy - sc * 1.10f + rapidFlap * sc * 0.45f, hx - sc * 1.15f, hy - sc * 0.45f + rapidFlap * sc * 0.35f)
                birdPath.quadTo(hx - sc * 0.65f, hy - sc * 0.15f, hx - sc * 0.08f, hy)
                birdPath.close()
                p.fillPaint.color = Color.argb(195, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                canvas.drawPath(birdPath, p.fillPaint)

                // Aerodynamic hummingbird torso, fanned tail, head & long needle beak
                birdPath.reset()
                birdPath.moveTo(hx - sc * 0.95f, hy + sc * 0.68f) // Tail tip
                birdPath.lineTo(hx - sc * 0.35f, hy + sc * 0.18f)
                birdPath.quadTo(hx - sc * 0.15f, hy - sc * 0.28f, hx + sc * 0.25f, hy - sc * 0.38f) // Back & head
                birdPath.lineTo(hx + sc * 0.98f, hy - sc * 0.26f) // Long slender needle beak
                birdPath.lineTo(hx + sc * 0.32f, hy - sc * 0.18f)
                birdPath.quadTo(hx + sc * 0.22f, hy + sc * 0.22f, hx - sc * 0.22f, hy + sc * 0.36f)
                birdPath.lineTo(hx - sc * 0.72f, hy + sc * 0.80f) // Tail lower feather
                birdPath.close()
                p.fillPaint.color = Color.WHITE
                canvas.drawPath(birdPath, p.fillPaint)

                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(hx + sc * 0.20f, hy - sc * 0.27f, (sc * 0.05f).coerceAtLeast(1.2f), p.fillPaint)

                // Glowing flower blossom target
                val fx = ax + sc * 1.05f
                val fy = ay - sc * 0.18f
                for (petal in 0..4) {
                    val ang = Math.toRadians(petal * 72.0)
                    p.fillPaint.color = Color.argb(175, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                    canvas.drawCircle(fx + (sc * 0.18f * cos(ang)).toFloat(), fy + (sc * 0.18f * sin(ang)).toFloat(), sc * 0.13f, p.fillPaint)
                }
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(fx, fy, sc * 0.10f, p.fillPaint)
            }

            else -> {
                // Art 3: Realistic Owl Perched on Branch Under Crescent Moon
                val sc = u * 0.135f
                // Crescent Moon
                p.fillPaint.color = Color.parseColor("#DCE7FF")
                canvas.drawCircle(ax + sc * 1.05f, ay - sc * 0.65f, sc * 0.42f, p.fillPaint)
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(ax + sc * 1.22f, ay - sc * 0.77f, sc * 0.37f, p.fillPaint)

                // Tree branch
                p.strokePaint.color = Color.argb(145, 255, 255, 255)
                p.strokePaint.strokeWidth = (sc * 0.13f).coerceAtLeast(2f)
                p.strokePaint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(ax - sc * 1.45f, ay + sc * 0.65f, ax + sc * 1.35f, ay + sc * 0.45f, p.strokePaint)

                // Owl torso & folded feathered wings
                val ox = ax - sc * 0.22f
                val oy = ay + sc * 0.05f
                p.fillPaint.color = Color.WHITE
                canvas.drawOval(ox - sc * 0.42f, oy - sc * 0.35f, ox + sc * 0.42f, oy + sc * 0.56f, p.fillPaint)
                // Tail feathers below branch
                birdPath.reset()
                birdPath.moveTo(ox - sc * 0.18f, oy + sc * 0.48f)
                birdPath.lineTo(ox - sc * 0.28f, oy + sc * 0.88f)
                birdPath.lineTo(ox + sc * 0.12f, oy + sc * 0.84f)
                birdPath.lineTo(ox + sc * 0.16f, oy + sc * 0.48f)
                birdPath.close()
                canvas.drawPath(birdPath, p.fillPaint)

                // Owl head + ear tufts
                val headY = oy - sc * 0.45f
                canvas.drawCircle(ox, headY, sc * 0.34f, p.fillPaint)
                birdPath.reset()
                birdPath.moveTo(ox - sc * 0.30f, headY - sc * 0.15f)
                birdPath.lineTo(ox - sc * 0.38f, headY - sc * 0.46f)
                birdPath.lineTo(ox - sc * 0.12f, headY - sc * 0.28f)
                birdPath.moveTo(ox + sc * 0.30f, headY - sc * 0.15f)
                birdPath.lineTo(ox + sc * 0.38f, headY - sc * 0.46f)
                birdPath.lineTo(ox + sc * 0.12f, headY - sc * 0.28f)
                canvas.drawPath(birdPath, p.fillPaint)

                // Big owl eyes & hooked beak
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(ox - sc * 0.14f, headY - sc * 0.02f, sc * 0.10f, p.fillPaint)
                canvas.drawCircle(ox + sc * 0.14f, headY - sc * 0.02f, sc * 0.10f, p.fillPaint)
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(ox - sc * 0.14f, headY - sc * 0.02f, sc * 0.05f, p.fillPaint)
                canvas.drawCircle(ox + sc * 0.14f, headY - sc * 0.02f, sc * 0.05f, p.fillPaint)
                p.fillPaint.color = Color.parseColor("#FFB347")
                canvas.drawCircle(ox, headY + sc * 0.10f, sc * 0.06f, p.fillPaint)
            }
        }
        canvas.restore()
    }

    private fun drawRealisticSoaringBird(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        sc: Float,
        flapSin: Float,
        bodyColor: Int,
        accentColor: Int,
        p: ClockCanvasPrimitives
    ) {
        val wingTipY = cy - sc * 0.62f - flapSin * sc * 0.55f
        val elbowY = cy - sc * 0.38f - flapSin * sc * 0.26f

        // Left & Right Sculpted Feathered Wings with splayed primary feathers
        birdPath.reset()
        birdPath.moveTo(cx, cy - sc * 0.10f)
        // Left wing leading edge -> wingtip
        birdPath.quadTo(cx - sc * 0.55f, elbowY, cx - sc * 1.48f, wingTipY)
        // Splayed primary feather notches
        birdPath.lineTo(cx - sc * 1.22f, wingTipY + sc * 0.18f)
        birdPath.lineTo(cx - sc * 1.38f, wingTipY + sc * 0.26f)
        birdPath.lineTo(cx - sc * 1.12f, wingTipY + sc * 0.36f)
        // Left trailing edge back to body
        birdPath.quadTo(cx - sc * 0.58f, cy + sc * 0.16f - flapSin * sc * 0.12f, cx - sc * 0.16f, cy + sc * 0.16f)
        // Fanned tail wedge
        birdPath.lineTo(cx - sc * 0.28f, cy + sc * 0.68f)
        birdPath.lineTo(cx, cy + sc * 0.58f)
        birdPath.lineTo(cx + sc * 0.28f, cy + sc * 0.68f)
        // Right trailing edge -> wingtip
        birdPath.lineTo(cx + sc * 0.16f, cy + sc * 0.16f)
        birdPath.quadTo(cx + sc * 0.58f, cy + sc * 0.16f - flapSin * sc * 0.12f, cx + sc * 1.12f, wingTipY + sc * 0.36f)
        birdPath.lineTo(cx + sc * 1.38f, wingTipY + sc * 0.26f)
        birdPath.lineTo(cx + sc * 1.22f, wingTipY + sc * 0.18f)
        birdPath.lineTo(cx + sc * 1.48f, wingTipY)
        birdPath.quadTo(cx + sc * 0.55f, elbowY, cx, cy - sc * 0.10f)
        birdPath.close()

        p.fillPaint.color = bodyColor
        canvas.drawPath(birdPath, p.fillPaint)

        // Aerodynamic head & pointed beak silhouette
        p.fillPaint.color = accentColor
        canvas.drawOval(cx - sc * 0.12f, cy - sc * 0.42f, cx + sc * 0.12f, cy + sc * 0.18f, p.fillPaint)
        birdPath.reset()
        birdPath.moveTo(cx - sc * 0.06f, cy - sc * 0.38f)
        birdPath.lineTo(cx, cy - sc * 0.62f)
        birdPath.lineTo(cx + sc * 0.08f, cy - sc * 0.38f)
        birdPath.close()
        canvas.drawPath(birdPath, p.fillPaint)
    }

    fun drawElephant(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale
        val walk = sin(s.continuousSecond * 2.3 + variant).toFloat()
        val trunkSwing = sin(s.continuousSecond * 2.6 + variant).toFloat()
        val acR = Color.red(s.accentColor)
        val acG = Color.green(s.accentColor)
        val acB = Color.blue(s.accentColor)

        canvas.save()
        if (variant % 2 == 1 && artIdx != 2) canvas.scale(-1f, 1f, ax, ay)

        when (artIdx) {
            0 -> {
                // Art 0: Savanna Sunset Horizon + Acacia Silhouette + Bull Elephant Spraying Water Mist
                p.fillPaint.shader = RadialGradient(
                    ax - u * 0.08f, ay - u * 0.06f, u * 0.24f,
                    intArrayOf(Color.argb(115, 255, 195, 110), Color.argb(55, acR, acG, acB), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(ax - u * 0.08f, ay - u * 0.06f, u * 0.24f, p.fillPaint)
                p.fillPaint.shader = null
                drawSideElephant(canvas, ax, ay + u * 0.02f, u * 0.135f, walk, trunkSwing, s.accentColor, spray = true, s.continuousSecond, p)
            }
            1 -> {
                // Art 1: Moonlit Mother & Calf Striding Together
                p.fillPaint.color = Color.argb(180, 220, 234, 255)
                canvas.drawCircle(ax + u * 0.16f, ay - u * 0.12f, u * 0.042f, p.fillPaint)
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(ax + u * 0.175f, ay - u * 0.132f, u * 0.036f, p.fillPaint)
                drawSideElephant(canvas, ax - u * 0.06f, ay + u * 0.02f, u * 0.120f, walk, trunkSwing, s.accentColor, spray = false, s.continuousSecond, p)
                drawSideElephant(canvas, ax + u * 0.15f, ay + u * 0.055f, u * 0.072f, -walk, -trunkSwing, Color.parseColor("#CBD5E1"), spray = false, s.continuousSecond, p)
            }
            2 -> {
                // Art 2: Royal Ceremonial Indian Gaja Frontal Portrait (Ornate Forehead, Twin Ivory Tusks, Veined Ears)
                val sc = u * 0.125f
                val earFlap = trunkSwing * sc * 0.09f
                val darkAcc = Color.rgb((acR * 0.48f).toInt(), (acG * 0.48f).toInt(), (acB * 0.48f).toInt())

                // Broad scalloped swaying ears with darker inner fold shading
                for (side in listOf(-1f, 1f)) {
                    p.path.reset()
                    p.path.moveTo(ax + side * sc * 0.42f, ay - sc * 0.56f)
                    p.path.cubicTo(
                        ax + side * (sc * 1.48f + earFlap), ay - sc * 0.85f,
                        ax + side * (sc * 1.56f + earFlap), ay + sc * 0.25f,
                        ax + side * (sc * 0.92f + earFlap * 0.5f), ay + sc * 0.52f
                    )
                    p.path.quadTo(ax + side * sc * 0.55f, ay + sc * 0.42f, ax + side * sc * 0.45f, ay + sc * 0.08f)
                    p.path.close()
                    p.fillPaint.shader = LinearGradient(
                        ax + side * sc * 0.42f, ay - sc * 0.3f,
                        ax + side * sc * 1.50f, ay + sc * 0.3f,
                        s.accentColor, darkAcc, Shader.TileMode.CLAMP
                    )
                    canvas.drawPath(p.path, p.fillPaint)
                    p.fillPaint.shader = null
                }

                // Sculpted domed double-lobed cranium
                p.fillPaint.shader = RadialGradient(
                    ax, ay - sc * 0.30f, sc * 0.95f,
                    s.accentColor, darkAcc, Shader.TileMode.CLAMP
                )
                p.path.reset()
                p.path.moveTo(ax - sc * 0.56f, ay + sc * 0.05f)
                p.path.cubicTo(ax - sc * 0.65f, ay - sc * 0.52f, ax - sc * 0.35f, ay - sc * 0.82f, ax, ay - sc * 0.68f)
                p.path.cubicTo(ax + sc * 0.35f, ay - sc * 0.82f, ax + sc * 0.65f, ay - sc * 0.52f, ax + sc * 0.56f, ay + sc * 0.05f)
                p.path.quadTo(ax, ay + sc * 0.32f, ax - sc * 0.56f, ay + sc * 0.05f)
                p.path.close()
                canvas.drawPath(p.path, p.fillPaint)
                p.fillPaint.shader = null

                // Ceremonial forehead pearl net / Tilak jewel
                p.strokePaint.color = Color.parseColor("#FFD166")
                p.strokePaint.strokeWidth = (sc * 0.035f).coerceAtLeast(1.2f)
                p.path.reset()
                p.path.moveTo(ax - sc * 0.38f, ay - sc * 0.42f)
                p.path.quadTo(ax, ay - sc * 0.24f, ax + sc * 0.38f, ay - sc * 0.42f)
                canvas.drawPath(p.path, p.strokePaint)
                p.fillPaint.color = Color.parseColor("#FF3B30")
                canvas.drawCircle(ax, ay - sc * 0.44f, sc * 0.085f, p.fillPaint)

                // Expressive shaded eyes
                p.fillPaint.color = Color.BLACK
                canvas.drawOval(ax - sc * 0.36f, ay - sc * 0.20f, ax - sc * 0.20f, ay - sc * 0.08f, p.fillPaint)
                canvas.drawOval(ax + sc * 0.20f, ay - sc * 0.20f, ax + sc * 0.36f, ay - sc * 0.08f, p.fillPaint)
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(ax - sc * 0.26f, ay - sc * 0.15f, sc * 0.025f, p.fillPaint)
                canvas.drawCircle(ax + sc * 0.26f, ay - sc * 0.15f, sc * 0.025f, p.fillPaint)

                // Twin curved tapered ivory tusks
                for (side in listOf(-1f, 1f)) {
                    p.path.reset()
                    p.path.moveTo(ax + side * sc * 0.24f, ay + sc * 0.08f)
                    p.path.quadTo(ax + side * sc * 0.78f, ay + sc * 0.52f, ax + side * sc * 0.42f, ay + sc * 0.78f)
                    p.path.quadTo(ax + side * sc * 0.60f, ay + sc * 0.48f, ax + side * sc * 0.34f, ay + sc * 0.14f)
                    p.path.close()
                    p.fillPaint.color = Color.parseColor("#F8F6EE")
                    canvas.drawPath(p.path, p.fillPaint)
                }

                // Tapered muscular ringed trunk curling upward at tip
                p.path.reset()
                p.path.moveTo(ax - sc * 0.20f, ay - sc * 0.04f)
                p.path.lineTo(ax + sc * 0.20f, ay - sc * 0.04f)
                p.path.quadTo(ax + sc * 0.15f + trunkSwing * sc * 0.35f, ay + sc * 0.65f, ax + trunkSwing * sc * 0.52f + sc * 0.07f, ay + sc * 0.96f)
                p.path.lineTo(ax + trunkSwing * sc * 0.52f - sc * 0.07f, ay + sc * 0.98f)
                p.path.quadTo(ax - sc * 0.15f + trunkSwing * sc * 0.32f, ay + sc * 0.65f, ax - sc * 0.20f, ay - sc * 0.04f)
                p.path.close()
                p.fillPaint.color = s.accentColor
                canvas.drawPath(p.path, p.fillPaint)
            }
            else -> {
                // Art 3: Twilight Herd Crossing Against Glowing Horizon Sun
                p.fillPaint.shader = RadialGradient(
                    ax, ay - u * 0.02f, u * 0.20f,
                    intArrayOf(Color.argb(120, acR, acG, acB), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(ax, ay - u * 0.02f, u * 0.20f, p.fillPaint)
                p.fillPaint.shader = null
                drawSideElephant(canvas, ax - u * 0.08f, ay + u * 0.03f, u * 0.095f, walk, trunkSwing, Color.parseColor("#E2E8F0"), spray = false, s.continuousSecond, p)
                drawSideElephant(canvas, ax + u * 0.11f, ay + u * 0.045f, u * 0.076f, -walk, trunkSwing, s.accentColor, spray = false, s.continuousSecond, p)
            }
        }
        canvas.restore()
    }

    fun drawGirlDancing(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale
        val sc = u * 0.135f
        val sway = sin(s.continuousSecond * 2.5 + variant).toFloat()
        val spin = cos(s.continuousSecond * 2.5 + variant).toFloat()
        val mirror = (variant % 2 == 1)

        // Stage aura halo
        p.fillPaint.shader = RadialGradient(
            ax, ay - sc * 0.05f, sc * 2.0f,
            intArrayOf(
                Color.argb(75, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                Color.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(ax, ay - sc * 0.05f, sc * 2.0f, p.fillPaint)
        p.fillPaint.shader = null

        canvas.save()
        if (mirror) canvas.scale(-1f, 1f, ax, ay)

        when (artIdx) {
            0 -> {
                // Scene 0: Ballet Arabesque with Flowing Satin Ribbon
                p.strokePaint.color = Color.argb(185, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                p.strokePaint.strokeWidth = (sc * 0.055f).coerceAtLeast(1.4f)
                p.path.reset()
                p.path.moveTo(ax - sc * 1.25f, ay - sc * 0.18f + sway * sc * 0.24f)
                p.path.cubicTo(ax - sc * 0.42f, ay - sc * 1.05f, ax + sc * 0.48f, ay + sc * 0.35f, ax + sc * 1.25f, ay - sc * 0.55f - sway * sc * 0.24f)
                canvas.drawPath(p.path, p.strokePaint)
                drawRealisticDancerPose(canvas, ax, ay, sc, sway, spin, s.accentColor, pose = 0, p)
            }
            1 -> {
                // Scene 1: Classical Twirling Skirt / Stage Floor Rings
                p.strokePaint.color = Color.argb(105, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                p.strokePaint.strokeWidth = 1.6f
                p.rectF.set(ax - sc * 1.1f, ay + sc * 0.85f, ax + sc * 1.1f, ay + sc * 1.18f)
                canvas.drawOval(p.rectF, p.strokePaint)
                p.strokePaint.color = Color.argb(50, 255, 255, 255)
                p.rectF.set(ax - sc * 0.72f, ay + sc * 0.91f, ax + sc * 0.72f, ay + sc * 1.12f)
                canvas.drawOval(p.rectF, p.strokePaint)
                drawRealisticDancerPose(canvas, ax, ay, sc, sway * 1.15f, spin * 1.25f, s.accentColor, pose = 1, p)
            }
            2 -> {
                // Scene 2: Mid-Air Contemporary Leap + Flowing Veil
                val lift = abs(sway) * sc * 0.18f
                p.strokePaint.color = Color.argb(115, 255, 255, 255)
                p.strokePaint.strokeWidth = (sc * 0.045f).coerceAtLeast(1.2f)
                p.path.reset()
                p.path.moveTo(ax - sc * 1.1f, ay + sc * 0.15f - lift)
                p.path.quadTo(ax - sc * 0.35f, ay - sc * 0.35f - lift, ax + sc * 0.32f, ay - sc * 0.18f - lift)
                canvas.drawPath(p.path, p.strokePaint)
                drawRealisticDancerPose(canvas, ax, ay - lift, sc, sway, spin, s.accentColor, pose = 2, p)
            }
            else -> {
                // Scene 3: Dramatic Stage Spotlight Cone & Dust Motes
                p.path.reset()
                p.path.moveTo(ax - sc * 0.18f, ay - sc * 1.35f)
                p.path.lineTo(ax + sc * 0.18f, ay - sc * 1.35f)
                p.path.lineTo(ax + sc * 1.05f, ay + sc * 1.12f)
                p.path.lineTo(ax - sc * 1.05f, ay + sc * 1.12f)
                p.path.close()
                p.fillPaint.color = Color.argb(26, 255, 255, 255)
                canvas.drawPath(p.path, p.fillPaint)
                for (f in 0 until 7) {
                    val ang = s.continuousSecond * 1.4 + f * 0.92
                    val fx = ax + (sc * 0.95f * cos(ang)).toFloat()
                    val fy = ay + (sc * 0.72f * sin(ang * 1.2)).toFloat()
                    p.fillPaint.color = if (f % 2 == 0) Color.argb(210, 255, 255, 255) else s.accentColor
                    canvas.drawCircle(fx, fy, (sc * 0.045f).coerceAtLeast(1.3f), p.fillPaint)
                }
                drawRealisticDancerPose(canvas, ax, ay, sc, sway, spin, s.accentColor, pose = 3, p)
            }
        }
        canvas.restore()
    }

    private fun drawSideElephant(
        canvas: Canvas,
        ax: Float,
        ay: Float,
        sc: Float,
        walk: Float,
        trunkSin: Float,
        color: Int,
        spray: Boolean,
        contSec: Float,
        p: ClockCanvasPrimitives
    ) {
        val trunkSwing = trunkSin * sc * 0.22f
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        val darkTone = Color.rgb((r * 0.50f).toInt(), (g * 0.50f).toInt(), (b * 0.50f).toInt())

        // 1. Swinging tufted tail behind hindquarters
        p.strokePaint.color = darkTone
        p.strokePaint.strokeWidth = (sc * 0.055f).coerceAtLeast(1.3f)
        p.path.reset()
        p.path.moveTo(ax - sc * 0.92f, ay - sc * 0.16f)
        p.path.quadTo(ax - sc * 1.12f, ay + sc * 0.06f, ax - sc * 1.08f - walk * sc * 0.08f, ay + sc * 0.36f)
        canvas.drawPath(p.path, p.strokePaint)

        // 2. Anatomical Elephant Back, Domed Shoulders & Sloped Cranium
        p.fillPaint.shader = LinearGradient(
            ax, ay - sc * 0.65f, ax, ay + sc * 0.45f,
            color, darkTone, Shader.TileMode.CLAMP
        )
        val headX = ax + sc * 0.46f
        val headY = ay - sc * 0.30f
        p.path.reset()
        p.path.moveTo(ax - sc * 0.92f, ay + sc * 0.08f) // Hindquarter
        p.path.cubicTo(ax - sc * 0.96f, ay - sc * 0.36f, ax - sc * 0.42f, ay - sc * 0.58f, ax + sc * 0.05f, ay - sc * 0.48f) // Back arch
        p.path.quadTo(headX - sc * 0.18f, headY - sc * 0.44f, headX + sc * 0.08f, headY - sc * 0.42f) // Cranium crown
        p.path.quadTo(headX + sc * 0.46f, headY - sc * 0.36f, headX + sc * 0.48f, headY + sc * 0.04f) // Brow
        p.path.quadTo(headX + sc * 0.18f, headY + sc * 0.38f, ax + sc * 0.25f, ay + sc * 0.34f) // Jaw & chest
        p.path.quadTo(ax - sc * 0.35f, ay + sc * 0.40f, ax - sc * 0.92f, ay + sc * 0.08f) // Belly
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)
        p.fillPaint.shader = null

        // 3. Large Scalloped Swaying Ear with Vein Highlight
        val earSway = trunkSin * sc * 0.07f
        p.fillPaint.color = darkTone
        p.path.reset()
        p.path.moveTo(headX - sc * 0.02f, headY - sc * 0.26f)
        p.path.cubicTo(headX - sc * 0.52f - earSway, headY - sc * 0.36f, headX - sc * 0.58f - earSway, headY + sc * 0.34f, headX - sc * 0.14f, headY + sc * 0.32f)
        p.path.quadTo(headX + sc * 0.06f, headY + sc * 0.06f, headX - sc * 0.02f, headY - sc * 0.26f)
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)

        // 4. Expressive Eye + Raised Brow
        p.fillPaint.color = Color.WHITE
        canvas.drawCircle(headX + sc * 0.18f, headY - sc * 0.08f, (sc * 0.055f).coerceAtLeast(1.2f), p.fillPaint)
        p.fillPaint.color = Color.BLACK
        canvas.drawCircle(headX + sc * 0.19f, headY - sc * 0.08f, (sc * 0.028f).coerceAtLeast(0.8f), p.fillPaint)

        // 5. Tapered Curved Ivory Tusk
        p.path.reset()
        p.path.moveTo(headX + sc * 0.26f, headY + sc * 0.10f)
        p.path.quadTo(headX + sc * 0.72f, headY + sc * 0.28f, headX + sc * 0.80f, headY - sc * 0.02f)
        p.path.quadTo(headX + sc * 0.62f, headY + sc * 0.16f, headX + sc * 0.28f, headY + sc * 0.18f)
        p.path.close()
        p.fillPaint.color = Color.parseColor("#FAF6EC")
        canvas.drawPath(p.path, p.fillPaint)

        // 6. Tapered Sculpted Trunk (wide bridge -> curling finger tip)
        p.path.reset()
        p.path.moveTo(headX + sc * 0.30f, headY - sc * 0.08f)
        p.path.cubicTo(headX + sc * 0.76f, headY + sc * 0.06f, headX + sc * 0.94f + trunkSwing, headY - sc * 0.10f, headX + sc * 0.76f + trunkSwing, headY - sc * 0.44f)
        p.path.lineTo(headX + sc * 0.66f + trunkSwing, headY - sc * 0.42f)
        p.path.cubicTo(headX + sc * 0.80f + trunkSwing, headY - sc * 0.14f, headX + sc * 0.62f, headY + sc * 0.02f, headX + sc * 0.26f, headY + sc * 0.12f)
        p.path.close()
        p.fillPaint.color = color
        canvas.drawPath(p.path, p.fillPaint)

        if (spray) {
            for (d in 0..3) {
                val df = ((contSec * 1.4f + d * 0.25f) % 1f)
                p.fillPaint.color = Color.argb(((1f - df) * 215).toInt(), 127, 229, 255)
                canvas.drawCircle(
                    headX + sc * 0.72f + trunkSwing + df * sc * 0.30f * (d - 1.5f),
                    headY - sc * 0.46f - df * sc * 0.42f,
                    (sc * 0.045f).coerceAtLeast(1.2f),
                    p.fillPaint
                )
            }
        }

        // 7. Contoured Heavy Column Legs (background pair shaded darker + foreground pair lit)
        val legX = floatArrayOf(ax - sc * 0.68f, ax - sc * 0.34f, ax + sc * 0.04f, ax + sc * 0.32f)
        for (i in legX.indices) {
            val isBack = (i == 1 || i == 2)
            val swing = if (i % 2 == 0) -walk else walk
            val lx = legX[i]
            val footX = lx + swing * sc * 0.16f
            p.fillPaint.color = if (isBack) darkTone else color
            p.path.reset()
            p.path.moveTo(lx - sc * 0.13f, ay + sc * 0.16f)
            p.path.lineTo(lx + sc * 0.13f, ay + sc * 0.16f)
            p.path.lineTo(footX + sc * 0.11f, ay + sc * 0.88f)
            p.path.lineTo(footX - sc * 0.11f, ay + sc * 0.88f)
            p.path.close()
            canvas.drawPath(p.path, p.fillPaint)
            // Subtle toenail highlight
            p.fillPaint.color = Color.argb(145, 240, 236, 224)
            canvas.drawCircle(footX + sc * 0.06f, ay + sc * 0.85f, sc * 0.035f, p.fillPaint)
        }
    }

    private fun drawRealisticDancerPose(
        canvas: Canvas,
        ax: Float,
        ay: Float,
        sc: Float,
        sway: Float,
        spin: Float,
        dressColor: Int,
        pose: Int,
        p: ClockCanvasPrimitives
    ) {
        val skinCol = Color.parseColor("#F5ECE6")
        val hairCol = Color.parseColor("#2A2426")
        val r = Color.red(dressColor)
        val g = Color.green(dressColor)
        val b = Color.blue(dressColor)
        val deepDress = Color.rgb((r * 0.48f).toInt(), (g * 0.48f).toInt(), (b * 0.48f).toInt())

        val leanX = when (pose) {
            0 -> sc * 0.08f
            2 -> sc * 0.16f
            else -> sway * sc * 0.06f
        }
        val headX = ax + leanX
        val headY = ay - sc * 0.78f
        val shX = ax + leanX * 0.65f
        val shY = headY + sc * 0.25f
        val waistX = ax + leanX * 0.15f
        val waistY = ay - sc * 0.10f

        // 1. Flowing hair / sculpted chignon bun + trailing loose strand
        p.fillPaint.color = hairCol
        p.path.reset()
        p.path.moveTo(headX - sc * 0.10f, headY - sc * 0.05f)
        p.path.quadTo(headX - sc * 0.34f, headY + sc * 0.06f + sway * sc * 0.12f, headX - sc * 0.42f, headY + sc * 0.24f + sway * sc * 0.15f)
        p.path.quadTo(headX - sc * 0.22f, headY + sc * 0.16f, headX - sc * 0.05f, headY + sc * 0.08f)
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)
        canvas.drawCircle(headX - sc * 0.13f, headY - sc * 0.10f, sc * 0.085f, p.fillPaint)

        // 2. Sculpted head + slender neck + collarbone
        p.fillPaint.color = skinCol
        p.rectF.set(headX - sc * 0.105f, headY - sc * 0.13f, headX + sc * 0.105f, headY + sc * 0.14f)
        canvas.drawOval(p.rectF, p.fillPaint)
        p.path.reset()
        p.path.moveTo(headX - sc * 0.042f, headY + sc * 0.10f)
        p.path.lineTo(headX + sc * 0.042f, headY + sc * 0.10f)
        p.path.lineTo(shX + sc * 0.14f, shY + sc * 0.03f)
        p.path.lineTo(shX - sc * 0.14f, shY + sc * 0.03f)
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)

        // 3. Tapered contoured legs with smooth calf taper and pointed feet
        p.fillPaint.color = skinCol
        when (pose) {
            0 -> {
                drawTaperedLimb(canvas, waistX + sc * 0.04f, waistY + sc * 0.18f, waistX + sc * 0.02f, ay + sc * 0.56f, waistX + sc * 0.03f, ay + sc * 0.98f, sc * 0.085f, sc * 0.028f, p)
                drawTaperedLimb(canvas, waistX - sc * 0.05f, waistY + sc * 0.12f, ax - sc * 0.46f, ay + sc * 0.08f, ax - sc * 0.88f, ay - sc * 0.06f + sway * sc * 0.08f, sc * 0.088f, sc * 0.026f, p)
            }
            1 -> {
                drawTaperedLimb(canvas, waistX - sc * 0.04f, waistY + sc * 0.22f, ax - sc * 0.06f, ay + sc * 0.58f, ax - sc * 0.03f, ay + sc * 0.98f, sc * 0.082f, sc * 0.028f, p)
                drawTaperedLimb(canvas, waistX + sc * 0.05f, waistY + sc * 0.22f, ax + sc * 0.18f, ay + sc * 0.52f, ax + sc * 0.06f + sway * sc * 0.10f, ay + sc * 0.90f, sc * 0.078f, sc * 0.026f, p)
            }
            2 -> {
                drawTaperedLimb(canvas, waistX - sc * 0.04f, waistY + sc * 0.14f, ax - sc * 0.44f, ay + sc * 0.34f, ax - sc * 0.86f, ay + sc * 0.50f, sc * 0.085f, sc * 0.026f, p)
                drawTaperedLimb(canvas, waistX + sc * 0.06f, waistY + sc * 0.12f, ax + sc * 0.48f, ay + sc * 0.24f, ax + sc * 0.88f, ay + sc * 0.36f, sc * 0.085f, sc * 0.026f, p)
            }
            else -> {
                drawTaperedLimb(canvas, waistX - sc * 0.03f, waistY + sc * 0.22f, ax - sc * 0.02f, ay + sc * 0.58f, ax - sc * 0.01f, ay + sc * 1.00f, sc * 0.082f, sc * 0.028f, p)
                drawTaperedLimb(canvas, waistX + sc * 0.05f, waistY + sc * 0.20f, ax + sc * 0.24f, ay + sc * 0.44f, ax + sc * 0.06f, ay + sc * 0.72f, sc * 0.078f, sc * 0.026f, p)
            }
        }

        // 4. Sculpted fitted bodice (sweetheart contour)
        p.fillPaint.shader = LinearGradient(
            shX, shY, waistX, waistY,
            dressColor, deepDress, Shader.TileMode.CLAMP
        )
        p.path.reset()
        p.path.moveTo(shX - sc * 0.135f, shY + sc * 0.02f)
        p.path.quadTo(shX, shY + sc * 0.08f, shX + sc * 0.135f, shY + sc * 0.02f)
        p.path.quadTo(shX + sc * 0.15f, shY + sc * 0.20f, waistX + sc * 0.095f, waistY)
        p.path.lineTo(waistX - sc * 0.095f, waistY)
        p.path.quadTo(shX - sc * 0.15f, shY + sc * 0.20f, shX - sc * 0.135f, shY + sc * 0.02f)
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)
        p.fillPaint.shader = null

        // 5. Flowing multi-layered billowing chiffon skirt
        val hemY = if (pose == 1 || pose == 3) ay + sc * 0.58f else ay + sc * 0.40f
        val leftFlare = if (pose == 2) -sc * 0.82f else -sc * (0.58f + 0.12f * (1f + spin))
        val rightFlare = if (pose == 2) sc * 0.44f else sc * (0.58f + 0.12f * (1f - spin))

        p.fillPaint.color = Color.argb(120, r, g, b)
        p.path.reset()
        p.path.moveTo(waistX - sc * 0.095f, waistY)
        p.path.cubicTo(
            waistX + leftFlare * 0.55f, waistY + sc * 0.18f,
            ax + leftFlare * 1.05f, hemY - sc * 0.12f,
            ax + leftFlare * 1.12f + sway * sc * 0.10f, hemY + sc * 0.06f
        )
        p.path.cubicTo(
            ax + leftFlare * 0.35f, hemY + sc * 0.18f,
            ax + rightFlare * 0.35f, hemY + sc * 0.16f,
            ax + rightFlare * 1.08f + sway * sc * 0.10f, hemY + sc * 0.04f
        )
        p.path.cubicTo(
            ax + rightFlare * 0.95f, hemY - sc * 0.14f,
            waistX + rightFlare * 0.48f, waistY + sc * 0.14f,
            waistX + sc * 0.095f, waistY
        )
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)

        p.fillPaint.shader = LinearGradient(
            waistX, waistY, ax, hemY,
            dressColor, Color.argb(225, (r * 0.72f).toInt(), (g * 0.72f).toInt(), (b * 0.72f).toInt()),
            Shader.TileMode.CLAMP
        )
        p.path.reset()
        p.path.moveTo(waistX - sc * 0.092f, waistY)
        p.path.quadTo(waistX + leftFlare * 0.62f, waistY + sc * 0.25f, ax + leftFlare * 0.95f + sway * sc * 0.08f, hemY)
        p.path.quadTo(ax + leftFlare * 0.42f, hemY + sc * 0.11f, ax, hemY + sc * 0.03f)
        p.path.quadTo(ax + rightFlare * 0.45f, hemY + sc * 0.12f, ax + rightFlare * 0.95f + sway * sc * 0.08f, hemY - sc * 0.02f)
        p.path.quadTo(waistX + rightFlare * 0.58f, waistY + sc * 0.22f, waistX + sc * 0.092f, waistY)
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)
        p.fillPaint.shader = null

        p.strokePaint.color = Color.argb(95, 255, 255, 255)
        p.strokePaint.strokeWidth = (sc * 0.022f).coerceAtLeast(1.0f)
        for (k in -2..2) {
            val f = k / 2.2f
            p.path.reset()
            p.path.moveTo(waistX + f * sc * 0.06f, waistY + sc * 0.02f)
            p.path.quadTo(ax + f * sc * 0.30f + sway * sc * 0.04f, waistY + (hemY - waistY) * 0.55f, ax + f * sc * 0.48f + sway * sc * 0.08f, hemY)
            canvas.drawPath(p.path, p.strokePaint)
        }

        // 6. Sculpted arms & expressive hands
        p.fillPaint.color = skinCol
        when (pose) {
            0 -> {
                drawTaperedLimb(canvas, shX + sc * 0.12f, shY + sc * 0.04f, shX + sc * 0.42f, shY - sc * 0.14f, shX + sc * 0.74f, shY - sc * 0.34f - sway * sc * 0.08f, sc * 0.048f, sc * 0.020f, p)
                drawTaperedLimb(canvas, shX - sc * 0.12f, shY + sc * 0.04f, shX - sc * 0.44f, shY + sc * 0.04f, shX - sc * 0.72f, shY - sc * 0.12f + sway * sc * 0.08f, sc * 0.048f, sc * 0.020f, p)
            }
            1 -> {
                drawTaperedLimb(canvas, shX - sc * 0.12f, shY + sc * 0.04f, shX - sc * 0.32f, shY - sc * 0.32f, headX + sc * 0.06f, headY - sc * 0.42f, sc * 0.046f, sc * 0.019f, p)
                drawTaperedLimb(canvas, shX + sc * 0.12f, shY + sc * 0.04f, shX + sc * 0.42f, shY + sc * 0.08f, shX + sc * 0.68f, shY - sc * 0.08f - sway * sc * 0.08f, sc * 0.046f, sc * 0.019f, p)
            }
            2 -> {
                drawTaperedLimb(canvas, shX + sc * 0.12f, shY + sc * 0.04f, shX + sc * 0.44f, shY - sc * 0.22f, shX + sc * 0.76f, shY - sc * 0.44f, sc * 0.046f, sc * 0.020f, p)
                drawTaperedLimb(canvas, shX - sc * 0.12f, shY + sc * 0.04f, shX - sc * 0.45f, shY - sc * 0.12f, shX - sc * 0.78f, shY - sc * 0.26f, sc * 0.046f, sc * 0.020f, p)
            }
            else -> {
                drawTaperedLimb(canvas, shX - sc * 0.12f, shY + sc * 0.04f, shX - sc * 0.36f, shY - sc * 0.30f, headX - sc * 0.05f, headY - sc * 0.44f, sc * 0.046f, sc * 0.019f, p)
                drawTaperedLimb(canvas, shX + sc * 0.12f, shY + sc * 0.04f, shX + sc * 0.36f, shY - sc * 0.30f, headX + sc * 0.05f, headY - sc * 0.44f, sc * 0.046f, sc * 0.019f, p)
            }
        }
    }

    private fun drawTaperedLimb(
        canvas: Canvas,
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        rStart: Float,
        rEnd: Float,
        p: ClockCanvasPrimitives
    ) {
        val rMid = (rStart + rEnd) * 0.56f
        val dx1 = x1 - x0
        val dy1 = y1 - y0
        val len1 = hypot(dx1.toDouble(), dy1.toDouble()).toFloat().coerceAtLeast(1f)
        val nx1 = -dy1 / len1
        val ny1 = dx1 / len1

        val dx2 = x2 - x1
        val dy2 = y2 - y1
        val len2 = hypot(dx2.toDouble(), dy2.toDouble()).toFloat().coerceAtLeast(1f)
        val nx2 = -dy2 / len2
        val ny2 = dx2 / len2

        p.path.reset()
        p.path.moveTo(x0 + nx1 * rStart, y0 + ny1 * rStart)
        p.path.lineTo(x1 + nx1 * rMid, y1 + ny1 * rMid)
        p.path.lineTo(x2 + nx2 * rEnd, y2 + ny2 * rEnd)
        p.path.lineTo(x2 - nx2 * rEnd, y2 - ny2 * rEnd)
        p.path.lineTo(x1 - nx1 * rMid, y1 - ny1 * rMid)
        p.path.lineTo(x0 - nx1 * rStart, y0 - ny1 * rStart)
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)
        canvas.drawCircle(x1, y1, rMid * 0.92f, p.fillPaint)
        canvas.drawCircle(x2, y2, rEnd, p.fillPaint)
    }

    private fun abs(v: Float): Float = if (v < 0f) -v else v
}
