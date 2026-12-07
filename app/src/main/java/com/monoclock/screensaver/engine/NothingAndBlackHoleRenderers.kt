package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal object NothingAndBlackHoleRenderers {

    fun drawNothingUi(
        variant: Int,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val placement = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = placement.artCx
        val ay = placement.artCy
        val u = s.unit * placement.artScale

        when (artIdx) {
            0 -> {
                // Art 0: Authentic Nothing Phone Rear Glyph Interface + Inductive Coil
                val gw = u * 0.28f
                val gh = u * 0.34f
                p.rectF.set(ax - gw * 0.5f, ay - gh * 0.5f, ax + gw * 0.5f, ay + gh * 0.5f)
                p.fillPaint.color = Color.parseColor("#0D0F14")
                canvas.drawRoundRect(p.rectF, u * 0.045f, u * 0.045f, p.fillPaint)
                p.strokePaint.color = Color.argb(110, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.6f
                canvas.drawRoundRect(p.rectF, u * 0.045f, u * 0.045f, p.strokePaint)

                // Top-left Dual Camera Island pill
                p.rectF2.set(ax - gw * 0.35f, ay - gh * 0.39f, ax - gw * 0.06f, ay - gh * 0.14f)
                p.strokePaint.color = Color.argb(150, 255, 255, 255)
                canvas.drawRoundRect(p.rectF2, u * 0.025f, u * 0.025f, p.strokePaint)
                p.fillPaint.color = Color.parseColor("#181C26")
                canvas.drawCircle(p.rectF2.centerX(), p.rectF2.top + p.rectF2.height() * 0.28f, u * 0.015f, p.fillPaint)
                canvas.drawCircle(p.rectF2.centerX(), p.rectF2.bottom - p.rectF2.height() * 0.28f, u * 0.015f, p.fillPaint)

                // Center Glyph Coil Arc (sweeps with seconds)
                val secFrac = if (s.showSeconds) (s.continuousSecond / 60f) else (s.minute / 60f)
                p.strokePaint.color = Color.argb(50, 255, 255, 255)
                p.strokePaint.strokeWidth = (u * 0.014f).coerceAtLeast(2.2f)
                p.rectF2.set(ax - u * 0.072f, ay - u * 0.072f, ax + u * 0.072f, ay + u * 0.072f)
                canvas.drawArc(p.rectF2, -45f, 270f, false, p.strokePaint)
                p.strokePaint.color = Color.WHITE
                canvas.drawArc(p.rectF2, -45f, 270f * secFrac.coerceIn(0.05f, 1f), false, p.strokePaint)

                // Top-right Glyph diagonal strip + bottom charging Glyph bar
                p.strokePaint.color = s.accentColor
                p.strokePaint.strokeWidth = (u * 0.011f).coerceAtLeast(1.8f)
                canvas.drawLine(ax + gw * 0.14f, ay - gh * 0.36f, ax + gw * 0.30f, ay - gh * 0.20f, p.strokePaint)
                canvas.drawLine(ax, ay + gh * 0.30f, ax, ay + gh * 0.42f, p.strokePaint)
                p.fillPaint.color = Color.parseColor("#FF3B30")
                canvas.drawCircle(ax + gw * 0.32f, ay + gh * 0.36f, (u * 0.009f).coerceAtLeast(1.6f), p.fillPaint)
            }
            1 -> {
                // Art 1: Precision Mechanical Sub-Dial Bezel + Reserve Gauge
                val r = u * 0.165f
                p.fillPaint.color = Color.parseColor("#0D0F14")
                canvas.drawCircle(ax, ay, r, p.fillPaint)
                val totalDots = 30
                val lit = ((if (s.showSeconds) s.continuousSecond else s.minute.toFloat()) / 60f * totalDots).toInt()
                for (i in 0 until totalDots) {
                    val rad = Math.toRadians((i.toDouble() / totalDots) * 360.0 - 90.0)
                    p.fillPaint.color = if (i <= lit) s.accentColor else Color.argb(45, 255, 255, 255)
                    canvas.drawCircle(ax + (r * 0.85f * cos(rad)).toFloat(), ay + (r * 0.85f * sin(rad)).toFloat(), (u * 0.0085f).coerceAtLeast(1.6f), p.fillPaint)
                }
                val ang = Math.toRadians((if (s.showSeconds) s.continuousSecond.toDouble() else s.minute.toDouble()) * 6.0 - 90.0)
                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = (u * 0.008f).coerceAtLeast(1.6f)
                canvas.drawLine(ax, ay, ax + (r * 0.68f * cos(ang)).toFloat(), ay + (r * 0.68f * sin(ang)).toFloat(), p.strokePaint)
                p.fillPaint.color = s.accentColor
                canvas.drawCircle(ax, ay, (u * 0.018f).coerceAtLeast(2.6f), p.fillPaint)
            }
            2 -> {
                // Art 2: Nothing Ear Circular Acoustic Analyzer + Brushed Driver Ring
                val ringR = u * 0.175f
                p.strokePaint.color = Color.argb(75, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.6f
                canvas.drawCircle(ax, ay, ringR, p.strokePaint)
                p.strokePaint.color = Color.argb(120, Color.red(s.accentColor), Color.green(s.accentColor), Color.blue(s.accentColor))
                canvas.drawCircle(ax, ay, ringR * 1.12f, p.strokePaint)

                val cols = 11
                val step = u * 0.025f
                val startX = ax - ((cols - 1) * step) * 0.5f
                for (c in 0 until cols) {
                    val env = 1f - abs(c - 5) / 6f
                    val hFrac = 0.22f + 0.78f * env * abs(sin(s.continuousSecond * 2.5 + c * 0.7)).toFloat()
                    val bh = u * 0.16f * hFrac
                    p.fillPaint.color = if (c == 5) s.accentColor else Color.WHITE
                    p.rectF.set(startX + c * step - u * 0.006f, ay - bh * 0.5f, startX + c * step + u * 0.006f, ay + bh * 0.5f)
                    canvas.drawRoundRect(p.rectF, u * 0.006f, u * 0.006f, p.fillPaint)
                }
            }
            else -> {
                // Art 3: Hardware Matrix Logic Module with Corner Rivets & REC Badge
                val plateR = u * 0.155f
                p.rectF.set(ax - plateR, ay - plateR, ax + plateR, ay + plateR)
                p.fillPaint.color = Color.parseColor("#0D0F14")
                canvas.drawRoundRect(p.rectF, u * 0.032f, u * 0.032f, p.fillPaint)
                p.strokePaint.color = Color.argb(75, 255, 255, 255)
                p.strokePaint.strokeWidth = 1.4f
                canvas.drawRoundRect(p.rectF, u * 0.032f, u * 0.032f, p.strokePaint)

                // Corner industrial screws
                p.fillPaint.color = Color.argb(110, 255, 255, 255)
                val sp = plateR * 0.78f
                canvas.drawCircle(ax - sp, ay - sp, u * 0.008f, p.fillPaint)
                canvas.drawCircle(ax + sp, ay - sp, u * 0.008f, p.fillPaint)
                canvas.drawCircle(ax - sp, ay + sp, u * 0.008f, p.fillPaint)
                p.fillPaint.color = Color.parseColor("#FF3B30")
                canvas.drawCircle(ax + sp, ay + sp, u * 0.010f, p.fillPaint)

                val gridStep = u * 0.044f
                val startX = ax - 2f * gridStep
                val startY = ay - 2f * gridStep
                val bitVal = (s.second + s.minute * 60 + variant)
                for (r in 0..4) {
                    for (c in 0..4) {
                        val bitIdx = r * 5 + c
                        val on = ((bitVal shr (bitIdx % 16)) and 1) == 1
                        p.fillPaint.color = when {
                            r == 2 && c == 2 -> s.accentColor
                            on -> Color.WHITE
                            else -> Color.argb(36, 255, 255, 255)
                        }
                        canvas.drawCircle(startX + c * gridStep, startY + r * gridStep, (u * 0.010f).coerceAtLeast(1.8f), p.fillPaint)
                    }
                }
            }
        }
    }

    fun drawBlackHole(
        variant: Int,
        canvas: Canvas,
        s: ClockRenderState,
        p: ClockCanvasPrimitives
    ) {
        val artIdx = (variant / 5) % 4
        val layoutIdx = variant % 5
        val placement = ClockFrameComposer.drawClockAndGetArtPlacement(layoutIdx, variant, canvas, s, p)
        val ax = placement.artCx
        val ay = placement.artCy
        val u = s.unit * placement.artScale
        val r = u * 0.125f
        val spin = (s.continuousSecond * 10f) % 360f
        val pulse = 0.85f + 0.15f * sin(s.continuousSecond * 2.2).toFloat()

        val acR = Color.red(s.accentColor)
        val acG = Color.green(s.accentColor)
        val acB = Color.blue(s.accentColor)

        when (artIdx) {
            0 -> {
                // Art 0: Gargantua — Relativistic Gravitational Lensing + Doppler-Beamed Accretion Disk
                // 1. Deep outer gravitational nebula glow (brighter on approaching left side)
                p.fillPaint.shader = RadialGradient(
                    ax - r * 0.35f, ay, r * 2.75f,
                    intArrayOf(
                        Color.argb(140, 255, 235, 190),
                        Color.argb(120, acR, acG, acB),
                        Color.argb(40, 120, 30, 10),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0.28f, 0.48f, 0.72f, 1.0f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(ax, ay, r * 2.75f, p.fillPaint)
                p.fillPaint.shader = null

                // 2. Gravitationally-lensed upper & lower Einstein arches bending light over & under the shadow
                canvas.save()
                canvas.rotate(-14f, ax, ay)
                p.strokePaint.strokeCap = Paint.Cap.ROUND
                p.strokePaint.shader = SweepGradient(
                    ax, ay,
                    intArrayOf(
                        Color.argb(60, acR, acG, acB),
                        Color.argb(215, 255, 240, 200),
                        Color.argb(255, 255, 255, 255),
                        Color.argb(170, acR, acG, acB),
                        Color.argb(60, acR, acG, acB)
                    ),
                    null
                )
                p.strokePaint.strokeWidth = (r * 0.24f).coerceAtLeast(3f)
                p.rectF.set(ax - r * 1.24f, ay - r * 1.24f, ax + r * 1.24f, ay + r * 1.24f)
                canvas.drawArc(p.rectF, 175f, 190f, false, p.strokePaint)

                // Dimmer lower lensed arch
                p.strokePaint.strokeWidth = (r * 0.14f).coerceAtLeast(2f)
                p.rectF2.set(ax - r * 1.15f, ay - r * 1.15f, ax + r * 1.15f, ay + r * 1.15f)
                canvas.drawArc(p.rectF2, 5f, 170f, false, p.strokePaint)
                p.strokePaint.shader = null

                // 3. Back half of main horizontal relativistic disk
                p.strokePaint.shader = LinearGradient(
                    ax - r * 2.5f, ay, ax + r * 2.5f, ay,
                    intArrayOf(Color.WHITE, s.accentColor, Color.argb(80, 140, 35, 10)),
                    null,
                    Shader.TileMode.CLAMP
                )
                p.strokePaint.strokeWidth = (r * 0.28f).coerceAtLeast(3.5f)
                p.rectF.set(ax - r * 2.45f, ay - r * 0.42f, ax + r * 2.45f, ay + r * 0.42f)
                canvas.drawArc(p.rectF, 180f, 180f, false, p.strokePaint)
                p.strokePaint.shader = null
                canvas.restore()

                // 4. Pitch-Black Event Horizon Shadow + Razor-Thin White-Hot Photon Ring
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(ax, ay, r, p.fillPaint)
                p.strokePaint.color = Color.argb(235, 255, 248, 230)
                p.strokePaint.strokeWidth = (r * 0.045f).coerceAtLeast(1.4f)
                canvas.drawCircle(ax, ay, r * 1.01f, p.strokePaint)

                // 5. Front half of accretion plasma disk crossing in front of shadow
                canvas.save()
                canvas.rotate(-14f, ax, ay)
                for (band in 0..2) {
                    val scale = 1.0f - band * 0.10f
                    p.strokePaint.shader = LinearGradient(
                        ax - r * 2.4f, ay, ax + r * 2.4f, ay,
                        intArrayOf(Color.WHITE, s.accentColor, Color.argb(70, 120, 30, 10)),
                        null,
                        Shader.TileMode.CLAMP
                    )
                    p.strokePaint.strokeWidth = (r * (0.20f - band * 0.05f)).coerceAtLeast(1.6f)
                    p.rectF.set(ax - r * 2.45f * scale, ay - r * 0.40f * scale, ax + r * 2.45f * scale, ay + r * 0.40f * scale)
                    canvas.drawArc(p.rectF, 0f, 180f, false, p.strokePaint)
                }
                p.strokePaint.shader = null
                canvas.restore()
            }

            1 -> {
                // Art 1: M87* EHT Asymmetric Molten Plasma Donut Ring
                p.fillPaint.shader = RadialGradient(
                    ax, ay, r * 2.4f,
                    intArrayOf(
                        Color.BLACK,
                        Color.BLACK,
                        Color.argb(230, 255, 190, 90),
                        Color.argb(175, acR, acG, acB),
                        Color.argb(40, 110, 25, 5),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0.0f, 0.39f, 0.49f, 0.62f, 0.80f, 1.0f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(ax, ay, r * 2.4f * pulse, p.fillPaint)
                p.fillPaint.shader = null

                // Rotating bright crescent Doppler plasma knot
                canvas.save()
                canvas.rotate(spin, ax, ay)
                p.strokePaint.shader = SweepGradient(
                    ax, ay,
                    intArrayOf(
                        Color.argb(20, acR, acG, acB),
                        Color.argb(230, 255, 240, 180),
                        Color.WHITE,
                        Color.argb(110, acR, acG, acB),
                        Color.argb(20, acR, acG, acB)
                    ),
                    null
                )
                p.strokePaint.strokeWidth = (r * 0.42f).coerceAtLeast(4f)
                canvas.drawCircle(ax, ay, r * 1.24f, p.strokePaint)
                p.strokePaint.shader = null
                canvas.restore()

                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(ax, ay, r * 0.96f, p.fillPaint)
            }

            2 -> {
                // Art 2: Active Quasar with Relativistic Polar Jets & Ionized Accretion Disk
                val jetLen = r * 2.55f
                val jetTilt = Math.toRadians(-72.0)
                val jdx = (jetLen * cos(jetTilt)).toFloat()
                val jdy = (jetLen * sin(jetTilt)).toFloat()

                // Wide plasma cone aura + bright collimated jet beam
                p.strokePaint.shader = LinearGradient(
                    ax - jdx, ay - jdy, ax + jdx, ay + jdy,
                    intArrayOf(Color.TRANSPARENT, s.accentColor, Color.WHITE, s.accentColor, Color.TRANSPARENT),
                    null,
                    Shader.TileMode.CLAMP
                )
                p.strokePaint.strokeWidth = (r * 0.36f * pulse).coerceAtLeast(4f)
                p.strokePaint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(ax - jdx, ay - jdy, ax + jdx, ay + jdy, p.strokePaint)
                p.strokePaint.strokeWidth = (r * 0.12f).coerceAtLeast(2f)
                p.strokePaint.color = Color.WHITE
                p.strokePaint.shader = null
                canvas.drawLine(ax - jdx * 0.85f, ay - jdy * 0.85f, ax + jdx * 0.85f, ay + jdy * 0.85f, p.strokePaint)

                // Back accretion disk
                canvas.save()
                canvas.rotate(18f, ax, ay)
                p.strokePaint.color = s.accentColor
                p.strokePaint.strokeWidth = (r * 0.22f).coerceAtLeast(3f)
                p.rectF.set(ax - r * 2.2f, ay - r * 0.38f, ax + r * 2.2f, ay + r * 0.38f)
                canvas.drawArc(p.rectF, 180f, 180f, false, p.strokePaint)
                canvas.restore()

                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(ax, ay, r, p.fillPaint)
                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = 1.6f
                canvas.drawCircle(ax, ay, r, p.strokePaint)

                // Front accretion disk
                canvas.save()
                canvas.rotate(18f, ax, ay)
                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = (r * 0.18f).coerceAtLeast(2.4f)
                canvas.drawArc(p.rectF, 0f, 180f, false, p.strokePaint)
                canvas.restore()
            }

            else -> {
                // Art 3: Kerr Swirling Infalling Matter Vortex + Photon Ring
                for (arm in 0..2) {
                    p.path.reset()
                    val armOff = arm * (Math.PI * 2.0 / 3.0)
                    for (i in 0..32) {
                        val f = i / 32f
                        val sr = r * (1.02f + f * 1.35f)
                        val th = Math.toRadians(spin.toDouble()) + armOff - f * 3.8
                        val sx = ax + (sr * cos(th)).toFloat()
                        val sy = ay + (sr * sin(th)).toFloat()
                        if (i == 0) p.path.moveTo(sx, sy) else p.path.lineTo(sx, sy)
                    }
                    p.strokePaint.color = if (arm == 0) Color.argb(200, 255, 240, 200) else Color.argb(150, acR, acG, acB)
                    p.strokePaint.strokeWidth = (r * 0.09f).coerceAtLeast(1.5f)
                    canvas.drawPath(p.path, p.strokePaint)
                }
                p.fillPaint.color = Color.BLACK
                canvas.drawCircle(ax, ay, r, p.fillPaint)
                p.strokePaint.color = Color.WHITE
                p.strokePaint.strokeWidth = (r * 0.06f).coerceAtLeast(1.6f)
                canvas.drawCircle(ax, ay, r, p.strokePaint)
            }
        }
    }
}
