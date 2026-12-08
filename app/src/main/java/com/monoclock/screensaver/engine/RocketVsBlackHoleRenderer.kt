package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * 20 cinematic, aerospace-realistic Rocket Launch vs Relativistic Black Hole Escape clock faces:
 * - Interstellar Gargantua black hole with Einstein upper/lower lensing arches, Doppler beaming,
 *   photon ring, and curved logarithmic tidal plasma streams pulling at the spacecraft.
 * - Multi-stage titanium & carbon-fiber spacecraft (fairing, grid fins, interstage, 3 Raptor nozzles,
 *   RCS nose verniers stabilizing attitude, Prandtl-Glauert bow shockwave & Mach shock diamonds).
 */
internal object RocketVsBlackHoleRenderer {

    private val craftPath = Path()
    private val flamePath = Path()
    private val streamPath = Path()

    fun drawRocketVsBlackHole(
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
        val mirror = (variant % 2 == 1)

        val t = s.continuousSecond
        val acR = Color.red(s.accentColor)
        val acG = Color.green(s.accentColor)
        val acB = Color.blue(s.accentColor)
        // Intense G-force engine shudder
        val vibX = (sin(t * 31.0 + variant) * sc * 0.024).toFloat()
        val vibY = (cos(t * 37.0 + variant) * sc * 0.024).toFloat()

        // Deep cosmos subtle dust starfield
        for (st in 0..10) {
            val sx = ax + (sin(st * 2.1 + variant) * sc * 1.9).toFloat()
            val sy = ay + (cos(st * 1.7 + variant * 0.6) * sc * 1.35).toFloat()
            p.fillPaint.color = Color.argb(65 + (st % 4) * 35, 255, 255, 255)
            canvas.drawCircle(sx, sy, (sc * 0.018f).coerceAtLeast(0.9f), p.fillPaint)
        }

        canvas.save()
        if (mirror) canvas.scale(-1f, 1f, ax, ay)

        when (artIdx) {
            0 -> {
                // Scene 0: Deep-Space Gravity Struggle — Gargantua Maw Pulling Left, Aerospace Craft Blasting Right-Up
                val bhX = ax - sc * 0.88f
                val bhY = ay - sc * 0.36f
                drawRealisticBlackHole(canvas, bhX, bhY, sc * 0.56f, t, s.accentColor, p)

                // Curved logarithmic tidal plasma streams being torn toward the Event Horizon
                drawTidalGravityStreams(canvas, ax + sc * 0.52f, ay + sc * 0.25f, bhX, bhY, sc, t, s.accentColor, p)

                val rx = ax + sc * 0.54f + vibX
                val ry = ay + sc * 0.25f + vibY
                drawRealisticSpacecraft(
                    canvas = canvas, rx = rx, ry = ry, sc = sc * 0.90f,
                    angleDeg = 48f, t = t, accent = s.accentColor, heavyBoosters = true,
                    showShockCone = true, rcsFiring = true, p = p
                )
            }

            1 -> {
                // Scene 1: Launchpad Steel Gantry Liftoff Under Overhead Black Hole Anomaly
                val bhX = ax - sc * 0.15f
                val bhY = ay - sc * 0.88f
                drawRealisticBlackHole(canvas, bhX, bhY, sc * 0.46f, t, s.accentColor, p)
                drawTidalGravityStreams(canvas, ax + sc * 0.12f, ay + sc * 0.35f, bhX, bhY, sc, t, s.accentColor, p)

                // Detailed Steel Pad Deck + Service Tower Truss + Umbilical Arm
                val padY = ay + sc * 0.98f
                p.fillPaint.color = Color.parseColor("#1E293B")
                canvas.drawRect(ax - sc * 1.45f, padY, ax + sc * 1.45f, padY + sc * 0.14f, p.fillPaint)
                p.strokePaint.color = Color.parseColor("#64748B")
                p.strokePaint.strokeWidth = (sc * 0.032f).coerceAtLeast(1.3f)
                // Gantry Lattice Tower
                val tx = ax - sc * 0.68f
                canvas.drawLine(tx - sc * 0.12f, padY, tx - sc * 0.08f, ay - sc * 0.12f, p.strokePaint)
                canvas.drawLine(tx + sc * 0.12f, padY, tx + sc * 0.08f, ay - sc * 0.12f, p.strokePaint)
                for (rung in 0..4) {
                    val ry = padY - rung * sc * 0.24f
                    canvas.drawLine(tx - sc * 0.10f, ry, tx + sc * 0.10f, ry - sc * 0.18f, p.strokePaint)
                }

                // Volumetric Illuminated Exhaust Smoke Plumes Rolling Along Pad
                val smokePulse = 0.88f + 0.14f * sin(t * 10.0).toFloat()
                for (c in -3..3) {
                    val sx = ax + c * sc * 0.22f * smokePulse
                    val sy = padY - sc * 0.08f
                    val sr = sc * (0.20f - abs(c) * 0.025f)
                    p.fillPaint.shader = RadialGradient(
                        sx, sy, sr,
                        intArrayOf(Color.argb(180, 255, 224, 175), Color.argb(110, 148, 163, 184), Color.TRANSPARENT),
                        null, Shader.TileMode.CLAMP
                    )
                    canvas.drawCircle(sx, sy, sr, p.fillPaint)
                }
                p.fillPaint.shader = null

                val climb = (sin(t * 2.2).toFloat() * 0.5f + 0.5f) * sc * 0.10f
                drawRealisticSpacecraft(
                    canvas = canvas, rx = ax + sc * 0.12f + vibX * 0.8f, ry = ay + sc * 0.28f - climb + vibY,
                    sc = sc * 0.86f, angleDeg = 6f, t = t, accent = s.accentColor,
                    heavyBoosters = true, showShockCone = false, rcsFiring = true, p = p
                )
            }

            2 -> {
                // Scene 2: Gravitational Slingshot Orbit Grazing Photon Ring
                drawRealisticBlackHole(canvas, ax, ay, sc * 0.52f, t, s.accentColor, p)

                val orbitRx = sc * 1.42f
                val orbitRy = sc * 0.82f
                p.strokePaint.color = Color.argb(65, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.2f
                p.rectF.set(ax - orbitRx, ay - orbitRy, ax + orbitRx, ay + orbitRy)
                canvas.drawArc(p.rectF, -35f, 240f, false, p.strokePaint)

                val orbRad = Math.toRadians((t * 34.0 + variant * 28.0) % 360.0)
                val rx = ax + (orbitRx * cos(orbRad)).toFloat() + vibX * 0.5f
                val ry = ay + (orbitRy * sin(orbRad)).toFloat() + vibY * 0.5f
                drawTidalGravityStreams(canvas, rx, ry, ax, ay, sc * 0.85f, t, s.accentColor, p)

                val tangentDeg = (Math.toDegrees(orbRad) + 90.0).toFloat() + 90f
                drawRealisticSpacecraft(
                    canvas = canvas, rx = rx, ry = ry, sc = sc * 0.64f,
                    angleDeg = tangentDeg, t = t, accent = s.accentColor,
                    heavyBoosters = false, showShockCone = true, rcsFiring = true, p = p
                )
            }

            else -> {
                // Scene 3: Hypersonic Escape Burn — Massive Crimson Event Horizon & Dual-Booster Breakaway
                val bhX = ax - sc * 0.98f
                val bhY = ay + sc * 0.45f
                drawRealisticBlackHole(canvas, bhX, bhY, sc * 0.62f, t, s.accentColor, p)
                drawTidalGravityStreams(canvas, ax + sc * 0.38f, ay - sc * 0.22f, bhX, bhY, sc, t, s.accentColor, p)

                // Speed-blurred star streaks along escape trajectory
                p.strokePaint.color = Color.argb(135, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.4f
                for (i in 0..5) {
                    val len = ((t * 1.4f + i * 0.18f) % 1f)
                    val sx = ax - sc * 0.4f + i * sc * 0.34f - len * sc * 0.35f
                    val sy = ay - sc * 0.95f + i * sc * 0.22f + len * sc * 0.32f
                    canvas.drawLine(sx, sy, sx - sc * 0.24f, sy + sc * 0.22f, p.strokePaint)
                }

                drawRealisticSpacecraft(
                    canvas = canvas, rx = ax + sc * 0.42f + vibX * 1.2f, ry = ay - sc * 0.22f + vibY * 1.2f,
                    sc = sc * 0.94f, angleDeg = 38f, t = t, accent = s.accentColor,
                    heavyBoosters = true, showShockCone = true, rcsFiring = true, p = p
                )
            }
        }

        canvas.restore()
    }

    /** Interstellar Gargantua-style relativistic black hole with Einstein lensing & Doppler beaming */
    private fun drawRealisticBlackHole(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        t: Float,
        accent: Int,
        p: ClockCanvasPrimitives
    ) {
        val acR = Color.red(accent)
        val acG = Color.green(accent)
        val acB = Color.blue(accent)
        val wobble = sin(t.toDouble()).toFloat() * 1.5f

        // Deep warped gravitational aura
        p.fillPaint.shader = RadialGradient(
            cx - r * 0.18f, cy, r * 2.8f,
            intArrayOf(
                Color.BLACK,
                Color.argb(245, 255, 232, 180),
                Color.argb(190, acR, acG, acB),
                Color.argb(70, (acR * 0.5f).toInt(), (acG * 0.25f).toInt(), (acB * 0.6f).toInt()),
                Color.TRANSPARENT
            ),
            floatArrayOf(0.28f, 0.38f, 0.54f, 0.78f, 1.0f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r * 2.8f, p.fillPaint)
        p.fillPaint.shader = null

        canvas.save()
        canvas.rotate(-25f + wobble, cx, cy)

        // Upper warped Einstein lensing halo (curved above shadow)
        p.strokePaint.shader = LinearGradient(
            cx - r * 1.2f, cy - r * 1.1f, cx + r * 1.2f, cy,
            Color.parseColor("#FFF8E1"), Color.argb(175, acR, acG, acB), Shader.TileMode.CLAMP
        )
        p.strokePaint.strokeWidth = (r * 0.19f).coerceAtLeast(2.6f)
        p.rectF.set(cx - r * 1.18f, cy - r * 1.16f, cx + r * 1.18f, cy + r * 0.85f)
        canvas.drawArc(p.rectF, 185f, 170f, false, p.strokePaint)

        // Lower warped gravitational image
        p.strokePaint.strokeWidth = (r * 0.14f).coerceAtLeast(2f)
        p.rectF.set(cx - r * 1.08f, cy - r * 0.75f, cx + r * 1.08f, cy + r * 1.08f)
        canvas.drawArc(p.rectF, 12f, 156f, false, p.strokePaint)

        // Rear swirling accretion disk half
        p.strokePaint.shader = SweepGradient(
            cx, cy,
            intArrayOf(Color.WHITE, accent, Color.argb(85, acR, acG, acB), Color.parseColor("#FFE0A3"), Color.WHITE),
            null
        )
        p.strokePaint.strokeWidth = (r * 0.24f).coerceAtLeast(3.2f)
        p.rectF.set(cx - r * 2.25f, cy - r * 0.44f, cx + r * 2.25f, cy + r * 0.44f)
        canvas.drawOval(p.rectF, p.strokePaint)
        p.strokePaint.shader = null

        canvas.restore()

        // Pure #000000 Event Horizon Singularity Shadow + Ultra-Thin Crisp Photon Ring
        p.fillPaint.color = Color.BLACK
        canvas.drawCircle(cx, cy, r * 0.82f, p.fillPaint)
        p.strokePaint.color = Color.argb(235, 255, 246, 220)
        p.strokePaint.strokeWidth = (r * 0.055f).coerceAtLeast(1.3f)
        canvas.drawCircle(cx, cy, r * 0.83f, p.strokePaint)

        // Foreground bright Doppler-beamed accretion ribbon crossing over shadow waist
        canvas.save()
        canvas.rotate(-25f + wobble, cx, cy)
        p.strokePaint.shader = LinearGradient(
            cx - r * 2.2f, cy, cx + r * 2.2f, cy,
            intArrayOf(Color.WHITE, Color.parseColor("#FFD166"), accent, Color.argb(70, acR, acG, acB)),
            floatArrayOf(0f, 0.35f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )
        p.strokePaint.strokeWidth = (r * 0.20f).coerceAtLeast(2.6f)
        p.rectF.set(cx - r * 2.22f, cy - r * 0.42f, cx + r * 2.22f, cy + r * 0.42f)
        canvas.drawArc(p.rectF, 6f, 168f, false, p.strokePaint)
        p.strokePaint.shader = null
        canvas.restore()
    }

    /** Curved gravitational suction filaments literally peeling plasma off the hull toward Event Horizon */
    private fun drawTidalGravityStreams(
        canvas: Canvas,
        rx: Float,
        ry: Float,
        bhX: Float,
        bhY: Float,
        sc: Float,
        t: Float,
        accent: Int,
        p: ClockCanvasPrimitives
    ) {
        val acR = Color.red(accent)
        val acG = Color.green(accent)
        val acB = Color.blue(accent)

        for (i in 0..4) {
            val offset = (i - 2) * sc * 0.20f
            val midX = (rx + bhX) * 0.5f + sin(t * 2.0 + i).toFloat() * sc * 0.12f
            val midY = (ry + bhY) * 0.5f + offset
            streamPath.reset()
            streamPath.moveTo(rx + offset * 0.25f, ry + offset * 0.35f)
            streamPath.quadTo(midX, midY, bhX, bhY)

            p.strokePaint.shader = LinearGradient(
                rx, ry, bhX, bhY,
                Color.argb(25, acR, acG, acB), Color.argb(175, 255, 224, 150),
                Shader.TileMode.CLAMP
            )
            p.strokePaint.strokeWidth = (sc * 0.024f).coerceAtLeast(1.1f)
            canvas.drawPath(streamPath, p.strokePaint)
            p.strokePaint.shader = null

            // Plasma ember sucked along the curved tether into Black Hole
            val pf = ((t * 0.95f + i * 0.21f) % 1f)
            val u1 = 1f - pf
            val ex = u1 * u1 * (rx + offset * 0.25f) + 2f * u1 * pf * midX + pf * pf * bhX
            val ey = u1 * u1 * (ry + offset * 0.35f) + 2f * u1 * pf * midY + pf * pf * bhY
            p.fillPaint.color = if (i % 2 == 0) Color.parseColor("#FFF4B8") else accent
            canvas.drawCircle(ex, ey, (sc * 0.036f * (1f - pf * 0.4f)).coerceAtLeast(1.2f), p.fillPaint)
        }
    }

    /** Multi-stage Falcon Heavy / Starship Aerospace Vehicle with Mach Diamonds, Vapor Bow Shock & RCS Thrusters */
    private fun drawRealisticSpacecraft(
        canvas: Canvas,
        rx: Float,
        ry: Float,
        sc: Float,
        angleDeg: Float,
        t: Float,
        accent: Int,
        heavyBoosters: Boolean,
        showShockCone: Boolean,
        rcsFiring: Boolean,
        p: ClockCanvasPrimitives
    ) {
        val flicker = 0.88f + 0.20f * sin(t * 28.0).toFloat()

        canvas.save()
        canvas.translate(rx, ry)
        canvas.rotate(angleDeg)

        // 1. Prandtl-Glauert Hypersonic Bow Shockwave Cone around nose
        if (showShockCone) {
            p.strokePaint.shader = LinearGradient(
                0f, -sc * 1.15f, 0f, sc * 0.15f,
                Color.argb(150, 226, 240, 255), Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
            p.strokePaint.strokeWidth = (sc * 0.045f).coerceAtLeast(1.3f)
            craftPath.reset()
            craftPath.moveTo(-sc * 0.72f, sc * 0.12f)
            craftPath.quadTo(0f, -sc * 1.38f, sc * 0.72f, sc * 0.12f)
            canvas.drawPath(craftPath, p.strokePaint)
            p.strokePaint.shader = null
        }

        // 2. Volumetric Multi-Layer Supersonic Exhaust Plume + 4 Crisp Mach Shock Diamonds
        val flameBaseY = sc * 0.56f
        val flameLen = sc * (if (heavyBoosters) 1.75f else 1.40f) * flicker

        // Outer wide vacuum plume expansion glow
        p.fillPaint.shader = RadialGradient(
            0f, flameBaseY + sc * 0.25f, flameLen * 0.85f,
            intArrayOf(
                Color.argb(235, 255, 240, 195),
                Color.argb(165, Color.red(accent), Color.green(accent), Color.blue(accent)),
                Color.TRANSPARENT
            ),
            floatArrayOf(0.12f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        flamePath.reset()
        flamePath.moveTo(-sc * 0.26f, flameBaseY)
        flamePath.lineTo(sc * 0.26f, flameBaseY)
        flamePath.quadTo(sc * 0.42f, flameBaseY + flameLen * 0.65f, 0f, flameBaseY + flameLen)
        flamePath.quadTo(-sc * 0.42f, flameBaseY + flameLen * 0.65f, -sc * 0.26f, flameBaseY)
        flamePath.close()
        canvas.drawPath(flamePath, p.fillPaint)
        p.fillPaint.shader = null

        // High-velocity Mach Shock Diamonds + Core Jet
        for (d in 0..3) {
            val dy = flameBaseY + sc * (0.12f + d * 0.24f)
            val dw = sc * (0.13f - d * 0.022f)
            p.fillPaint.color = Color.argb(245 - d * 42, 255, 255, 255)
            flamePath.reset()
            flamePath.moveTo(0f, dy - dw)
            flamePath.lineTo(dw, dy)
            flamePath.lineTo(0f, dy + dw * 1.55f)
            flamePath.lineTo(-dw, dy)
            flamePath.close()
            canvas.drawPath(flamePath, p.fillPaint)
        }

        // 3. Twin Solid / Liquid Side Boosters with Tapered Cones & Side Bell Nozzles
        if (heavyBoosters) {
            for (side in listOf(-1f, 1f)) {
                val bx = side * sc * 0.30f
                // Booster exhaust stream
                p.fillPaint.shader = LinearGradient(
                    bx, sc * 0.54f, bx, sc * 0.54f + flameLen * 0.72f,
                    Color.parseColor("#FFF4B8"), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                flamePath.reset()
                flamePath.moveTo(bx - sc * 0.09f, sc * 0.54f)
                flamePath.lineTo(bx + sc * 0.09f, sc * 0.54f)
                flamePath.lineTo(bx, sc * 0.54f + flameLen * 0.72f)
                flamePath.close()
                canvas.drawPath(flamePath, p.fillPaint)
                p.fillPaint.shader = null

                // Side metallic booster hull (left-lit cylindrical gradient)
                p.fillPaint.shader = LinearGradient(
                    bx - sc * 0.09f, 0f, bx + sc * 0.09f, 0f,
                    Color.parseColor("#F1F5F9"), Color.parseColor("#475569"), Shader.TileMode.CLAMP
                )
                p.rectF.set(bx - sc * 0.085f, -sc * 0.16f, bx + sc * 0.085f, sc * 0.50f)
                canvas.drawRect(p.rectF, p.fillPaint)
                p.fillPaint.shader = null

                // Pointed booster cap + black thermal stripe
                flamePath.reset()
                flamePath.moveTo(bx - sc * 0.085f, -sc * 0.16f)
                flamePath.lineTo(bx, -sc * 0.38f)
                flamePath.lineTo(bx + sc * 0.085f, -sc * 0.16f)
                flamePath.close()
                p.fillPaint.color = Color.parseColor("#E2E8F0")
                canvas.drawPath(flamePath, p.fillPaint)
                p.fillPaint.color = Color.parseColor("#1E293B")
                canvas.drawRect(bx - sc * 0.09f, sc * 0.34f, bx + sc * 0.09f, sc * 0.42f, p.fillPaint)
            }
        }

        // 4. Aero Delta Steering Fins + Titanium Bell Engine Cluster
        p.fillPaint.color = Color.parseColor("#1E293B")
        for (side in listOf(-1f, 1f)) {
            // Swept lower aero fin
            craftPath.reset()
            craftPath.moveTo(side * sc * 0.17f, sc * 0.12f)
            craftPath.lineTo(side * sc * 0.43f, sc * 0.52f)
            craftPath.lineTo(side * sc * 0.17f, sc * 0.48f)
            craftPath.close()
            canvas.drawPath(craftPath, p.fillPaint)
            // Upper hypersonic grid fin lug
            canvas.drawRect(side * sc * 0.18f, -sc * 0.28f, side * sc * 0.29f, -sc * 0.18f, p.fillPaint)
        }
        // Engine cluster nozzles glowing red-hot inside
        for (nx in listOf(-sc * 0.11f, 0f, sc * 0.11f)) {
            p.fillPaint.color = Color.parseColor("#334155")
            craftPath.reset()
            craftPath.moveTo(nx - sc * 0.055f, sc * 0.48f)
            craftPath.lineTo(nx + sc * 0.055f, sc * 0.48f)
            craftPath.lineTo(nx + sc * 0.085f, sc * 0.58f)
            craftPath.lineTo(nx - sc * 0.085f, sc * 0.58f)
            craftPath.close()
            canvas.drawPath(craftPath, p.fillPaint)
        }

        // 5. Realistic Metallic Shaded SpaceX-Style Core Fuselage + Fairing
        p.fillPaint.shader = LinearGradient(
            -sc * 0.20f, 0f, sc * 0.20f, 0f,
            Color.WHITE, Color.parseColor("#64748B"), Shader.TileMode.CLAMP
        )
        craftPath.reset()
        craftPath.moveTo(0f, -sc * 0.96f) // needle aerodynamic tip
        craftPath.quadTo(sc * 0.21f, -sc * 0.60f, sc * 0.19f, sc * 0.48f)
        craftPath.lineTo(-sc * 0.19f, sc * 0.48f)
        craftPath.quadTo(-sc * 0.21f, -sc * 0.60f, 0f, -sc * 0.96f)
        craftPath.close()
        canvas.drawPath(craftPath, p.fillPaint)
        p.fillPaint.shader = null

        // Carbon-fiber stage interstage ring & thermal accent stripes
        p.fillPaint.color = Color.parseColor("#0F172A")
        canvas.drawRect(-sc * 0.185f, -sc * 0.36f, sc * 0.185f, -sc * 0.24f, p.fillPaint)
        p.fillPaint.color = accent
        canvas.drawRect(-sc * 0.185f, -sc * 0.46f, sc * 0.185f, -sc * 0.41f, p.fillPaint)
        // Lit pressurized crew viewport
        p.fillPaint.color = Color.parseColor("#38BDF8")
        canvas.drawCircle(0f, -sc * 0.58f, sc * 0.055f, p.fillPaint)

        // 6. Cold-Gas RCS Attitude Control Thruster Puffs firing sideways from upper nose to resist Black Hole pull
        if (rcsFiring) {
            val rcsPulse = (sin(t * 19.0).toFloat() * 0.5f + 0.5f)
            p.fillPaint.color = Color.argb((185 * rcsPulse).toInt().coerceIn(40, 210), 220, 242, 255)
            flamePath.reset()
            flamePath.moveTo(sc * 0.15f, -sc * 0.50f)
            flamePath.lineTo(sc * (0.42f + 0.18f * rcsPulse), -sc * 0.56f)
            flamePath.lineTo(sc * (0.42f + 0.18f * rcsPulse), -sc * 0.44f)
            flamePath.close()
            canvas.drawPath(flamePath, p.fillPaint)
        }

        canvas.restore()
    }
}
