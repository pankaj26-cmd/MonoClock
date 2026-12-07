package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color
import com.monoclock.screensaver.data.ClockSettings

/**
 * Pure AMOLED Canvas clock face renderer shared identically across:
 * - Android System Screen Saver (DreamService)
 * - Live Wallpaper Service (WallpaperService)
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
        applyBrightnessDim: Boolean = false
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

        val drawn = CosmosPlanetaryRenderers.draw(faceId, canvas, state, primitives) ||
            CosmosPlanetaryRenderers2.draw(faceId, canvas, state, primitives) ||
            DotAndDigitalRenderers.draw(faceId, canvas, state, primitives) ||
            AnalogRenderers.draw(faceId, canvas, state, primitives) ||
            TypographyAndCosmicRenderers.draw(faceId, canvas, state, primitives)

        if (!drawn) {
            DotAndDigitalRenderers.draw("nothing_dot_stacked", canvas, state, primitives)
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
