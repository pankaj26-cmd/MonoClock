package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

internal object NatureAndMotionRenderers {

    fun drawClouds(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale
        val drift = (sin(s.continuousSecond * 0.45 + variant) * u * 0.045f).toFloat()
        val acR = Color.red(s.accentColor)
        val acG = Color.green(s.accentColor)
        val acB = Color.blue(s.accentColor)

        canvas.save()
        if (variant % 2 == 1) canvas.scale(-1f, 1f, ax, ay)

        when (artIdx) {
            0 -> {
                // Art 0: Realistic Sunlit Cumulus with Crepuscular God-Rays
                val sx = ax + u * 0.13f
                val sy = ay - u * 0.09f
                p.fillPaint.shader = RadialGradient(
                    sx, sy, u * 0.22f,
                    intArrayOf(Color.argb(235, 255, 240, 185), Color.argb(120, acR, acG, acB), Color.TRANSPARENT),
                    floatArrayOf(0.20f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(sx, sy, u * 0.22f, p.fillPaint)
                p.fillPaint.shader = null
                p.fillPaint.color = Color.parseColor("#FFF4CC")
                canvas.drawCircle(sx, sy, u * 0.055f, p.fillPaint)

                // Sunbeam shafts piercing behind cloud
                for (ray in -1..1) {
                    p.path.reset()
                    p.path.moveTo(sx, sy)
                    p.path.lineTo(sx - u * 0.18f + ray * u * 0.08f, ay + u * 0.16f)
                    p.path.lineTo(sx - u * 0.10f + ray * u * 0.08f, ay + u * 0.16f)
                    p.path.close()
                    p.fillPaint.color = Color.argb(24, 255, 232, 165)
                    canvas.drawPath(p.path, p.fillPaint)
                }

                drawVolumetricCloud(canvas, ax - u * 0.07f + drift, ay + u * 0.02f, u * 0.105f, Color.parseColor("#F8FAFC"), Color.parseColor("#475569"), p)
                drawVolumetricCloud(canvas, ax + u * 0.14f - drift * 0.5f, ay + u * 0.07f, u * 0.075f, Color.parseColor("#E2E8F0"), Color.parseColor("#334155"), p)
            }

            1 -> {
                // Art 1: Supercell Nimbus with Forked Lightning & Shaded Rain Curtains
                val flash = (s.continuousSecond % 3.2f) < 0.35f
                if (flash) {
                    p.fillPaint.shader = RadialGradient(
                        ax, ay + u * 0.05f, u * 0.26f,
                        intArrayOf(Color.argb(95, 255, 224, 130), Color.TRANSPARENT),
                        null,
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawCircle(ax, ay + u * 0.05f, u * 0.26f, p.fillPaint)
                    p.fillPaint.shader = null
                }

                // Slanted rain sheet
                p.strokePaint.color = Color.argb(115, 127, 229, 255)
                p.strokePaint.strokeWidth = 1.4f
                for (r in -3..3) {
                    val rx = ax + r * u * 0.052f
                    val ry = ay + u * 0.03f + ((s.continuousSecond * 0.9f + (r + 3) * 0.17f) % 1f) * u * 0.09f
                    canvas.drawLine(rx, ry, rx - u * 0.020f, ry + u * 0.048f, p.strokePaint)
                }

                // Forked Lightning Bolt (glow outer + white-hot core)
                p.path.reset()
                p.path.moveTo(ax + u * 0.01f, ay - u * 0.01f)
                p.path.lineTo(ax - u * 0.045f, ay + u * 0.065f)
                p.path.lineTo(ax + u * 0.018f, ay + u * 0.078f)
                p.path.lineTo(ax - u * 0.038f, ay + u * 0.175f)
                p.path.moveTo(ax - u * 0.025f, ay + u * 0.070f)
                p.path.lineTo(ax - u * 0.080f, ay + u * 0.125f)

                p.strokePaint.color = Color.argb(if (flash) 190 else 95, 255, 209, 102)
                p.strokePaint.strokeWidth = (u * 0.016f).coerceAtLeast(3f)
                canvas.drawPath(p.path, p.strokePaint)
                p.strokePaint.color = Color.argb(if (flash) 255 else 150, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.006f).coerceAtLeast(1.3f)
                canvas.drawPath(p.path, p.strokePaint)

                drawVolumetricCloud(canvas, ax + drift * 0.4f, ay - u * 0.045f, u * 0.115f, Color.parseColor("#94A3B8"), Color.parseColor("#1E293B"), p)
            }

            2 -> {
                // Art 2: Cratered Moon + Corona Halo + Iridescent Night Stratus
                val mx = ax - u * 0.12f
                val my = ay - u * 0.07f
                val mr = u * 0.072f
                p.fillPaint.shader = RadialGradient(
                    mx, my, mr * 2.2f,
                    intArrayOf(Color.argb(85, 210, 228, 255), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(mx, my, mr * 2.2f, p.fillPaint)
                p.fillPaint.shader = null

                p.fillPaint.shader = RadialGradient(
                    mx - mr * 0.3f, my - mr * 0.3f, mr * 1.4f,
                    Color.parseColor("#F1F5F9"), Color.parseColor("#94A3B8"),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(mx, my, mr, p.fillPaint)
                p.fillPaint.shader = null
                // Craters
                p.fillPaint.color = Color.argb(45, 51, 65, 85)
                canvas.drawCircle(mx - mr * 0.32f, my + mr * 0.12f, mr * 0.16f, p.fillPaint)
                canvas.drawCircle(mx + mr * 0.22f, my - mr * 0.25f, mr * 0.11f, p.fillPaint)
                canvas.drawCircle(mx + mr * 0.14f, my + mr * 0.34f, mr * 0.09f, p.fillPaint)

                // Twinkling stars
                for (st in 0..4) {
                    val sx = ax + (st - 1.5f) * u * 0.09f
                    val sy = ay - u * 0.12f + (st % 2) * u * 0.04f
                    val al = (120 + (90 * sin(s.continuousSecond * 2.2 + st)).toInt()).coerceIn(50, 255)
                    p.fillPaint.color = Color.argb(al, 255, 255, 255)
                    canvas.drawCircle(sx, sy, (u * 0.005f).coerceAtLeast(1.2f), p.fillPaint)
                }

                drawVolumetricCloud(canvas, ax + u * 0.07f + drift, ay + u * 0.035f, u * 0.090f, Color.argb(210, acR, acG, acB), Color.parseColor("#1E2433"), p)
            }

            else -> {
                // Art 3: Shimmering Polar Aurora Curtains + Starlit Mist Clouds
                for (col in -8..8) {
                    val f = col / 8f
                    val x = ax + f * u * 0.28f
                    val waveY = ay - u * 0.06f + (sin(f * 3.0 + s.continuousSecond * 1.5 + variant) * u * 0.03f).toFloat()
                    val h = u * (0.11f + 0.05f * cos(f * 2.5 + s.continuousSecond).toFloat())
                    p.strokePaint.shader = LinearGradient(
                        x, waveY - h, x, waveY + u * 0.04f,
                        intArrayOf(Color.TRANSPARENT, Color.parseColor("#6EE7B7"), s.accentColor, Color.TRANSPARENT),
                        floatArrayOf(0f, 0.35f, 0.7f, 1f),
                        Shader.TileMode.CLAMP
                    )
                    p.strokePaint.strokeWidth = (u * 0.016f).coerceAtLeast(2.2f)
                    canvas.drawLine(x, waveY - h, x - u * 0.015f, waveY + u * 0.04f, p.strokePaint)
                }
                p.strokePaint.shader = null
                drawVolumetricCloud(canvas, ax + drift * 0.4f, ay + u * 0.08f, u * 0.082f, Color.parseColor("#CBD5E1"), Color.parseColor("#1E293B"), p)
            }
        }
        canvas.restore()
    }

    fun drawWater(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale
        val acR = Color.red(s.accentColor)
        val acG = Color.green(s.accentColor)
        val acB = Color.blue(s.accentColor)

        when (artIdx) {
            0 -> {
                // Art 0: Deep Moonlit Ocean Swells with Shimmering Reflection & Foam Crest
                val moonY = ay - u * 0.12f
                p.fillPaint.shader = RadialGradient(
                    ax, moonY, u * 0.18f,
                    intArrayOf(Color.argb(95, 220, 236, 255), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(ax, moonY, u * 0.18f, p.fillPaint)
                p.fillPaint.shader = null
                p.fillPaint.color = Color.parseColor("#F1F5F9")
                canvas.drawCircle(ax, moonY, u * 0.040f, p.fillPaint)

                for (layer in 0..2) {
                    p.path.reset()
                    val yOff = ay - u * 0.02f + layer * u * 0.052f
                    val amp = u * (0.024f - layer * 0.004f)
                    val phase = s.continuousSecond * (2.0 + layer * 0.6) + variant
                    val left = ax - u * 0.34f
                    val span = u * 0.68f
                    p.path.moveTo(left, ay + u * 0.18f)
                    for (i in 0..32) {
                        val frac = i / 32f
                        val x = left + frac * span
                        val y = yOff + (sin(frac * Math.PI * 3.0 + phase) * amp).toFloat()
                        p.path.lineTo(x, y)
                    }
                    p.path.lineTo(left + span, ay + u * 0.18f)
                    p.path.close()
                    p.fillPaint.shader = LinearGradient(
                        ax, yOff - amp, ax, ay + u * 0.18f,
                        Color.argb(200 - layer * 30, acR, acG, acB),
                        Color.argb(245, 5, 10, 20),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawPath(p.path, p.fillPaint)
                    p.fillPaint.shader = null

                    // Specular foam highlight along wave ridge
                    p.path.reset()
                    for (i in 0..24) {
                        val frac = i / 24f
                        val x = left + frac * span
                        val y = yOff + (sin(frac * Math.PI * 3.0 + phase) * amp).toFloat()
                        if (i == 0) p.path.moveTo(x, y) else p.path.lineTo(x, y)
                    }
                    p.strokePaint.color = Color.argb(175 - layer * 40, 255, 255, 255)
                    p.strokePaint.strokeWidth = (u * 0.0055f).coerceAtLeast(1.2f)
                    canvas.drawPath(p.path, p.strokePaint)
                }
            }

            1 -> {
                // Art 1: 3D Pond Splash Crown + Refracting Concentric Ripples
                val t = (s.continuousSecond % 2.4f) / 2.4f
                for (r in 0..3) {
                    val f = (t + r * 0.25f) % 1f
                    val rr = u * (0.045f + f * 0.28f)
                    p.strokePaint.color = Color.argb(((1f - f) * 210).toInt(), acR, acG, acB)
                    p.strokePaint.strokeWidth = (u * (0.010f - f * 0.006f)).coerceAtLeast(1.2f)
                    p.rectF.set(ax - rr, ay + u * 0.04f - rr * 0.36f, ax + rr, ay + u * 0.04f + rr * 0.36f)
                    canvas.drawOval(p.rectF, p.strokePaint)
                }
                // Central splash crown & leaping liquid droplet
                val crownH = u * (0.055f + 0.035f * sin(s.continuousSecond * 3.5).toFloat())
                p.path.reset()
                p.path.moveTo(ax - u * 0.085f, ay + u * 0.04f)
                p.path.lineTo(ax - u * 0.065f, ay + u * 0.04f - crownH * 0.7f)
                p.path.lineTo(ax - u * 0.025f, ay + u * 0.04f - crownH * 0.35f)
                p.path.lineTo(ax, ay + u * 0.04f - crownH)
                p.path.lineTo(ax + u * 0.025f, ay + u * 0.04f - crownH * 0.35f)
                p.path.lineTo(ax + u * 0.065f, ay + u * 0.04f - crownH * 0.7f)
                p.path.lineTo(ax + u * 0.085f, ay + u * 0.04f)
                p.path.close()
                p.fillPaint.shader = LinearGradient(
                    ax, ay + u * 0.04f - crownH, ax, ay + u * 0.04f,
                    Color.WHITE, s.accentColor, Shader.TileMode.CLAMP
                )
                canvas.drawPath(p.path, p.fillPaint)
                p.fillPaint.shader = null
                // Airborne droplet orb
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(ax, ay - crownH * 0.9f, (u * 0.014f).coerceAtLeast(2.2f), p.fillPaint)
            }

            2 -> {
                // Art 2: Canyon Cliffs Flanking Cascading Waterfall + Plunge Pool Mist
                p.fillPaint.color = Color.parseColor("#181E2B")
                p.path.reset()
                p.path.moveTo(ax - u * 0.32f, ay + u * 0.14f)
                p.path.lineTo(ax - u * 0.32f, ay - u * 0.14f)
                p.path.lineTo(ax - u * 0.12f, ay - u * 0.10f)
                p.path.lineTo(ax - u * 0.15f, ay + u * 0.14f)
                p.path.close()
                canvas.drawPath(p.path, p.fillPaint)

                p.path.reset()
                p.path.moveTo(ax + u * 0.32f, ay + u * 0.14f)
                p.path.lineTo(ax + u * 0.32f, ay - u * 0.15f)
                p.path.lineTo(ax + u * 0.11f, ay - u * 0.10f)
                p.path.lineTo(ax + u * 0.14f, ay + u * 0.14f)
                p.path.close()
                canvas.drawPath(p.path, p.fillPaint)

                val fall = (s.continuousSecond * 0.85f) % 1f
                for (col in -3..3) {
                    val x = ax + col * u * 0.032f
                    p.strokePaint.shader = LinearGradient(
                        x, ay - u * 0.11f, x, ay + u * 0.12f,
                        Color.argb(230, 255, 255, 255), s.accentColor, Shader.TileMode.CLAMP
                    )
                    p.strokePaint.strokeWidth = (u * 0.011f).coerceAtLeast(1.8f)
                    canvas.drawLine(x, ay - u * 0.10f, x, ay + u * 0.11f, p.strokePaint)

                    val my = ay - u * 0.09f + ((fall + (col + 3) * 0.15f) % 1f) * u * 0.18f
                    p.fillPaint.color = Color.WHITE
                    canvas.drawCircle(x, my, (u * 0.007f).coerceAtLeast(1.3f), p.fillPaint)
                }
                p.strokePaint.shader = null
                drawVolumetricCloud(canvas, ax, ay + u * 0.125f, u * 0.055f, Color.argb(190, 255, 255, 255), Color.argb(95, acR, acG, acB), p)
            }

            else -> {
                // Art 3: Abyssal Whirlpool Vortex with Shaded Radial Depth & Spiral Foam
                p.fillPaint.shader = RadialGradient(
                    ax, ay, u * 0.25f,
                    intArrayOf(Color.BLACK, Color.argb(120, acR, acG, acB), Color.TRANSPARENT),
                    floatArrayOf(0.18f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(ax, ay, u * 0.25f, p.fillPaint)
                p.fillPaint.shader = null

                val baseRot = Math.toRadians(s.continuousSecond * 14.0)
                for (arm in 0..2) {
                    p.path.reset()
                    val armOff = arm * (Math.PI * 2.0 / 3.0)
                    for (i in 0..32) {
                        val f = i / 32f
                        val r = u * (0.025f + f * 0.22f)
                        val th = baseRot + armOff + f * Math.PI * 2.2
                        val x = ax + (r * cos(th)).toFloat()
                        val y = ay + (r * 0.56f * sin(th)).toFloat()
                        if (i == 0) p.path.moveTo(x, y) else p.path.lineTo(x, y)
                    }
                    p.strokePaint.color = if (arm == 0) Color.WHITE else Color.argb(175, acR, acG, acB)
                    p.strokePaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.5f)
                    canvas.drawPath(p.path, p.strokePaint)
                }
            }
        }
    }

    fun drawSports(variant: Int, canvas: Canvas, s: ClockRenderState, p: ClockCanvasPrimitives) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val pl = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = pl.artCx
        val ay = pl.artCy
        val u = s.unit * pl.artScale

        when (artIdx) {
            0 -> {
                // Art 0: Shaded 3D Leather Basketball + Court Rim Reflection
                val bounce = abs(sin(s.continuousSecond * 2.8 + variant))
                val r = u * 0.088f
                val by = ay + u * 0.045f - (bounce * u * 0.145).toFloat()

                // Court shadow shrinks with altitude
                p.fillPaint.color = Color.argb((120 * (1.0 - bounce * 0.6)).toInt().coerceIn(30, 120), 255, 255, 255)
                p.rectF.set(ax - r * 0.85f, ay + u * 0.125f, ax + r * 0.85f, ay + u * 0.150f)
                canvas.drawOval(p.rectF, p.fillPaint)

                // 3D Sphere Gradient
                p.fillPaint.shader = RadialGradient(
                    ax - r * 0.32f, by - r * 0.35f, r * 1.45f,
                    intArrayOf(Color.parseColor("#FFB347"), s.accentColor, Color.parseColor("#3B1708")),
                    floatArrayOf(0.08f, 0.55f, 1.0f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(ax, by, r, p.fillPaint)
                p.fillPaint.shader = null

                // Leather seam ribs
                p.strokePaint.color = Color.parseColor("#1D0B04")
                p.strokePaint.strokeWidth = (r * 0.075f).coerceAtLeast(1.4f)
                canvas.drawLine(ax - r * 0.96f, by, ax + r * 0.96f, by, p.strokePaint)
                canvas.drawLine(ax, by - r * 0.96f, ax, by + r * 0.96f, p.strokePaint)
                p.rectF.set(ax - r * 1.15f, by - r * 0.65f, ax - r * 0.25f, by + r * 0.65f)
                canvas.drawArc(p.rectF, -65f, 130f, false, p.strokePaint)
                p.rectF.set(ax + r * 0.25f, by - r * 0.65f, ax + r * 1.15f, by + r * 0.65f)
                canvas.drawArc(p.rectF, 115f, 130f, false, p.strokePaint)
            }

            1 -> {
                // Art 1: Olympic Archery Target + 3D Carbon Arrow Hit
                val r = u * 0.165f
                val ringCols = intArrayOf(
                    Color.parseColor("#1F2937"),
                    Color.parseColor("#2563EB"),
                    Color.parseColor("#DC2626"),
                    Color.parseColor("#FACC15")
                )
                for (i in 0..3) {
                    p.fillPaint.color = ringCols[i]
                    canvas.drawCircle(ax, ay, r * (1f - i * 0.23f), p.fillPaint)
                    p.strokePaint.color = Color.argb(90, 0, 0, 0)
                    p.strokePaint.strokeWidth = 1.2f
                    canvas.drawCircle(ax, ay, r * (1f - i * 0.23f), p.strokePaint)
                }

                // 3D Arrow Shaft & Fletching angled toward bullseye
                val pulse = abs(sin(s.continuousSecond * 2.5)).toFloat()
                p.strokePaint.color = Color.argb((140 * pulse).toInt(), 255, 255, 255)
                p.strokePaint.strokeWidth = 1.4f
                canvas.drawCircle(ax, ay, r * 0.18f + pulse * r * 0.12f, p.strokePaint)

                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.8f)
                canvas.drawLine(ax, ay, ax + r * 0.98f, ay - r * 0.72f, p.strokePaint)
                // Fletching vanes
                p.strokePaint.color = s.accentColor
                p.strokePaint.strokeWidth = (u * 0.010f).coerceAtLeast(2f)
                canvas.drawLine(ax + r * 0.80f, ay - r * 0.59f, ax + r * 0.86f, ay - r * 0.76f, p.strokePaint)
                canvas.drawLine(ax + r * 0.80f, ay - r * 0.59f, ax + r * 0.98f, ay - r * 0.55f, p.strokePaint)
            }

            2 -> {
                // Art 2: F1 Night Grand Prix Circuit with Illuminated Kerbs & Twin Headlights
                val rx = u * 0.29f
                val ry = u * 0.115f
                p.strokePaint.color = Color.parseColor("#181C24")
                p.strokePaint.strokeWidth = (u * 0.036f).coerceAtLeast(5f)
                p.rectF.set(ax - rx, ay - ry, ax + rx, ay + ry)
                canvas.drawOval(p.rectF, p.strokePaint)

                p.strokePaint.color = Color.argb(120, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                p.strokePaint.strokeWidth = 1.5f
                p.rectF.set(ax - rx * 0.92f, ay - ry * 0.85f, ax + rx * 0.92f, ay + ry * 0.85f)
                canvas.drawOval(p.rectF, p.strokePaint)

                val rad = Math.toRadians(s.continuousSecond * 14.0 - 90.0)
                val cxCar = ax + (rx * cos(rad)).toFloat()
                val cyCar = ay + (ry * sin(rad)).toFloat()
                // Headlight cone ahead of car
                p.fillPaint.shader = RadialGradient(
                    cxCar, cyCar, u * 0.075f,
                    intArrayOf(Color.WHITE, Color.argb(150, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cxCar, cyCar, u * 0.075f, p.fillPaint)
                p.fillPaint.shader = null
                p.fillPaint.color = Color.WHITE
                canvas.drawCircle(cxCar, cyCar, (u * 0.016f).coerceAtLeast(2.4f), p.fillPaint)
            }

            else -> {
                // Art 3: Stadium Night Cricket / Stitched Ball + Willow Bat + Floodlights
                for (side in listOf(-1f, 1f)) {
                    p.path.reset()
                    p.path.moveTo(ax + side * u * 0.22f, ay - u * 0.16f)
                    p.path.lineTo(ax - u * 0.08f, ay + u * 0.12f)
                    p.path.lineTo(ax + u * 0.08f, ay + u * 0.12f)
                    p.path.close()
                    p.fillPaint.color = Color.argb(18, 255, 255, 255)
                    canvas.drawPath(p.path, p.fillPaint)
                }

                // Glowing Cricket Wickets + Bails
                p.strokePaint.color = Color.parseColor("#E2E8F0")
                p.strokePaint.strokeWidth = (u * 0.009f).coerceAtLeast(1.8f)
                for (st in -1..1) {
                    val sx = ax + st * u * 0.032f
                    canvas.drawLine(sx, ay - u * 0.075f, sx, ay + u * 0.10f, p.strokePaint)
                }
                p.strokePaint.color = Color.parseColor("#FFD166")
                canvas.drawLine(ax - u * 0.040f, ay - u * 0.078f, ax + u * 0.040f, ay - u * 0.078f, p.strokePaint)

                // Shaded 3D leather cricket ball sweeping past stumps
                val bx = ax + (sin(s.continuousSecond * 2.8) * u * 0.20).toFloat()
                val br = u * 0.034f
                p.fillPaint.shader = RadialGradient(
                    bx - br * 0.3f, ay - u * 0.015f - br * 0.3f, br * 1.4f,
                    Color.parseColor("#FF5C5C"), Color.parseColor("#6B0F1A"),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(bx, ay - u * 0.015f, br, p.fillPaint)
                p.fillPaint.shader = null
                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = 1.4f
                canvas.drawLine(bx - br * 0.7f, ay - u * 0.015f - br * 0.5f, bx + br * 0.7f, ay - u * 0.015f + br * 0.5f, p.strokePaint)
            }
        }
    }

    fun drawRunnerOrWalker(
        isRunning: Boolean,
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
        val sc = u * 0.125f
        val mirror = (variant % 2 == 1)

        val freq = if (isRunning) 6.2 else 3.0
        val phase = s.continuousSecond * freq + variant
        val stride = sin(phase).toFloat()
        val bob = if (isRunning) abs(cos(phase)).toFloat() * sc * 0.14f else abs(sin(phase)).toFloat() * sc * 0.06f
        val lean = if (isRunning) 0.26f else 0.07f

        canvas.save()
        if (mirror) canvas.scale(-1f, 1f, ax, ay)

        // Realistic environmental backdrops
        when (artIdx) {
            0 -> {
                // Perspective stadium lane + dusk glow orb
                p.fillPaint.shader = RadialGradient(
                    ax + sc * 0.8f, ay - sc * 0.6f, sc * 1.6f,
                    intArrayOf(Color.argb(60, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)), Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(ax + sc * 0.8f, ay - sc * 0.6f, sc * 1.6f, p.fillPaint)
                p.fillPaint.shader = null
                p.strokePaint.color = Color.argb(75, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.6f
                canvas.drawLine(ax - sc * 2.2f, ay + sc * 0.96f, ax + sc * 2.2f, ay + sc * 0.96f, p.strokePaint)
                p.strokePaint.color = Color.argb(40, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                canvas.drawLine(ax - sc * 1.9f, ay + sc * 1.12f, ax + sc * 1.9f, ay + sc * 1.12f, p.strokePaint)
            }
            1 -> {
                if (isRunning) {
                    // Shaded Alpine Snow-Capped Ridges
                    p.path.reset()
                    p.path.moveTo(ax - sc * 2.1f, ay + sc * 0.96f)
                    p.path.lineTo(ax - sc * 0.9f, ay - sc * 0.45f)
                    p.path.lineTo(ax, ay + sc * 0.35f)
                    p.path.lineTo(ax + sc * 1.05f, ay - sc * 0.62f)
                    p.path.lineTo(ax + sc * 2.1f, ay + sc * 0.96f)
                    p.path.close()
                    p.fillPaint.shader = LinearGradient(
                        ax, ay - sc * 0.62f, ax, ay + sc * 0.96f,
                        Color.parseColor("#475569"), Color.parseColor("#0F172A"),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawPath(p.path, p.fillPaint)
                    p.fillPaint.shader = null
                    // Snow cap peak highlight
                    p.path.reset()
                    p.path.moveTo(ax + sc * 1.05f, ay - sc * 0.62f)
                    p.path.lineTo(ax + sc * 0.72f, ay - sc * 0.30f)
                    p.path.lineTo(ax + sc * 1.38f, ay - sc * 0.32f)
                    p.path.close()
                    p.fillPaint.color = Color.parseColor("#E2E8F0")
                    canvas.drawPath(p.path, p.fillPaint)
                } else {
                    // Rainy Cobblestone Pavement & Slanted Raindrops
                    p.strokePaint.color = Color.argb(75, 255, 255, 255)
                    p.strokePaint.strokeWidth = 1.6f
                    canvas.drawLine(ax - sc * 2.2f, ay + sc * 0.96f, ax + sc * 2.2f, ay + sc * 0.96f, p.strokePaint)
                    p.strokePaint.color = Color.argb(140, 127, 229, 255)
                    p.strokePaint.strokeWidth = 1.3f
                    for (r in -3..3) {
                        val rx = ax + r * sc * 0.52f
                        val ry = ay - sc * 1.15f + ((s.continuousSecond * 0.95f + (r + 3) * 0.16f) % 1f) * sc * 1.85f
                        canvas.drawLine(rx, ry, rx - sc * 0.12f, ry + sc * 0.25f, p.strokePaint)
                    }
                }
            }
            2 -> {
                p.strokePaint.color = Color.argb(75, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.5f
                canvas.drawLine(ax - sc * 2.2f, ay + sc * 0.96f, ax + sc * 2.2f, ay + sc * 0.96f, p.strokePaint)
                if (isRunning) {
                    p.strokePaint.color = s.accentColor
                    p.strokePaint.strokeWidth = (sc * 0.12f).coerceAtLeast(2.2f)
                    canvas.drawLine(ax + sc * 0.88f, ay + sc * 0.42f, ax + sc * 0.88f, ay + sc * 0.95f, p.strokePaint)
                    canvas.drawLine(ax + sc * 0.65f, ay + sc * 0.42f, ax + sc * 1.12f, ay + sc * 0.42f, p.strokePaint)
                } else {
                    // Pine tree silhouette & hiking trekking pole
                    p.fillPaint.color = Color.parseColor("#1E293B")
                    p.path.reset()
                    p.path.moveTo(ax - sc * 1.45f, ay - sc * 0.45f)
                    p.path.lineTo(ax - sc * 1.80f, ay + sc * 0.94f)
                    p.path.lineTo(ax - sc * 1.10f, ay + sc * 0.94f)
                    p.path.close()
                    canvas.drawPath(p.path, p.fillPaint)
                    p.strokePaint.color = s.accentColor
                    p.strokePaint.strokeWidth = (sc * 0.07f).coerceAtLeast(1.8f)
                    canvas.drawLine(ax + sc * 0.44f, ay - sc * 0.12f, ax + sc * 0.65f, ay + sc * 0.95f, p.strokePaint)
                }
            }
            else -> {
                // Lit Metropolitan Skyline Buildings with Glowing Windows
                p.fillPaint.color = Color.parseColor("#141923")
                p.rectF.set(ax - sc * 1.85f, ay - sc * 0.25f, ax - sc * 1.05f, ay + sc * 0.96f)
                canvas.drawRect(p.rectF, p.fillPaint)
                p.rectF2.set(ax + sc * 1.00f, ay - sc * 0.52f, ax + sc * 1.82f, ay + sc * 0.96f)
                canvas.drawRect(p.rectF2, p.fillPaint)
                p.fillPaint.color = Color.argb(145, 255, 224, 130)
                for (wy in 0..3) {
                    canvas.drawRect(ax - sc * 1.65f, ay - sc * 0.10f + wy * sc * 0.22f, ax - sc * 1.25f, ay - sc * 0.02f + wy * sc * 0.22f, p.fillPaint)
                    canvas.drawRect(ax + sc * 1.18f, ay - sc * 0.34f + wy * sc * 0.22f, ax + sc * 1.60f, ay - sc * 0.26f + wy * sc * 0.22f, p.fillPaint)
                }
            }
        }

        // Anatomically Sculpted Side-Profile Athlete with True Kinematics & Depth Shading
        val hipX = ax - sc * 0.08f
        val groundY = ay + sc * 0.96f
        val bounce = if (isRunning) abs(cos(phase)).toFloat() * sc * 0.16f else abs(sin(phase)).toFloat() * sc * 0.06f
        val hipY = ay + sc * 0.12f - bounce
        val shX = hipX + sc * (if (isRunning) 0.34f else 0.10f)
        val shY = hipY - sc * 0.62f

        val farLimbCol = Color.parseColor("#64748B")
        val nearLimbCol = Color.parseColor("#F1F5F9")
        val darkJacket = Color.rgb(
            (Color.red(s.accentColor) * 0.55f).toInt(),
            (Color.green(s.accentColor) * 0.55f).toInt(),
            (Color.blue(s.accentColor) * 0.55f).toInt()
        )

        // Dynamic cast shadow on ground shrinking when airborne
        val shadowW = sc * (if (isRunning) 0.68f else 0.55f) - bounce * 0.55f
        p.fillPaint.color = Color.argb(65, 255, 255, 255)
        p.rectF.set(ax - shadowW, groundY - sc * 0.03f, ax + shadowW, groundY + sc * 0.045f)
        canvas.drawOval(p.rectF, p.fillPaint)

        // Running speed wind wisps behind heel/back
        if (isRunning) {
            p.strokePaint.color = Color.argb(95, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
            p.strokePaint.strokeWidth = (sc * 0.04f).coerceAtLeast(1.2f)
            val streakShift = ((s.continuousSecond * 1.8f) % 1f) * sc * 0.5f
            canvas.drawLine(shX - sc * 0.65f - streakShift, shY + sc * 0.08f, shX - sc * 1.15f - streakShift, shY + sc * 0.08f, p.strokePaint)
            canvas.drawLine(hipX - sc * 0.55f - streakShift * 0.8f, hipY + sc * 0.15f, hipX - sc * 1.05f - streakShift * 0.8f, hipY + sc * 0.15f, p.strokePaint)
        }

        // Helper for kinematic side-profile leg gait (true knee lift & heel kick-up!)
        fun drawKinematicLeg(ph: Double, col: Int, shoeCol: Int) {
            val sThigh = sin(ph).toFloat()
            val cThigh = cos(ph).toFloat()
            val thighLen = sc * 0.44f
            val shinLen = sc * 0.44f
            val thighAng = Math.toRadians(90.0 - sThigh * (if (isRunning) 44.0 else 24.0))
            val kneeX = hipX + (thighLen * cos(thighAng)).toFloat()
            val kneeY = hipY + (thighLen * sin(thighAng)).toFloat()

            // Natural knee flexion lags thigh swing so back foot kicks upward cleanly when sprinting
            val kneeBend = if (isRunning) {
                (28.0 + (1.0 - sThigh) * 32.0 + maxOf(0.0f, -cThigh) * 28.0)
            } else {
                (10.0 + maxOf(0.0f, -sThigh) * 18.0)
            }
            val shinAng = thighAng + Math.toRadians(kneeBend)
            val ankleX = kneeX + (shinLen * cos(shinAng)).toFloat()
            val ankleY = (kneeY + (shinLen * sin(shinAng)).toFloat()).coerceAtMost(groundY - sc * 0.05f)

            p.fillPaint.color = col
            drawContouredLimb(canvas, hipX, hipY, kneeX, kneeY, ankleX, ankleY, sc * 0.108f, sc * 0.038f, p)

            // Articulated sneaker / walking shoe with angled sole + heel counter
            val footTilt = (sin(ph + 0.5).toFloat() * (if (isRunning) 26f else 14f))
            canvas.save()
            canvas.translate(ankleX, ankleY)
            canvas.rotate(footTilt)
            p.fillPaint.color = shoeCol
            p.path.reset()
            p.path.moveTo(-sc * 0.06f, -sc * 0.04f)
            p.path.lineTo(sc * 0.05f, -sc * 0.04f)
            p.path.quadTo(sc * 0.18f, sc * 0.01f, sc * 0.21f, sc * 0.05f)
            p.path.lineTo(-sc * 0.07f, sc * 0.055f)
            p.path.close()
            canvas.drawPath(p.path, p.fillPaint)
            // Crisp white sneaker sole highlight
            p.strokePaint.color = Color.WHITE
            p.strokePaint.strokeWidth = (sc * 0.025f).coerceAtLeast(1.1f)
            canvas.drawLine(-sc * 0.06f, sc * 0.055f, sc * 0.20f, sc * 0.050f, p.strokePaint)
            canvas.restore()
        }

        // Helper for kinematic bent arm swing (opposite phase to leg)
        fun drawKinematicArm(ph: Double, col: Int) {
            val sArm = sin(ph).toFloat()
            val upperLen = sc * 0.30f
            val foreLen = sc * 0.26f
            val upperAng = Math.toRadians(92.0 + sArm * (if (isRunning) 42.0 else 22.0))
            val elbowX = shX + (upperLen * cos(upperAng)).toFloat()
            val elbowY = shY + (upperLen * sin(upperAng)).toFloat()
            val bendDeg = if (isRunning) 78.0 else 22.0
            val foreAng = upperAng - Math.toRadians(bendDeg)
            val handX = elbowX + (foreLen * cos(foreAng)).toFloat()
            val handY = elbowY + (foreLen * sin(foreAng)).toFloat()
            p.fillPaint.color = col
            drawContouredLimb(canvas, shX, shY, elbowX, elbowY, handX, handY, sc * 0.070f, sc * 0.032f, p)
            canvas.drawCircle(handX, handY, sc * 0.042f, p.fillPaint)
        }

        // 1. Far Arm & Far Leg (drawn behind torso in darker depth-shaded slate tone)
        drawKinematicArm(phase + Math.PI, farLimbCol)
        drawKinematicLeg(phase + Math.PI, farLimbCol, farLimbCol)

        // 2. Sculpted Athletic Torso (arched shoulder/chest, cinched waist, jacket gradient)
        p.fillPaint.shader = LinearGradient(
            shX, shY - sc * 0.05f, hipX, hipY + sc * 0.05f,
            s.accentColor, darkJacket, Shader.TileMode.CLAMP
        )
        p.path.reset()
        p.path.moveTo(shX - sc * 0.14f, shY - sc * 0.04f)
        p.path.quadTo(shX + sc * 0.22f, shY + sc * 0.02f, shX + sc * 0.14f, shY + sc * 0.28f) // Chest curve
        p.path.lineTo(hipX + sc * 0.12f, hipY + sc * 0.05f)
        p.path.lineTo(hipX - sc * 0.13f, hipY + sc * 0.04f)
        p.path.quadTo(shX - sc * 0.22f, shY + sc * 0.26f, shX - sc * 0.14f, shY - sc * 0.04f) // Arched back
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)
        p.fillPaint.shader = null

        // Neck + Sculpted Head Profile (skull + jaw + cap visor / flowing ponytail!)
        val neckX = shX + sc * 0.06f
        val neckY = shY - sc * 0.10f
        p.fillPaint.color = nearLimbCol
        canvas.drawLine(shX, shY, neckX, neckY, p.strokePaint.apply { color = nearLimbCol; strokeWidth = sc * 0.10f })
        val headCx = neckX + sc * 0.06f
        val headCy = neckY - sc * 0.14f
        p.rectF.set(headCx - sc * 0.14f, headCy - sc * 0.16f, headCx + sc * 0.16f, headCy + sc * 0.15f)
        canvas.drawOval(p.rectF, p.fillPaint)
        // Sculpted cap visor or flying hair strand
        if (isRunning) {
            p.fillPaint.color = s.accentColor
            canvas.drawArc(headCx - sc * 0.16f, headCy - sc * 0.19f, headCx + sc * 0.17f, headCy + sc * 0.02f, 180f, 180f, true, p.fillPaint)
            canvas.drawLine(headCx + sc * 0.12f, headCy - sc * 0.08f, headCx + sc * 0.26f, headCy - sc * 0.05f, p.strokePaint.apply { color = s.accentColor; strokeWidth = (sc * 0.04f).coerceAtLeast(1.4f) })
        }

        // Domed Ribbed Umbrella for Rainy Walk
        if (!isRunning && artIdx == 1) {
            p.fillPaint.shader = LinearGradient(
                shX, shY - sc * 1.25f, shX, shY - sc * 0.35f,
                s.accentColor, Color.argb(185, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor)),
                Shader.TileMode.CLAMP
            )
            p.rectF.set(shX - sc * 0.72f, shY - sc * 1.25f, shX + sc * 0.92f, shY - sc * 0.32f)
            canvas.drawArc(p.rectF, 180f, 180f, true, p.fillPaint)
            p.fillPaint.shader = null
            p.strokePaint.color = nearLimbCol
            p.strokePaint.strokeWidth = 1.6f
            canvas.drawLine(shX + sc * 0.10f, shY - sc * 0.80f, shX + sc * 0.24f, shY + sc * 0.16f, p.strokePaint)
        }

        // 3. Foreground Near Leg & Near Arm (bright silhouette over torso)
        drawKinematicLeg(phase, nearLimbCol, s.accentColor)
        drawKinematicArm(phase, nearLimbCol)

        canvas.restore()
    }

    private fun drawContouredLimb(
        canvas: Canvas,
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        rStart: Float,
        rEnd: Float,
        p: ClockCanvasPrimitives
    ) {
        val rMid = (rStart + rEnd) * 0.58f
        val dx1 = x1 - x0
        val dy1 = y1 - y0
        val l1 = hypot(dx1.toDouble(), dy1.toDouble()).toFloat().coerceAtLeast(1f)
        val nx1 = -dy1 / l1
        val ny1 = dx1 / l1

        val dx2 = x2 - x1
        val dy2 = y2 - y1
        val l2 = hypot(dx2.toDouble(), dy2.toDouble()).toFloat().coerceAtLeast(1f)
        val nx2 = -dy2 / l2
        val ny2 = dx2 / l2

        p.path.reset()
        p.path.moveTo(x0 + nx1 * rStart, y0 + ny1 * rStart)
        p.path.lineTo(x1 + nx1 * rMid, y1 + ny1 * rMid)
        p.path.lineTo(x2 + nx2 * rEnd, y2 + ny2 * rEnd)
        p.path.lineTo(x2 - nx2 * rEnd, y2 - ny2 * rEnd)
        p.path.lineTo(x1 - nx1 * rMid, y1 - ny1 * rMid)
        p.path.lineTo(x0 - nx1 * rStart, y0 - ny1 * rStart)
        p.path.close()
        canvas.drawPath(p.path, p.fillPaint)
        canvas.drawCircle(x1, y1, rMid * 0.90f, p.fillPaint)
    }

    private fun drawVolumetricCloud(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        topColor: Int,
        bottomColor: Int,
        p: ClockCanvasPrimitives
    ) {
        p.fillPaint.shader = LinearGradient(
            cx, cy - r * 1.15f, cx, cy + r * 0.72f,
            topColor, bottomColor, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy - r * 0.12f, r, p.fillPaint)
        canvas.drawCircle(cx - r * 0.78f, cy + r * 0.18f, r * 0.72f, p.fillPaint)
        canvas.drawCircle(cx + r * 0.80f, cy + r * 0.16f, r * 0.75f, p.fillPaint)
        canvas.drawCircle(cx - r * 0.30f, cy - r * 0.42f, r * 0.64f, p.fillPaint)
        p.fillPaint.shader = null
    }
}
