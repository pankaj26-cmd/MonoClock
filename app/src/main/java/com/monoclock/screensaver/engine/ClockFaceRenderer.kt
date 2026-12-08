package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import com.monoclock.screensaver.data.ClockCatalog
import com.monoclock.screensaver.data.ClockSettings
import com.monoclock.screensaver.service.NowPlayingState
import kotlin.math.abs

/**
 * Pure AMOLED Canvas clock face renderer shared identically across:
 * - Android System Screen Saver (DreamService)
 * - Live Wallpaper Service (WallpaperService)
 * - Always-On / StandBy Screensaver Activity
 * - In-app Live Gallery Cards & Fullscreen Preview
 */
class ClockFaceRenderer {

    private val state = ClockRenderState()
    private val primitives = ClockCanvasPrimitives()

    fun draw(
        canvas: Canvas,
        width: Float,
        height: Float,
        nowMillis: Long,
        batteryPercent: Int,
        isCharging: Boolean,
        settings: ClockSettings,
        faceId: String = settings.activeFaceId,
        isPreviewCard: Boolean = false,
        applyBrightnessDim: Boolean = false,
        motionX: Float = 0f,
        motionY: Float = 0f,
        motionTiltDeg: Float = 0f,
        nowPlaying: NowPlayingState? = null,
        weatherLabel: String? = null,
        alertUntilMillis: Long = 0L
    ) {
        // Pure #000000 AMOLED black background (turns OLED pixels completely off)
        canvas.drawColor(Color.BLACK)

        if (width <= 1f || height <= 1f) return

        state.update(
            nowMillis = nowMillis,
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            settings = settings,
            faceId = faceId,
            width = width,
            height = height,
            isPreviewCard = isPreviewCard
        )

        val hasMotion = abs(motionX) > 0.25f || abs(motionY) > 0.25f || abs(motionTiltDeg) > 0.05f
        if (hasMotion) {
            canvas.save()
            canvas.translate(motionX, motionY)
            canvas.rotate(motionTiltDeg, width * 0.5f, height * 0.5f)
            canvas.scale(0.86f, 0.86f, width * 0.5f, height * 0.5f)
        }

        val spec = ClockCatalog.findById(faceId)
        val variant = spec.variant
        val drawn = if (variant != null) {
            when (variant.themeId) {
                "nothing_ui" -> { NothingAndBlackHoleRenderers.drawNothingUi(variant.variantIndex, canvas, state, primitives); true }
                "black_hole" -> { NothingAndBlackHoleRenderers.drawBlackHole(variant.variantIndex, canvas, state, primitives); true }
                "rocket_escape" -> { RocketVsBlackHoleRenderer.drawRocketVsBlackHole(variant.variantIndex, canvas, state, primitives); true }
                "clouds" -> { NatureAndMotionRenderers.drawClouds(variant.variantIndex, canvas, state, primitives); true }
                "water" -> { NatureAndMotionRenderers.drawWater(variant.variantIndex, canvas, state, primitives); true }
                "wild_animal" -> { WildAnimalsRenderer.drawWildAnimal(variant.variantIndex, canvas, state, primitives); true }
                "sports" -> { NatureAndMotionRenderers.drawSports(variant.variantIndex, canvas, state, primitives); true }
                "running" -> { NatureAndMotionRenderers.drawRunnerOrWalker(true, variant.variantIndex, canvas, state, primitives); true }
                "walking" -> { NatureAndMotionRenderers.drawRunnerOrWalker(false, variant.variantIndex, canvas, state, primitives); true }
                "dot_animal" -> { CreatureAndDanceRenderers.drawDotAnimal(variant.variantIndex, canvas, state, primitives); true }
                "dragon" -> { CreatureAndDanceRenderers.drawDragon(variant.variantIndex, canvas, state, primitives); true }
                "godzilla" -> { DragonAndGodzillaRenderer.drawGodzilla(variant.variantIndex, canvas, state, primitives); true }
                "birds" -> { CreatureAndDanceRenderers.drawBirds(variant.variantIndex, canvas, state, primitives); true }
                "elephant" -> { CreatureAndDanceRenderers.drawElephant(variant.variantIndex, canvas, state, primitives); true }
                "girl_dancing" -> { CreatureAndDanceRenderers.drawGirlDancing(variant.variantIndex, canvas, state, primitives); true }
                else -> false
            }
        } else {
            CosmosPlanetaryRenderers.draw(faceId, canvas, state, primitives) ||
                CosmosPlanetaryRenderers2.draw(faceId, canvas, state, primitives) ||
                DotAndDigitalRenderers.draw(faceId, canvas, state, primitives) ||
                AnalogRenderers.draw(faceId, canvas, state, primitives) ||
                TypographyAndCosmicRenderers.draw(faceId, canvas, state, primitives)
        }

        if (!drawn) {
            DotAndDigitalRenderers.draw("nothing_dot_stacked", canvas, state, primitives)
        }

        if (hasMotion) {
            canvas.restore()
        }

        // Optional live AMOLED enhancements (hidden in miniature gallery cards for clean grid readability)
        if (!isPreviewCard) {
            EnhancementOverlays.drawWeatherPill(
                canvas = canvas,
                width = width,
                height = height,
                weatherLabel = weatherLabel,
                settings = settings,
                accentColor = state.accentColor,
                shiftX = state.shiftX,
                shiftY = state.shiftY
            )
            if (settings.showMusicPill) {
                EnhancementOverlays.drawNowPlayingPill(
                    canvas = canvas,
                    width = width,
                    height = height,
                    media = nowPlaying,
                    nowMillis = nowMillis,
                    shiftX = state.shiftX,
                    shiftY = state.shiftY
                )
            }
            EnhancementOverlays.drawWarpChargingBanner(
                canvas = canvas,
                width = width,
                height = height,
                batteryPercent = batteryPercent,
                isCharging = isCharging,
                settings = settings,
                faceId = faceId,
                shiftX = state.shiftX,
                shiftY = state.shiftY
            )
            EnhancementOverlays.drawEdgeGlow(
                canvas = canvas,
                width = width,
                height = height,
                nowMillis = nowMillis,
                isCharging = isCharging,
                alertUntilMillis = alertUntilMillis,
                settings = settings
            )
        }

        // Optional low-power dimming overlay for night/bedside screensaver use
        if (applyBrightnessDim && settings.screensaverBrightness < 0.99f) {
            val dimAlpha = ((1f - settings.screensaverBrightness) * 210f).toInt().coerceIn(0, 215)
            if (dimAlpha > 0) {
                canvas.drawColor(Color.argb(dimAlpha, 0, 0, 0))
            }
        }
    }
}
