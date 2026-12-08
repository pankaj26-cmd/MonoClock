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

/**
 * 20 realistic sculpted wildlife clock faces spanning 10 distinct animal species
 * (Wolf, Lion, Tiger, Stag, Cheetah, Shark, Orca Whale, King Cobra, Mustang Horse, Peacock),
 * each paired with unique ClockFrameComposer layouts, atmospheric backdrops & motion.
 */
internal object WildAnimalsRenderer {

    private val animalPath = Path()
    private val detailPath = Path()

    fun drawWildAnimal(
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
        val sc = u * 0.14f
        val species = variant % 10
        val secondScene = (variant / 10) % 2 == 1
        val breathe = sin(s.continuousSecond * 2.4 + variant).toFloat()

        // Atmospheric horizon aura
        p.fillPaint.shader = RadialGradient(
            ax, ay - sc * 0.08f, sc * 2.0f,
            intArrayOf(
                Color.argb(65, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                Color.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(ax, ay - sc * 0.08f, sc * 2.0f, p.fillPaint)
        p.fillPaint.shader = null

        canvas.save()
        if (secondScene && species != 3 && species != 9) {
            canvas.scale(-1f, 1f, ax, ay)
        }

        when (species) {
            0 -> drawHowlingWolf(canvas, ax, ay, sc, breathe, s.accentColor, secondScene, p)
            1 -> drawAfricanLion(canvas, ax, ay, sc, breathe, s.accentColor, p)
            2 -> drawBengalTiger(canvas, ax, ay, sc, breathe, s.accentColor, p)
            3 -> drawRoyalStag(canvas, ax, ay, sc, breathe, s.accentColor, p)
            4 -> drawSprintingCheetah(canvas, ax, ay, sc, breathe, s.accentColor, p)
            5 -> drawGreatWhiteShark(canvas, ax, ay, sc, breathe, s.accentColor, p)
            6 -> drawBreachingOrca(canvas, ax, ay, sc, breathe, s.accentColor, p)
            7 -> drawKingCobra(canvas, ax, ay, sc, breathe, s.accentColor, p)
            8 -> drawGallopingMustang(canvas, ax, ay, sc, breathe, s.accentColor, p)
            else -> drawRoyalPeacock(canvas, ax, ay, sc, breathe, s.accentColor, p)
        }

        canvas.restore()
    }

    private fun drawHowlingWolf(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, secondScene: Boolean, p: ClockCanvasPrimitives
    ) {
        // Moon behind howling wolf
        p.fillPaint.color = if (secondScene) Color.argb(165, Color.red(accent), Color.green(accent), Color.blue(accent)) else Color.parseColor("#DCE7FF")
        canvas.drawCircle(ax + sc * 0.45f, ay - sc * 0.52f, sc * 0.65f, p.fillPaint)

        // Pine trees & cliff ledge
        p.fillPaint.color = Color.parseColor("#181E2B")
        animalPath.reset()
        animalPath.moveTo(ax - sc * 1.55f, ay + sc * 1.02f)
        animalPath.lineTo(ax - sc * 0.85f, ay + sc * 0.46f)
        animalPath.lineTo(ax + sc * 0.55f, ay + sc * 0.50f)
        animalPath.lineTo(ax + sc * 1.45f, ay + sc * 1.02f)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)

        // Wolf silhouette howling skyward
        p.fillPaint.color = Color.WHITE
        animalPath.reset()
        animalPath.moveTo(ax - sc * 0.55f, ay + sc * 0.50f) // hind leg base
        animalPath.quadTo(ax - sc * 0.62f, ay + sc * 0.12f, ax - sc * 0.35f, ay - sc * 0.05f) // back
        animalPath.quadTo(ax - sc * 0.05f, ay - sc * 0.35f, ax + sc * 0.08f, ay - sc * 0.66f) // neck
        animalPath.lineTo(ax + sc * 0.36f, ay - sc * 0.92f + breathe * sc * 0.04f) // upturned howling snout
        animalPath.lineTo(ax + sc * 0.25f, ay - sc * 0.62f) // open lower jaw
        animalPath.lineTo(ax + sc * 0.08f, ay - sc * 0.72f)
        animalPath.lineTo(ax - sc * 0.02f, ay - sc * 0.78f) // pointed ears
        animalPath.lineTo(ax - sc * 0.06f, ay - sc * 0.52f)
        animalPath.lineTo(ax + sc * 0.18f, ay - sc * 0.12f) // chest fluff
        animalPath.lineTo(ax + sc * 0.16f, ay + sc * 0.50f) // front leg
        animalPath.lineTo(ax + sc * 0.02f, ay + sc * 0.50f)
        animalPath.lineTo(ax - sc * 0.02f, ay + sc * 0.15f)
        animalPath.lineTo(ax - sc * 0.38f, ay + sc * 0.50f)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)
    }

    private fun drawAfricanLion(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, p: ClockCanvasPrimitives
    ) {
        // Fluffy sculpted royal mane
        val r = sc * 0.68f
        val mx = ax + sc * 0.35f
        val my = ay - sc * 0.22f
        p.fillPaint.color = accent
        p.drawScallopedCircle(canvas, mx, my, r * 0.85f, 14, r * 0.14f, p.fillPaint)

        // Muscular body + striding paws + tufted tail
        p.fillPaint.color = Color.parseColor("#F5ECE6")
        animalPath.reset()
        animalPath.moveTo(ax - sc * 1.15f, ay + sc * 0.22f + breathe * sc * 0.10f) // tail
        animalPath.quadTo(ax - sc * 1.02f, ay - sc * 0.22f, ax - sc * 0.75f, ay - sc * 0.18f)
        animalPath.lineTo(ax + sc * 0.22f, ay - sc * 0.28f)
        animalPath.lineTo(ax + sc * 0.55f, ay + sc * 0.20f)
        animalPath.lineTo(ax + sc * 0.45f, ay + sc * 0.88f)
        animalPath.lineTo(ax + sc * 0.24f, ay + sc * 0.88f)
        animalPath.lineTo(ax + sc * 0.22f, ay + sc * 0.32f)
        animalPath.lineTo(ax - sc * 0.45f, ay + sc * 0.32f)
        animalPath.lineTo(ax - sc * 0.58f, ay + sc * 0.88f)
        animalPath.lineTo(ax - sc * 0.78f, ay + sc * 0.88f)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)

        // Sculpted lion face & glowing eyes
        canvas.drawCircle(mx + sc * 0.14f, my, sc * 0.34f, p.fillPaint)
        p.fillPaint.color = Color.BLACK
        canvas.drawCircle(mx + sc * 0.28f, my - sc * 0.06f, sc * 0.06f, p.fillPaint)
    }

    private fun drawBengalTiger(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, p: ClockCanvasPrimitives
    ) {
        // Low stalking muscular predator silhouette
        p.fillPaint.color = accent
        animalPath.reset()
        animalPath.moveTo(ax - sc * 1.35f, ay + sc * 0.25f + breathe * sc * 0.12f) // tail
        animalPath.quadTo(ax - sc * 1.05f, ay - sc * 0.15f, ax - sc * 0.78f, ay - sc * 0.14f)
        animalPath.cubicTo(ax - sc * 0.25f, ay - sc * 0.35f, ax + sc * 0.35f, ay - sc * 0.18f, ax + sc * 0.72f, ay - sc * 0.34f)
        animalPath.lineTo(ax + sc * 1.04f, ay - sc * 0.18f) // snout
        animalPath.lineTo(ax + sc * 0.82f, ay + sc * 0.08f) // jaw
        animalPath.lineTo(ax + sc * 0.52f, ay + sc * 0.82f)
        animalPath.lineTo(ax + sc * 0.30f, ay + sc * 0.82f)
        animalPath.lineTo(ax + sc * 0.32f, ay + sc * 0.28f)
        animalPath.lineTo(ax - sc * 0.48f, ay + sc * 0.28f)
        animalPath.lineTo(ax - sc * 0.62f, ay + sc * 0.82f)
        animalPath.lineTo(ax - sc * 0.84f, ay + sc * 0.82f)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)

        // Crisp black tiger stripes
        p.strokePaint.color = Color.BLACK
        p.strokePaint.strokeWidth = (sc * 0.07f).coerceAtLeast(1.6f)
        for (i in -2..2) {
            val sx = ax + i * sc * 0.22f
            canvas.drawLine(sx, ay - sc * 0.22f, sx - sc * 0.08f, ay + sc * 0.22f, p.strokePaint)
        }
        p.fillPaint.color = Color.WHITE
        canvas.drawCircle(ax + sc * 0.82f, ay - sc * 0.20f, (sc * 0.055f).coerceAtLeast(1.3f), p.fillPaint)
    }

    private fun drawRoyalStag(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, p: ClockCanvasPrimitives
    ) {
        // Proud cranium + symmetrical multi-tine branching antlers
        p.fillPaint.color = Color.WHITE
        animalPath.reset()
        animalPath.moveTo(ax - sc * 0.35f, ay + sc * 0.92f)
        animalPath.lineTo(ax - sc * 0.24f, ay + sc * 0.12f)
        animalPath.quadTo(ax - sc * 0.18f, ay - sc * 0.32f, ax, ay - sc * 0.45f)
        animalPath.lineTo(ax + sc * 0.16f, ay - sc * 0.36f)
        animalPath.lineTo(ax + sc * 0.32f, ay - sc * 0.40f)
        animalPath.lineTo(ax + sc * 0.20f, ay - sc * 0.25f)
        animalPath.quadTo(ax + sc * 0.25f, ay + sc * 0.25f, ax + sc * 0.35f, ay + sc * 0.92f)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)

        p.strokePaint.color = accent
        p.strokePaint.strokeWidth = (sc * 0.065f).coerceAtLeast(1.6f)
        for (side in listOf(-1f, 1f)) {
            detailPath.reset()
            detailPath.moveTo(ax + side * sc * 0.06f, ay - sc * 0.42f)
            detailPath.quadTo(ax + side * sc * 0.58f, ay - sc * 0.72f, ax + side * sc * 0.65f, ay - sc * 1.15f + breathe * sc * 0.03f)
            detailPath.moveTo(ax + side * sc * 0.32f, ay - sc * 0.66f)
            detailPath.lineTo(ax + side * sc * 0.22f, ay - sc * 1.02f)
            detailPath.moveTo(ax + side * sc * 0.50f, ay - sc * 0.88f)
            detailPath.lineTo(ax + side * sc * 0.82f, ay - sc * 0.96f)
            canvas.drawPath(detailPath, p.strokePaint)
        }
    }

    private fun drawSprintingCheetah(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, p: ClockCanvasPrimitives
    ) {
        val stretch = abs(breathe)
        val ayLift = ay - stretch * sc * 0.14f
        p.fillPaint.color = accent
        animalPath.reset()
        // Whip tail outstretched behind + full-stretch leaping torso & extended limbs
        animalPath.moveTo(ax - sc * 1.48f, ayLift - sc * 0.05f + breathe * sc * 0.16f)
        animalPath.quadTo(ax - sc * 0.85f, ayLift - sc * 0.18f, ax - sc * 0.32f, ayLift - sc * 0.22f)
        animalPath.quadTo(ax + sc * 0.25f, ayLift - sc * 0.38f, ax + sc * 0.76f, ayLift - sc * 0.34f)
        animalPath.lineTo(ax + sc * 1.06f, ayLift - sc * 0.26f) // streamlined snout
        animalPath.lineTo(ax + sc * 0.84f, ayLift - sc * 0.10f)
        // Extended front foreleg
        animalPath.lineTo(ax + sc * 1.38f, ayLift + sc * 0.25f)
        animalPath.lineTo(ax + sc * 1.24f, ayLift + sc * 0.34f)
        animalPath.lineTo(ax + sc * 0.58f, ayLift + sc * 0.05f)
        // Arched chest -> slim waist -> kicking rear hind leg
        animalPath.quadTo(ax + sc * 0.05f, ayLift + sc * 0.04f, ax - sc * 0.42f, ayLift + sc * 0.14f)
        animalPath.lineTo(ax - sc * 1.22f, ayLift + sc * 0.52f)
        animalPath.lineTo(ax - sc * 1.32f, ayLift + sc * 0.40f)
        animalPath.lineTo(ax - sc * 0.72f, ayLift)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)
    }

    private fun drawGreatWhiteShark(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, p: ClockCanvasPrimitives
    ) {
        val swim = breathe * sc * 0.08f
        p.fillPaint.shader = LinearGradient(
            ax, ay - sc * 0.7f, ax, ay + sc * 0.5f,
            Color.parseColor("#94A3B8"), Color.parseColor("#0F172A"), Shader.TileMode.CLAMP
        )
        animalPath.reset()
        animalPath.moveTo(ax + sc * 1.32f, ay + sc * 0.02f) // pointed snout
        animalPath.quadTo(ax + sc * 0.65f, ay - sc * 0.34f, ax + sc * 0.12f, ay - sc * 0.32f)
        animalPath.lineTo(ax - sc * 0.12f, ay - sc * 0.92f) // iconic tall dorsal fin!
        animalPath.lineTo(ax - sc * 0.35f, ay - sc * 0.32f)
        animalPath.lineTo(ax - sc * 1.05f, ay - sc * 0.08f + swim)
        animalPath.lineTo(ax - sc * 1.45f, ay - sc * 0.62f + swim) // crescent tail upper
        animalPath.lineTo(ax - sc * 1.24f, ay + sc * 0.04f + swim)
        animalPath.lineTo(ax - sc * 1.42f, ay + sc * 0.54f + swim) // crescent tail lower
        animalPath.lineTo(ax - sc * 0.98f, ay + sc * 0.14f + swim)
        animalPath.quadTo(ax - sc * 0.12f, ay + sc * 0.36f, ax + sc * 0.42f, ay + sc * 0.32f)
        animalPath.lineTo(ax + sc * 0.25f, ay + sc * 0.78f) // sweeping pectoral fin
        animalPath.lineTo(ax + sc * 0.58f, ay + sc * 0.28f)
        animalPath.quadTo(ax + sc * 1.05f, ay + sc * 0.24f, ax + sc * 1.32f, ay + sc * 0.02f)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)
        p.fillPaint.shader = null
        // Gill slits + glowing eye
        p.strokePaint.color = accent
        p.strokePaint.strokeWidth = 1.5f
        for (g in 0..2) {
            canvas.drawLine(ax + sc * (0.45f + g * 0.08f), ay - sc * 0.08f, ax + sc * (0.42f + g * 0.08f), ay + sc * 0.14f, p.strokePaint)
        }
    }

    private fun drawBreachingOrca(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, p: ClockCanvasPrimitives
    ) {
        val leapY = ay - sc * 0.10f + breathe * sc * 0.08f
        // Arching black Orca leaping from foamy ocean swell
        p.fillPaint.color = Color.parseColor("#181E2B")
        animalPath.reset()
        animalPath.moveTo(ax - sc * 1.05f, ay + sc * 0.65f)
        animalPath.cubicTo(ax - sc * 0.65f, leapY - sc * 0.85f, ax + sc * 0.45f, leapY - sc * 0.92f, ax + sc * 1.02f, leapY + sc * 0.15f)
        animalPath.quadTo(ax + sc * 0.48f, leapY + sc * 0.36f, ax + sc * 0.08f, leapY + sc * 0.10f)
        animalPath.quadTo(ax - sc * 0.52f, leapY - sc * 0.08f, ax - sc * 0.82f, ay + sc * 0.65f)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)
        p.strokePaint.color = accent
        p.strokePaint.strokeWidth = 1.6f
        canvas.drawPath(animalPath, p.strokePaint)

        // Iconic white Orca eye patch & underbelly splash
        p.fillPaint.color = Color.WHITE
        canvas.drawOval(ax + sc * 0.42f, leapY - sc * 0.34f, ax + sc * 0.72f, leapY - sc * 0.16f, p.fillPaint)
        p.strokePaint.color = Color.WHITE
        canvas.drawLine(ax - sc * 1.45f, ay + sc * 0.68f, ax + sc * 1.45f, ay + sc * 0.68f, p.strokePaint)
    }

    private fun drawKingCobra(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, p: ClockCanvasPrimitives
    ) {
        val sway = breathe * sc * 0.08f
        // Coiled base spirals
        p.strokePaint.color = Color.parseColor("#CBD5E1")
        p.strokePaint.strokeWidth = (sc * 0.16f).coerceAtLeast(2.6f)
        p.rectF.set(ax - sc * 0.82f, ay + sc * 0.42f, ax + sc * 0.82f, ay + sc * 0.85f)
        canvas.drawOval(p.rectF, p.strokePaint)
        p.rectF2.set(ax - sc * 0.56f, ay + sc * 0.25f, ax + sc * 0.56f, ay + sc * 0.60f)
        canvas.drawOval(p.rectF2, p.strokePaint)

        // Flared Cobra Spectacle Hood & Crowned Head
        p.fillPaint.color = accent
        animalPath.reset()
        animalPath.moveTo(ax, ay + sc * 0.35f)
        animalPath.cubicTo(ax - sc * 0.55f + sway, ay - sc * 0.05f, ax - sc * 0.48f + sway, ay - sc * 0.65f, ax + sway, ay - sc * 0.82f)
        animalPath.cubicTo(ax + sc * 0.48f + sway, ay - sc * 0.65f, ax + sc * 0.55f + sway, ay - sc * 0.05f, ax, ay + sc * 0.35f)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)

        // Fierce eyes & flickering forked tongue
        p.fillPaint.color = Color.WHITE
        canvas.drawCircle(ax - sc * 0.14f + sway, ay - sc * 0.55f, sc * 0.05f, p.fillPaint)
        canvas.drawCircle(ax + sc * 0.14f + sway, ay - sc * 0.55f, sc * 0.05f, p.fillPaint)
        p.strokePaint.color = Color.parseColor("#FF3B30")
        p.strokePaint.strokeWidth = 1.6f
        canvas.drawLine(ax + sway, ay - sc * 0.42f, ax + sway, ay - sc * 0.20f, p.strokePaint)
        canvas.drawLine(ax + sway, ay - sc * 0.20f, ax - sc * 0.08f + sway, ay - sc * 0.12f, p.strokePaint)
        canvas.drawLine(ax + sway, ay - sc * 0.20f, ax + sc * 0.08f + sway, ay - sc * 0.12f, p.strokePaint)
    }

    private fun drawGallopingMustang(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, p: ClockCanvasPrimitives
    ) {
        val stride = breathe * sc * 0.18f
        p.fillPaint.color = Color.WHITE
        animalPath.reset()
        // Sculpted rearing/galloping horse body & curved arched neck
        animalPath.moveTo(ax - sc * 0.72f, ay + sc * 0.12f)
        animalPath.quadTo(ax - sc * 0.20f, ay - sc * 0.20f, ax + sc * 0.25f, ay - sc * 0.16f)
        animalPath.quadTo(ax + sc * 0.45f, ay - sc * 0.62f, ax + sc * 0.68f, ay - sc * 0.78f) // crest
        animalPath.lineTo(ax + sc * 1.05f, ay - sc * 0.48f) // tapered muzzle
        animalPath.lineTo(ax + sc * 0.88f, ay - sc * 0.36f)
        animalPath.lineTo(ax + sc * 0.58f, ay - sc * 0.48f)
        animalPath.quadTo(ax + sc * 0.52f, ay + sc * 0.05f, ax + sc * 0.35f, ay + sc * 0.24f)
        animalPath.lineTo(ax + sc * 0.78f + stride, ay + sc * 0.68f) // lifted front hoof
        animalPath.lineTo(ax + sc * 0.64f + stride, ay + sc * 0.74f)
        animalPath.lineTo(ax + sc * 0.18f, ay + sc * 0.24f)
        animalPath.lineTo(ax - sc * 0.48f, ay + sc * 0.26f)
        animalPath.lineTo(ax - sc * 0.92f - stride, ay + sc * 0.84f) // kicking rear leg
        animalPath.lineTo(ax - sc * 1.04f - stride, ay + sc * 0.78f)
        animalPath.close()
        canvas.drawPath(animalPath, p.fillPaint)

        // Flowing wind-blown mane & tail in accent color
        p.strokePaint.color = accent
        p.strokePaint.strokeWidth = (sc * 0.11f).coerceAtLeast(2f)
        detailPath.reset()
        detailPath.moveTo(ax - sc * 0.72f, ay + sc * 0.08f)
        detailPath.quadTo(ax - sc * 1.25f, ay + sc * 0.02f - stride * 0.5f, ax - sc * 1.48f, ay + sc * 0.32f)
        detailPath.moveTo(ax + sc * 0.64f, ay - sc * 0.76f)
        detailPath.quadTo(ax + sc * 0.32f, ay - sc * 0.68f, ax + sc * 0.22f, ay - sc * 0.38f)
        canvas.drawPath(detailPath, p.strokePaint)
    }

    private fun drawRoyalPeacock(
        canvas: Canvas, ax: Float, ay: Float, sc: Float, breathe: Float, accent: Int, p: ClockCanvasPrimitives
    ) {
        // Fanning spotted tail feathers
        val feathers = 11
        val fanR = sc * 1.38f
        for (i in 0 until feathers) {
            val frac = i / (feathers - 1).toFloat()
            val ang = Math.toRadians(-165.0 + frac * 150.0 + breathe * 4.0)
            val ex = ax + (fanR * cos(ang)).toFloat()
            val ey = ay + sc * 0.15f + (fanR * sin(ang)).toFloat()
            p.strokePaint.color = Color.argb(175, Color.red(accent), Color.green(accent), Color.blue(accent))
            p.strokePaint.strokeWidth = (sc * 0.038f).coerceAtLeast(1.2f)
            canvas.drawLine(ax, ay + sc * 0.25f, ex, ey, p.strokePaint)
            // Eye spot jewel
            p.fillPaint.color = Color.parseColor("#6EE7B7")
            canvas.drawCircle(ex, ey, sc * 0.095f, p.fillPaint)
            p.fillPaint.color = accent
            canvas.drawCircle(ex, ey, sc * 0.055f, p.fillPaint)
        }
        // Crested Peacock neck & body
        p.fillPaint.color = Color.WHITE
        canvas.drawOval(ax - sc * 0.18f, ay + sc * 0.02f, ax + sc * 0.18f, ay + sc * 0.68f, p.fillPaint)
        p.strokePaint.color = Color.WHITE
        p.strokePaint.strokeWidth = (sc * 0.11f).coerceAtLeast(2f)
        canvas.drawLine(ax, ay + sc * 0.12f, ax + sc * 0.06f, ay - sc * 0.42f, p.strokePaint)
        canvas.drawCircle(ax + sc * 0.08f, ay - sc * 0.45f, sc * 0.11f, p.fillPaint)
    }

    private fun abs(v: Float): Float = if (v < 0f) -v else v
}
