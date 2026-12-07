package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import kotlin.math.cos
import kotlin.math.sin

internal object CosmosPlanetaryRenderers {

    private val deepStars = floatArrayOf(
        0.11f, 0.14f, 0.87f, 0.19f, 0.24f, 0.28f, 0.72f, 0.23f,
        0.16f, 0.72f, 0.85f, 0.67f, 0.33f, 0.81f, 0.68f, 0.78f,
        0.91f, 0.44f, 0.09f, 0.48f, 0.54f, 0.13f, 0.41f, 0.88f
    )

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
            "saturn_ring_chronos" -> {
                drawStars(canvas, s, p, alpha = 95)

                val planetCy = cy - u * 0.08f
                val planetR = u * 0.145f
                val ringRx = u * 0.34f
                val ringRy = u * 0.095f
                val tiltDeg = -22f

                // Back half of tilted rings
                canvas.save()
                canvas.rotate(tiltDeg, cx, planetCy)
                p.strokePaint.color = Color.argb(110, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                p.strokePaint.strokeWidth = (u * 0.016f).coerceAtLeast(2f)
                p.rectF.set(cx - ringRx, planetCy - ringRy, cx + ringRx, planetCy + ringRy)
                canvas.drawArc(p.rectF, 180f, 180f, false, p.strokePaint)

                p.strokePaint.color = Color.argb(65, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.006f).coerceAtLeast(1.2f)
                p.rectF2.set(cx - ringRx * 1.14f, planetCy - ringRy * 1.14f, cx + ringRx * 1.14f, planetCy + ringRy * 1.14f)
                canvas.drawArc(p.rectF2, 180f, 180f, false, p.strokePaint)
                canvas.restore()

                // Saturn sphere with warm sunlit gradient
                p.fillPaint.shader = RadialGradient(
                    cx - planetR * 0.32f,
                    planetCy - planetR * 0.32f,
                    planetR * 1.45f,
                    intArrayOf(s.accentColor, Color.parseColor("#8A6228"), Color.parseColor("#18130D")),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, planetCy, planetR, p.fillPaint)
                p.fillPaint.shader = null

                // Front half of tilted rings overlapping planet
                canvas.save()
                canvas.rotate(tiltDeg, cx, planetCy)
                p.strokePaint.color = s.accentColor
                p.strokePaint.strokeWidth = (u * 0.018f).coerceAtLeast(2.2f)
                p.rectF.set(cx - ringRx, planetCy - ringRy, cx + ringRx, planetCy + ringRy)
                canvas.drawArc(p.rectF, 0f, 180f, false, p.strokePaint)

                p.strokePaint.color = Color.argb(150, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.006f).coerceAtLeast(1.2f)
                p.rectF2.set(cx - ringRx * 1.14f, planetCy - ringRy * 1.14f, cx + ringRx * 1.14f, planetCy + ringRy * 1.14f)
                canvas.drawArc(p.rectF2, 0f, 180f, false, p.strokePaint)

                // Orbiting moons on ring track (minutes & seconds)
                val minAng = Math.toRadians((s.minute + s.continuousSecond / 60.0) * 6.0 - 90.0)
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(
                    cx + (ringRx * 1.14f * cos(minAng)).toFloat(),
                    planetCy + (ringRy * 1.14f * sin(minAng)).toFloat(),
                    (u * 0.014f).coerceAtLeast(2.2f),
                    p.fillPaint
                )
                if (s.showSeconds) {
                    val secAng = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                    p.fillPaint.color = Color.parseColor("#7FE5FF")
                    canvas.drawCircle(
                        cx + (ringRx * cos(secAng)).toFloat(),
                        planetCy + (ringRy * sin(secAng)).toFloat(),
                        (u * 0.011f).coerceAtLeast(2f),
                        p.fillPaint
                    )
                }
                canvas.restore()

                // Crisp digital time below Saturn
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.11f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, planetCy + u * 0.31f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "black_hole_horizon" -> {
                val r = u * 0.22f
                val spinDeg = (s.continuousSecond * 12f) % 360f

                // Outer gravitational lensing corona
                p.fillPaint.shader = RadialGradient(
                    cx, cy, r * 1.95f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb(120, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0.45f, 0.60f, 1.0f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r * 1.95f, p.fillPaint)
                p.fillPaint.shader = null

                // Rotating Doppler-bright relativistic accretion ring
                canvas.save()
                canvas.rotate(spinDeg, cx, cy)
                p.strokePaint.strokeWidth = (u * 0.022f).coerceAtLeast(3f)
                p.strokePaint.shader = SweepGradient(
                    cx, cy,
                    intArrayOf(
                        Color.argb(25, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                        Color.WHITE,
                        s.accentColor,
                        Color.argb(25, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                    ),
                    null
                )
                canvas.drawCircle(cx, cy, r * 1.08f, p.strokePaint)
                p.strokePaint.shader = null
                canvas.restore()

                // Pure #000000 Event Horizon shadow disc
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(cx, cy, r * 0.96f, p.fillPaint)

                // Thin photon ring
                p.strokePaint.color = Color.argb(180, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.005f).coerceAtLeast(1.2f)
                canvas.drawCircle(cx, cy, r * 0.98f, p.strokePaint)

                // Floating digital time inside the singularity
                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.088f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.028f, p.textPaint)

                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "binary_star_pulsar" -> {
                drawStars(canvas, s, p, alpha = 85)

                val orbitR = u * 0.29f
                // Gravitational wave rings
                val pulsePhase = if (s.showSeconds) (s.continuousSecond % 3f) / 3f else 0.35f
                p.strokePaint.color = Color.argb(((1f - pulsePhase) * 60).toInt(), 255, 255, 255)
                p.strokePaint.strokeWidth = 1.4f
                canvas.drawCircle(cx, cy, orbitR * (0.65f + pulsePhase * 0.55f), p.strokePaint)

                p.strokePaint.color = Color.argb(55, 255, 255, 255)
                canvas.drawCircle(cx, cy, orbitR, p.strokePaint)

                val angle = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                val star1X = cx + (orbitR * cos(angle)).toFloat()
                val star1Y = cy + (orbitR * sin(angle)).toFloat()
                val star2X = cx - (orbitR * cos(angle)).toFloat()
                val star2Y = cy - (orbitR * sin(angle)).toFloat()

                // Star 1 (Cyan / Accent)
                drawGlowingOrb(canvas, star1X, star1Y, u * 0.028f, s.accentColor, p)
                // Star 2 (Warm Solar Gold)
                drawGlowingOrb(canvas, star2X, star2Y, u * 0.022f, Color.parseColor("#FFD166"), p)

                // Hour marker orb on inner track
                val hAng = Math.toRadians(((s.hour12 % 12) + s.minute / 60.0) * 30.0 - 90.0)
                p.strokePaint.color = Color.argb(35, 255, 255, 255)
                canvas.drawCircle(cx, cy, orbitR * 0.62f, p.strokePaint)
                p.fillPaint.color = Color.parseColor("#FF6B6B")
                canvas.drawCircle(
                    cx + (orbitR * 0.62f * cos(hAng)).toFloat(),
                    cy + (orbitR * 0.62f * sin(hAng)).toFloat(),
                    (u * 0.013f).coerceAtLeast(2f),
                    p.fillPaint
                )

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.092f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.032f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "comet_tail_orbit" -> {
                drawStars(canvas, s, p, alpha = 110)

                val rx = u * 0.34f
                val ry = u * 0.25f
                val tiltDeg = -28f

                canvas.save()
                canvas.rotate(tiltDeg, cx, cy)
                p.strokePaint.color = Color.argb(45, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.4f
                p.rectF.set(cx - rx, cy - ry, cx + rx, cy + ry)
                canvas.drawOval(p.rectF, p.strokePaint)

                // Sweeping comet with 12-segment fading tail
                val headDeg = s.continuousSecond * 6.0 - 90.0
                for (t in 12 downTo 1) {
                    val tailRad = Math.toRadians(headDeg - t * 4.2)
                    val frac = 1f - (t / 13f)
                    p.fillPaint.color = Color.argb(
                        (frac * 155).toInt(),
                        Color.red(s.accentColor),
                        Color.green(s.accentColor),
                        Color.blue(s.accentColor)
                    )
                    canvas.drawCircle(
                        cx + (rx * cos(tailRad)).toFloat(),
                        cy + (ry * sin(tailRad)).toFloat(),
                        (u * 0.017f * frac).coerceAtLeast(1f),
                        p.fillPaint
                    )
                }

                val headRad = Math.toRadians(headDeg)
                drawGlowingOrb(
                    canvas,
                    cx + (rx * cos(headRad)).toFloat(),
                    cy + (ry * sin(headRad)).toFloat(),
                    u * 0.020f,
                    Color.WHITE,
                    p,
                    haloColor = s.accentColor
                )
                canvas.restore()

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.115f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.04f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "galaxy_spiral_nebula" -> {
                val baseRot = Math.toRadians(s.continuousSecond * 6.0)
                val maxR = u * 0.38f

                // Soft galactic core glow
                p.fillPaint.shader = RadialGradient(
                    cx, cy, maxR * 0.65f,
                    intArrayOf(
                        Color.argb(85, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                        Color.TRANSPARENT
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, maxR * 0.65f, p.fillPaint)
                p.fillPaint.shader = null

                // Twin logarithmic spiral arms made of star-dots
                for (arm in 0..1) {
                    val armOffset = arm * Math.PI
                    for (i in 4..34) {
                        val t = i / 34f
                        val r = maxR * (0.24f + t * 0.76f)
                        val theta = baseRot + armOffset + t * 4.4
                        val alpha = ((1f - t * 0.65f) * 210f).toInt().coerceIn(25, 220)
                        p.fillPaint.color = if (i % 4 == 0) {
                            Color.argb(alpha, 255, 255, 255)
                        } else {
                            Color.argb(alpha, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                        }
                        val dotR = (u * (0.004f + (1f - t) * 0.005f)).coerceAtLeast(1.1f)
                        canvas.drawCircle(
                            cx + (r * cos(theta)).toFloat(),
                            cy + (r * sin(theta)).toFloat(),
                            dotR,
                            p.fillPaint
                        )
                    }
                }

                // Clear center core & crisp digits
                p.fillPaint.color = Color.argb(190, 0, 0, 0)
                canvas.drawCircle(cx, cy, u * 0.145f, p.fillPaint)
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.095f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.032f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "jupiter_moons_orrery" -> {
                drawStars(canvas, s, p, alpha = 85)
                val centerY = cy + u * 0.03f
                val planetR = u * 0.105f

                // Top time above the Jovian system
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.115f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.21f + s.shiftY, p.textPaint)
                if (s.showDate) {
                    p.textPaint.typeface = p.sansRegular
                    p.textPaint.textSize = u * 0.032f
                    p.textPaint.color = Color.argb(165, 255, 255, 255)
                    canvas.drawText(s.dateUpper, cx, s.height * 0.255f + s.shiftY, p.textPaint)
                }

                // 4 Galilean moon orbits: Io, Europa, Ganymede, Callisto
                val radii = floatArrayOf(u * 0.17f, u * 0.23f, u * 0.295f, u * 0.36f)
                val speeds = floatArrayOf(12f, 6f, 3f, 1.5f)
                val colors = intArrayOf(
                    Color.parseColor("#FFD166"),
                    Color.parseColor("#DCE7FF"),
                    Color.parseColor("#93C5FD"),
                    s.accentColor
                )

                for (i in radii.indices) {
                    p.strokePaint.color = Color.argb(42, 255, 255, 255)
                    p.strokePaint.strokeWidth = 1.3f
                    canvas.drawCircle(cx, centerY, radii[i], p.strokePaint)

                    val deg = (s.continuousSecond + s.minute * 60.0) * speeds[i] - 90.0 + i * 72.0
                    val rad = Math.toRadians(deg)
                    p.fillPaint.color = colors[i]
                    canvas.drawCircle(
                        cx + (radii[i] * cos(rad)).toFloat(),
                        centerY + (radii[i] * sin(rad)).toFloat(),
                        (u * (0.015f - i * 0.0015f)).coerceAtLeast(2f),
                        p.fillPaint
                    )
                }

                // Gas giant banded sphere
                p.fillPaint.shader = RadialGradient(
                    cx - planetR * 0.3f,
                    centerY - planetR * 0.3f,
                    planetR * 1.4f,
                    intArrayOf(Color.parseColor("#E6B88A"), s.accentColor, Color.parseColor("#2B1A12")),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, centerY, planetR, p.fillPaint)
                p.fillPaint.shader = null

                // Subtle equatorial band + Great Red Spot
                p.strokePaint.color = Color.argb(90, 90, 40, 20)
                p.strokePaint.strokeWidth = (planetR * 0.14f).coerceAtLeast(1.5f)
                canvas.drawLine(cx - planetR * 0.92f, centerY - planetR * 0.12f, cx + planetR * 0.92f, centerY - planetR * 0.12f, p.strokePaint)
                p.fillPaint.color = Color.parseColor("#FF5744")
                canvas.drawCircle(cx + planetR * 0.30f, centerY + planetR * 0.22f, (planetR * 0.14f).coerceAtLeast(2f), p.fillPaint)

                p.drawFooterInfo(canvas, s, 0.90f)
            }

            "lunar_phase_dial" -> {
                drawStars(canvas, s, p, alpha = 95)

                val moonCy = cy - u * 0.09f
                val r = u * 0.21f

                // Outer orbital ring
                p.strokePaint.color = Color.argb(55, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.4f
                canvas.drawCircle(cx, moonCy, r * 1.42f, p.strokePaint)

                // Orbiting lunar probe tracking seconds
                val probeAng = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(
                    cx + (r * 1.42f * cos(probeAng)).toFloat(),
                    moonCy + (r * 1.42f * sin(probeAng)).toFloat(),
                    (u * 0.013f).coerceAtLeast(2.2f),
                    p.fillPaint
                )

                // Illuminated full disc base
                p.fillPaint.color = Color.parseColor("#DCE7FF")
                canvas.drawCircle(cx, moonCy, r, p.fillPaint)

                // Subtle craters
                p.fillPaint.color = Color.argb(28, 80, 95, 130)
                canvas.drawCircle(cx - r * 0.25f, moonCy - r * 0.18f, r * 0.16f, p.fillPaint)
                canvas.drawCircle(cx + r * 0.22f, moonCy + r * 0.28f, r * 0.11f, p.fillPaint)
                canvas.drawCircle(cx + r * 0.30f, moonCy - r * 0.30f, r * 0.08f, p.fillPaint)

                // Approximate lunar cycle phase offset (0..29.53 days)
                val synodicDays = 29.53058867
                val knownNewMoonMillis = 1704974220000L // Jan 11 2024 UTC
                val daysSince = (s.nowMillis - knownNewMoonMillis) / 86_400_000.0
                val phase = ((daysSince % synodicDays) + synodicDays) % synodicDays / synodicDays
                // Draw dark terminator shadow sphere shifted horizontally
                val shift = (cos(phase * Math.PI * 2.0) * r * 1.45).toFloat()
                p.fillPaint.color = Color.parseColor("#07080C")
                canvas.drawCircle(cx - shift, moonCy, r * 1.02f, p.fillPaint)

                p.strokePaint.color = Color.argb(80, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.5f
                canvas.drawCircle(cx, moonCy, r, p.strokePaint)

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.105f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, moonCy + r * 1.42f + u * 0.14f, p.textPaint)

                p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
            }

            "zodiac_astrolabe" -> {
                val r = u * 0.34f

                // Outer degree rings
                p.strokePaint.color = Color.argb(140, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                p.strokePaint.strokeWidth = (u * 0.006f).coerceAtLeast(1.4f)
                canvas.drawCircle(cx, cy, r, p.strokePaint)
                canvas.drawCircle(cx, cy, r * 0.82f, p.strokePaint)

                // 12 zodiac divisions
                for (i in 0 until 12) {
                    val rad = Math.toRadians(i * 30.0 - 90.0)
                    canvas.drawLine(
                        cx + (r * 0.82f * cos(rad)).toFloat(),
                        cy + (r * 0.82f * sin(rad)).toFloat(),
                        cx + (r * cos(rad)).toFloat(),
                        cy + (r * sin(rad)).toFloat(),
                        p.strokePaint
                    )
                }

                // Off-center rotating ecliptic ring
                val eclipticAng = Math.toRadians((s.minute + s.continuousSecond / 60.0) * 6.0 - 90.0)
                val offX = cx + (r * 0.14f * cos(eclipticAng)).toFloat()
                val offY = cy + (r * 0.14f * sin(eclipticAng)).toFloat()
                p.strokePaint.color = Color.argb(120, 255, 255, 255)
                canvas.drawCircle(offX, offY, r * 0.56f, p.strokePaint)

                // Sun & Moon astrolabe nodes
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(
                    cx + (r * 0.91f * cos(eclipticAng)).toFloat(),
                    cy + (r * 0.91f * sin(eclipticAng)).toFloat(),
                    (u * 0.017f).coerceAtLeast(2.5f),
                    p.fillPaint
                )

                val hourAng = Math.toRadians(((s.hour12 % 12) + s.minute / 60.0) * 30.0 - 90.0)
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(
                    cx + (r * 0.62f * cos(hourAng)).toFloat(),
                    cy + (r * 0.62f * sin(hourAng)).toFloat(),
                    (u * 0.014f).coerceAtLeast(2.2f),
                    p.fillPaint
                )

                // Clean time inside center
                p.textPaint.typeface = p.serifBold
                p.textPaint.textSize = u * 0.088f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.03f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            else -> return false
        }
        return true
    }

    private fun drawStars(
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives,
        alpha: Int
    ) {
        val u = s.unit
        p.fillPaint.color = Color.argb(alpha, 255, 255, 255)
        for (i in deepStars.indices step 2) {
            val x = s.width * deepStars[i] + s.shiftX
            val y = s.height * deepStars[i + 1] + s.shiftY
            val r = (u * if (i % 4 == 0) 0.0042f else 0.0028f).coerceAtLeast(1f)
            canvas.drawCircle(x, y, r, p.fillPaint)
        }
    }

    private fun drawGlowingOrb(
        canvas: Canvas,
        x: Float,
        y: Float,
        radius: Float,
        coreColor: Int,
        p: ClockCanvasPrimitives,
        haloColor: Int = coreColor
    ) {
        p.fillPaint.shader = RadialGradient(
            x, y, radius * 2.4f,
            intArrayOf(
                Color.argb(130, Color.red(haloColor), Color.green(haloColor), Color.blue(haloColor)),
                Color.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(x, y, radius * 2.4f, p.fillPaint)
        p.fillPaint.shader = null
        p.fillPaint.color = coreColor
        canvas.drawCircle(x, y, radius, p.fillPaint)
    }
}
