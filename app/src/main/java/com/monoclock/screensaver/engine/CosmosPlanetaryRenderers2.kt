package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.sin

internal object CosmosPlanetaryRenderers2 {

    private val planetColors = intArrayOf(
        Color.parseColor("#B0B7C3"), // Mercury
        Color.parseColor("#E8C589"), // Venus
        Color.parseColor("#4FA3FF"), // Earth
        Color.parseColor("#FF6B4A"), // Mars
        Color.parseColor("#E3A87A"), // Jupiter
        Color.parseColor("#F5C878"), // Saturn
        Color.parseColor("#7FE5FF"), // Uranus
        Color.parseColor("#5B7BFF")  // Neptune
    )

    private val planetSizes = floatArrayOf(
        0.008f, 0.011f, 0.012f, 0.010f, 0.020f, 0.017f, 0.014f, 0.014f
    )

    private val planetSpeeds = floatArrayOf(
        24f, 16f, 12f, 9f, 5.5f, 4f, 2.8f, 2f
    )

    private val starCoords = floatArrayOf(
        0.10f, 0.12f, 0.88f, 0.16f, 0.22f, 0.24f, 0.76f, 0.21f,
        0.14f, 0.74f, 0.86f, 0.69f, 0.30f, 0.82f, 0.70f, 0.79f,
        0.90f, 0.43f, 0.08f, 0.47f, 0.52f, 0.11f, 0.44f, 0.87f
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
            "bal_hanuman_sun" -> {
                BalHanumanRenderer.draw(canvas, s, p)
            }

            "solar_horizon_weather" -> {
                drawStars(canvas, s, p, 85)
                val arcCy = cy + u * 0.08f
                val arcR = u * 0.34f
                val hourFloat = s.hour24 + s.minute / 60f
                val isDay = hourFloat in 6f..18f
                val progress = if (isDay) {
                    ((hourFloat - 6f) / 12f).coerceIn(0f, 1f)
                } else {
                    val nightHr = if (hourFloat >= 18f) hourFloat - 18f else hourFloat + 6f
                    (nightHr / 12f).coerceIn(0f, 1f)
                }

                // Horizon base line & semicircular sun/moon arc
                p.strokePaint.color = Color.argb(65, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.005f).coerceAtLeast(1.3f)
                p.rectF.set(cx - arcR, arcCy - arcR, cx + arcR, arcCy + arcR)
                canvas.drawArc(p.rectF, 180f, 180f, false, p.strokePaint)
                canvas.drawLine(cx - arcR - u * 0.06f, arcCy, cx + arcR + u * 0.06f, arcCy, p.strokePaint)

                // Sun or Moon gliding along the arc
                val ang = Math.PI + progress * Math.PI
                val orbX = cx + (arcR * cos(ang)).toFloat()
                val orbY = arcCy + (arcR * sin(ang)).toFloat()
                if (isDay) {
                    drawGlowingSphere(canvas, orbX, orbY, u * 0.032f, s.accentColor, Color.parseColor("#E67A1E"), p)
                } else {
                    drawGlowingSphere(canvas, orbX, orbY, u * 0.028f, Color.parseColor("#DCE7FF"), Color.parseColor("#6B7D9E"), p)
                }

                // Crisp time centered above the horizon
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.14f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, arcCy - arcR * 0.45f, p.textPaint)

                if (s.showSeconds) {
                    p.textPaint.typeface = p.monoBold
                    p.textPaint.textSize = u * 0.036f
                    p.textPaint.color = s.accentColor
                    canvas.drawText("${s.ssStr}s", cx, arcCy - arcR * 0.22f, p.textPaint)
                }

                p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
            }

            "warp_charge_gauge" -> {
                val r = u * 0.34f
                val segments = 36
                val litSegments = ((s.batteryPercent / 100f) * segments).toInt().coerceIn(0, segments)
                val innerR = r * 0.85f

                val sweepIdx = ((s.continuousSecond / 60f) * segments).toInt() % segments
                for (i in 0 until segments) {
                    val rad = Math.toRadians((i.toDouble() / segments) * 360.0 - 90.0)
                    val isLit = i < litSegments
                    val isPulse = s.showSeconds && i == sweepIdx
                    p.strokePaint.color = when {
                        isPulse -> Color.WHITE
                        isLit -> s.accentColor
                        else -> Color.argb(40, 255, 255, 255)
                    }
                    p.strokePaint.strokeWidth = if (isLit || isPulse) (u * 0.012f).coerceAtLeast(2.2f) else (u * 0.006f).coerceAtLeast(1.2f)
                    p.strokePaint.strokeCap = Paint.Cap.ROUND
                    canvas.drawLine(
                        cx + (innerR * cos(rad)).toFloat(),
                        cy + (innerR * sin(rad)).toFloat(),
                        cx + (r * cos(rad)).toFloat(),
                        cy + (r * sin(rad)).toFloat(),
                        p.strokePaint
                    )
                }

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.135f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.02f, p.textPaint)

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.042f
                p.textPaint.color = s.accentColor
                val statusLabel = if (s.isCharging) "⚡ ${s.batteryPercent}% FAST" else "${s.batteryPercent}% POWER"
                canvas.drawText(statusLabel, cx, cy + u * 0.11f, p.textPaint)

                if (s.showDate) {
                    p.textPaint.textSize = u * 0.032f
                    p.textPaint.color = Color.argb(165, 255, 255, 255)
                    canvas.drawText(s.dateUpper, cx, s.height * 0.89f + s.shiftY, p.textPaint)
                }
            }

            "heliocentric_spiral_sun" -> {
                drawStars(canvas, s, p, 85)
                val sunCy = cy + u * 0.04f
                val maxR = u * 0.41f

                // Crisp time above the solar spiral
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.115f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.19f + s.shiftY, p.textPaint)

                // Rotating Archimedean spiral arms radiating from the Sun
                val baseRot = Math.toRadians(s.continuousSecond * 10.0)
                for (arm in 0..1) {
                    val armOff = arm * Math.PI
                    p.path.reset()
                    val steps = 48
                    for (i in 0..steps) {
                        val t = i / steps.toFloat()
                        val r = u * 0.06f + t * (maxR - u * 0.06f)
                        val theta = baseRot + armOff + t * Math.PI * 2.6
                        val x = cx + (r * cos(theta)).toFloat()
                        val y = sunCy + (r * sin(theta)).toFloat()
                        if (i == 0) p.path.moveTo(x, y) else p.path.lineTo(x, y)
                    }
                    p.strokePaint.color = Color.argb(
                        48,
                        Color.red(s.accentColor),
                        Color.green(s.accentColor),
                        Color.blue(s.accentColor)
                    )
                    p.strokePaint.strokeWidth = (u * 0.004f).coerceAtLeast(1.1f)
                    canvas.drawPath(p.path, p.strokePaint)
                }

                // Luminous Sun at center
                drawGlowingSphere(canvas, cx, sunCy, u * 0.056f, s.accentColor, Color.parseColor("#FF8C32"), p)

                // All 8 planets spiraling outward around the Sun
                val tSeconds = s.continuousSecond + s.minute * 60.0
                for (i in 0 until 8) {
                    val frac = (i + 1) / 8.0f
                    val r = u * (0.095f + frac * 0.305f)
                    // Subtle faint orbital ring per planet
                    p.strokePaint.color = Color.argb(26, 255, 255, 255)
                    p.strokePaint.strokeWidth = 1f
                    canvas.drawCircle(cx, sunCy, r, p.strokePaint)

                    val deg = tSeconds * planetSpeeds[i] + i * 45.0 - 90.0
                    val rad = Math.toRadians(deg)
                    val px = cx + (r * cos(rad)).toFloat()
                    val py = sunCy + (r * sin(rad)).toFloat()
                    val pr = (u * planetSizes[i]).coerceAtLeast(2.2f)

                    p.fillPaint.color = planetColors[i]
                    canvas.drawCircle(px, py, pr, p.fillPaint)

                    // Tiny ring around Saturn (index 5) and tiny moon around Earth (index 2)
                    if (i == 5) {
                        p.strokePaint.color = Color.argb(180, 245, 200, 120)
                        p.strokePaint.strokeWidth = (u * 0.004f).coerceAtLeast(1.1f)
                        canvas.save()
                        canvas.rotate(-22f, px, py)
                        p.rectF.set(px - pr * 1.85f, py - pr * 0.55f, px + pr * 1.85f, py + pr * 0.55f)
                        canvas.drawOval(p.rectF, p.strokePaint)
                        canvas.restore()
                    } else if (i == 2) {
                        val moonRad = Math.toRadians(s.continuousSecond * 36.0)
                        p.fillPaint.color = Color.WHITE
                        canvas.drawCircle(
                            px + (pr * 1.9f * cos(moonRad)).toFloat(),
                            py + (pr * 1.9f * sin(moonRad)).toFloat(),
                            (pr * 0.36f).coerceAtLeast(1.1f),
                            p.fillPaint
                        )
                    }
                }

                p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
            }

            "earth_moon_tides" -> {
                drawStars(canvas, s, p, 95)
                val eCy = cy - u * 0.07f
                val eR = u * 0.145f
                val moonOrbit = u * 0.31f

                // Moon orbital track
                p.strokePaint.color = Color.argb(55, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.3f
                canvas.drawCircle(cx, eCy, moonOrbit, p.strokePaint)

                // Atmospheric rim glow + Earth marble
                drawGlowingSphere(canvas, cx, eCy, eR, s.accentColor, Color.parseColor("#1B4D89"), p)
                p.fillPaint.color = Color.argb(150, 82, 196, 136)
                canvas.drawCircle(cx - eR * 0.25f, eCy - eR * 0.12f, eR * 0.34f, p.fillPaint)
                canvas.drawCircle(cx + eR * 0.28f, eCy + eR * 0.18f, eR * 0.26f, p.fillPaint)
                p.fillPaint.color = Color.argb(200, 255, 255, 255)
                canvas.drawCircle(cx, eCy - eR * 0.72f, eR * 0.20f, p.fillPaint)

                // Orbiting Moon
                val mAng = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                p.fillPaint.color = Color.parseColor("#E5ECF8")
                canvas.drawCircle(
                    cx + (moonOrbit * cos(mAng)).toFloat(),
                    eCy + (moonOrbit * sin(mAng)).toFloat(),
                    (u * 0.022f).coerceAtLeast(3f),
                    p.fillPaint
                )

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.11f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, eCy + moonOrbit + u * 0.12f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
            }

            "mars_phobos_deimos" -> {
                drawStars(canvas, s, p, 90)
                val mCy = cy - u * 0.07f
                val mR = u * 0.145f

                // Dual crossing orbits for Phobos & Deimos
                val rx1 = u * 0.27f
                val ry1 = u * 0.16f
                val rx2 = u * 0.36f
                val ry2 = u * 0.20f

                canvas.save()
                canvas.rotate(18f, cx, mCy)
                p.strokePaint.color = Color.argb(50, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.2f
                p.rectF.set(cx - rx1, mCy - ry1, cx + rx1, mCy + ry1)
                canvas.drawOval(p.rectF, p.strokePaint)
                val pAng = Math.toRadians(s.continuousSecond * 12.0 - 90.0)
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(cx + (rx1 * cos(pAng)).toFloat(), mCy + (ry1 * sin(pAng)).toFloat(), (u * 0.012f).coerceAtLeast(2f), p.fillPaint)
                canvas.restore()

                canvas.save()
                canvas.rotate(-24f, cx, mCy)
                p.strokePaint.color = Color.argb(40, 255, 255, 255)
                p.rectF2.set(cx - rx2, mCy - ry2, cx + rx2, mCy + ry2)
                canvas.drawOval(p.rectF2, p.strokePaint)
                val dAng = Math.toRadians(-s.continuousSecond * 6.0 - 90.0)
                p.fillPaint.color = Color.parseColor("#FFD166")
                canvas.drawCircle(cx + (rx2 * cos(dAng)).toFloat(), mCy + (ry2 * sin(dAng)).toFloat(), (u * 0.010f).coerceAtLeast(1.8f), p.fillPaint)
                canvas.restore()

                // Mars sphere
                drawGlowingSphere(canvas, cx, mCy, mR, s.accentColor, Color.parseColor("#6B2415"), p)
                p.fillPaint.color = Color.argb(175, 255, 255, 255)
                canvas.drawCircle(cx, mCy - mR * 0.78f, mR * 0.16f, p.fillPaint)

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.11f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, mCy + u * 0.32f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
            }

            "uranus_vertical_ring" -> {
                drawStars(canvas, s, p, 90)
                val uCy = cy - u * 0.07f
                val uR = u * 0.135f
                val ringRx = u * 0.085f
                val ringRy = u * 0.32f

                // Back vertical ring
                canvas.save()
                canvas.rotate(-8f, cx, uCy)
                p.strokePaint.color = Color.argb(100, 180, 240, 255)
                p.strokePaint.strokeWidth = (u * 0.010f).coerceAtLeast(1.6f)
                p.rectF.set(cx - ringRx, uCy - ringRy, cx + ringRx, uCy + ringRy)
                canvas.drawArc(p.rectF, 90f, 180f, false, p.strokePaint)
                canvas.restore()

                // Pale ice-cyan Uranus globe
                drawGlowingSphere(canvas, cx, uCy, uR, s.accentColor, Color.parseColor("#1E6B7B"), p)

                // Front vertical ring + moons
                canvas.save()
                canvas.rotate(-8f, cx, uCy)
                p.strokePaint.color = Color.argb(200, 220, 250, 255)
                p.strokePaint.strokeWidth = (u * 0.011f).coerceAtLeast(1.8f)
                canvas.drawArc(p.rectF, -90f, 180f, false, p.strokePaint)

                val mAng = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(cx + (ringRx * cos(mAng)).toFloat(), uCy + (ringRy * sin(mAng)).toFloat(), (u * 0.013f).coerceAtLeast(2f), p.fillPaint)
                canvas.restore()

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.11f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, uCy + ringRy + u * 0.12f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
            }

            "neptune_trident_orbit" -> {
                drawStars(canvas, s, p, 95)
                val nCy = cy - u * 0.07f
                val nR = u * 0.14f
                val tritonR = u * 0.30f

                canvas.save()
                canvas.rotate(-30f, cx, nCy)
                p.strokePaint.color = Color.argb(65, 130, 165, 255)
                p.strokePaint.strokeWidth = 1.4f
                p.rectF.set(cx - tritonR, nCy - tritonR * 0.62f, cx + tritonR, nCy + tritonR * 0.62f)
                canvas.drawOval(p.rectF, p.strokePaint)

                // Retrograde Triton moon
                val tAng = Math.toRadians(-s.continuousSecond * 6.0 - 90.0)
                p.fillPaint.color = Color.parseColor("#D8E6FF")
                canvas.drawCircle(
                    cx + (tritonR * cos(tAng)).toFloat(),
                    nCy + (tritonR * 0.62f * sin(tAng)).toFloat(),
                    (u * 0.015f).coerceAtLeast(2.2f),
                    p.fillPaint
                )
                canvas.restore()

                drawGlowingSphere(canvas, cx, nCy, nR, s.accentColor, Color.parseColor("#10225E"), p)

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.105f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                p.textPaint.letterSpacing = 0.14f
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, nCy + u * 0.32f, p.textPaint)
                p.textPaint.letterSpacing = 0f
                p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
            }

            "pluto_charon_dance" -> {
                drawStars(canvas, s, p, 95)
                val bCy = cy - u * 0.05f
                val plutoOrbit = u * 0.11f
                val charonOrbit = u * 0.25f

                p.strokePaint.color = Color.argb(45, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.2f
                canvas.drawCircle(cx, bCy, plutoOrbit, p.strokePaint)
                canvas.drawCircle(cx, bCy, charonOrbit, p.strokePaint)

                // Shared barycenter crosshair
                p.strokePaint.color = Color.argb(120, 255, 255, 255)
                canvas.drawLine(cx - u * 0.02f, bCy, cx + u * 0.02f, bCy, p.strokePaint)
                canvas.drawLine(cx, bCy - u * 0.02f, cx, bCy + u * 0.02f, p.strokePaint)

                val ang = Math.toRadians(s.continuousSecond * 6.0 - 90.0)
                val px = cx + (plutoOrbit * cos(ang)).toFloat()
                val py = bCy + (plutoOrbit * sin(ang)).toFloat()
                val chx = cx - (charonOrbit * cos(ang)).toFloat()
                val chy = bCy - (charonOrbit * sin(ang)).toFloat()

                // Tidal lock tether line
                p.strokePaint.color = Color.argb(55, 255, 255, 255)
                canvas.drawLine(px, py, chx, chy, p.strokePaint)

                drawGlowingSphere(canvas, px, py, u * 0.042f, s.accentColor, Color.parseColor("#54433A"), p)
                drawGlowingSphere(canvas, chx, chy, u * 0.024f, Color.parseColor("#BCC6D4"), Color.parseColor("#3E4652"), p)

                p.textPaint.typeface = p.sansMedium
                p.textPaint.textSize = u * 0.105f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, bCy + charonOrbit + u * 0.13f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.90f, includeDate = true)
            }

            "solar_flare_corona" -> {
                val sunR = u * 0.23f
                val spin = Math.toRadians(s.continuousSecond * 4.0)

                // Radiating solar flare rays
                for (i in 0 until 24) {
                    val rad = spin + Math.toRadians(i * 15.0)
                    val flareLen = sunR * (if (i % 3 == 0) 1.52f else 1.28f)
                    p.strokePaint.color = Color.argb(
                        if (i % 3 == 0) 150 else 75,
                        Color.red(s.accentColor),
                        Color.green(s.accentColor),
                        Color.blue(s.accentColor)
                    )
                    p.strokePaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.5f)
                    canvas.drawLine(
                        cx + (sunR * 1.02f * cos(rad)).toFloat(),
                        cy + (sunR * 1.02f * sin(rad)).toFloat(),
                        cx + (flareLen * cos(rad)).toFloat(),
                        cy + (flareLen * sin(rad)).toFloat(),
                        p.strokePaint
                    )
                }

                // Glowing sun core
                drawGlowingSphere(canvas, cx, cy, sunR, s.accentColor, Color.parseColor("#D9531E"), p)

                // Dark inner readability disc
                p.fillPaint.color = Color.argb(175, 0, 0, 0)
                canvas.drawCircle(cx, cy, sunR * 0.72f, p.fillPaint)

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.105f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.036f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "meteor_shower_radiant" -> {
                drawStars(canvas, s, p, 105)

                // 6 diagonal shooting stars cycling smoothly across the sky
                val phase = (s.continuousSecond / 10f) % 1f
                for (i in 0 until 6) {
                    val offset = (phase + i * 0.166f) % 1f
                    val startX = s.width * (0.18f + i * 0.14f) - offset * u * 0.35f + s.shiftX
                    val startY = s.height * (0.14f + (i % 3) * 0.18f) + offset * u * 0.42f + s.shiftY
                    val tailLen = u * (0.11f + (i % 2) * 0.06f)

                    p.strokePaint.color = Color.argb(180, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                    p.strokePaint.strokeWidth = (u * 0.006f).coerceAtLeast(1.4f)
                    canvas.drawLine(startX, startY, startX + tailLen * 0.7f, startY - tailLen * 0.85f, p.strokePaint)

                    p.fillPaint.color = Color.WHITE
                    canvas.drawCircle(startX, startY, (u * 0.008f).coerceAtLeast(1.6f), p.fillPaint)
                }

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.165f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.04f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.88f, includeDate = true)
            }

            "nebula_supernova_ring" -> {
                drawStars(canvas, s, p, 90)
                val maxR = u * 0.36f
                val pulse = 0.85f + 0.15f * sin(s.continuousSecond * 0.6f)

                // Concentric shockwave shells
                val ringColors = intArrayOf(
                    s.accentColor,
                    Color.parseColor("#C5B4FF"),
                    Color.parseColor("#7FE5FF")
                )
                for (i in 0..2) {
                    val rr = maxR * (0.58f + i * 0.18f) * pulse
                    p.strokePaint.color = Color.argb(145 - i * 35, Color.red(ringColors[i]), Color.green(ringColors[i]), Color.blue(ringColors[i]))
                    p.strokePaint.strokeWidth = (u * (0.012f - i * 0.003f)).coerceAtLeast(1.3f)
                    canvas.drawCircle(cx, cy, rr, p.strokePaint)
                }

                // Scattered glowing ejecta particles
                for (i in 0 until 24) {
                    val rad = Math.toRadians(i * 15.0 + s.continuousSecond * 3.0)
                    val rr = maxR * (0.62f + (i % 4) * 0.10f)
                    p.fillPaint.color = ringColors[i % 3]
                    canvas.drawCircle(cx + (rr * cos(rad)).toFloat(), cy + (rr * sin(rad)).toFloat(), (u * 0.006f).coerceAtLeast(1.4f), p.fillPaint)
                }

                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.105f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.036f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "kepler_elliptical_orbits" -> {
                val rx = u * 0.37f
                val ry = u * 0.15f
                val tilts = floatArrayOf(0f, 60f, 120f)
                val cols = intArrayOf(s.accentColor, Color.parseColor("#7FE5FF"), Color.parseColor("#FFD166"))

                for (i in 0..2) {
                    canvas.save()
                    canvas.rotate(tilts[i], cx, cy)
                    p.strokePaint.color = Color.argb(80, 255, 255, 255)
                    p.strokePaint.strokeWidth = 1.4f
                    p.rectF.set(cx - rx, cy - ry, cx + rx, cy + ry)
                    canvas.drawOval(p.rectF, p.strokePaint)

                    val rad = Math.toRadians(s.continuousSecond * (6.0 + i * 3.0) + i * 120.0 - 90.0)
                    p.fillPaint.color = cols[i]
                    canvas.drawCircle(
                        cx + (rx * cos(rad)).toFloat(),
                        cy + (ry * sin(rad)).toFloat(),
                        (u * 0.017f).coerceAtLeast(2.4f),
                        p.fillPaint
                    )
                    canvas.restore()
                }

                p.fillPaint.color = Color.argb(200, 0, 0, 0)
                canvas.drawCircle(cx, cy, u * 0.13f, p.fillPaint)
                p.textPaint.typeface = p.sansBold
                p.textPaint.textSize = u * 0.092f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, cy + u * 0.032f, p.textPaint)
                p.drawFooterInfo(canvas, s, 0.89f, includeDate = true)
            }

            "space_station_radar" -> {
                drawStars(canvas, s, p, 95)

                // Large planetary horizon arc at bottom
                val horizonR = u * 0.82f
                val horizonCy = s.height * 0.82f + horizonR + s.shiftY
                p.fillPaint.shader = RadialGradient(
                    cx, horizonCy, horizonR * 1.08f,
                    intArrayOf(Color.BLACK, Color.parseColor("#183E6B"), s.accentColor, Color.TRANSPARENT),
                    floatArrayOf(0.88f, 0.96f, 0.985f, 1.0f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, horizonCy, horizonR * 1.08f, p.fillPaint)
                p.fillPaint.shader = null

                // Orbiting satellite beacon sweeping across upper arc
                val satDeg = -135.0 + ((s.continuousSecond / 60.0) * 90.0)
                val satRad = Math.toRadians(satDeg)
                val satOrbit = horizonR * 1.06f
                val sx = cx + (satOrbit * cos(satRad)).toFloat()
                val sy = horizonCy + (satOrbit * sin(satRad)).toFloat()
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(sx, sy, (u * 0.012f).coerceAtLeast(2.2f), p.fillPaint)

                // Crisp orbital telemetry clock
                p.textPaint.typeface = p.monoBold
                p.textPaint.textSize = u * 0.145f
                p.textPaint.color = Color.WHITE
                p.textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${s.hhStr}:${s.mmStr}", cx, s.height * 0.34f + s.shiftY, p.textPaint)

                if (s.showDate) {
                    p.textPaint.typeface = p.sansMedium
                    p.textPaint.textSize = u * 0.035f
                    p.textPaint.color = s.accentColor
                    canvas.drawText("LEO ORBIT • ${s.dateUpper}", cx, s.height * 0.40f + s.shiftY, p.textPaint)
                }
                p.drawFooterInfo(canvas, s, 0.89f)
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
        for (i in starCoords.indices step 2) {
            val x = s.width * starCoords[i] + s.shiftX
            val y = s.height * starCoords[i + 1] + s.shiftY
            val r = (u * if (i % 4 == 0) 0.0042f else 0.0028f).coerceAtLeast(1f)
            canvas.drawCircle(x, y, r, p.fillPaint)
        }
    }

    private fun drawGlowingSphere(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        highlightColor: Int,
        shadowColor: Int,
        p: ClockCanvasPrimitives
    ) {
        p.fillPaint.shader = RadialGradient(
            cx, cy, r * 1.55f,
            intArrayOf(
                Color.argb(80, Color.red(highlightColor), Color.green(highlightColor), Color.blue(highlightColor)),
                Color.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r * 1.55f, p.fillPaint)
        p.fillPaint.shader = null

        p.fillPaint.shader = RadialGradient(
            cx - r * 0.32f,
            cy - r * 0.32f,
            r * 1.45f,
            intArrayOf(highlightColor, shadowColor, Color.parseColor("#0B0C10")),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r, p.fillPaint)
        p.fillPaint.shader = null
    }
}
