package com.monoclock.screensaver.engine

import android.graphics.Canvas
import android.graphics.Color

/**
 * 20 crisp Nothing-style 11x9 dot-matrix animal sprites with 2-frame idle animation.
 */
internal object DotMatrixAnimals {

    // 11 columns x 9 rows (bitmask 10..0)
    private val sprites: Array<IntArray> = arrayOf(
        // 0: Cat
        intArrayOf(0b01000000010, 0b01100000110, 0b01111111110, 0b01101110110, 0b01111111110, 0b00111011100, 0b00111111100, 0b00111111100, 0b00100100100),
        // 1: Fox
        intArrayOf(0b11000000011, 0b11100000111, 0b01111111110, 0b01101110110, 0b00111111100, 0b00011011000, 0b00001110000, 0b00111110000, 0b01110000000),
        // 2: Wolf
        intArrayOf(0b01000000100, 0b01100001100, 0b01111111100, 0b01101110111, 0b01111111111, 0b00111111100, 0b00111111000, 0b00100101000, 0b00100101000),
        // 3: Owl
        intArrayOf(0b01100000110, 0b00111111100, 0b01101110110, 0b01111011110, 0b01111111110, 0b01101110110, 0b01111111110, 0b00111111100, 0b00010001000),
        // 4: Deer
        intArrayOf(0b10100000101, 0b01100000110, 0b00011111000, 0b00010101000, 0b00011111000, 0b00111111100, 0b00111111100, 0b00100000100, 0b00100000100),
        // 5: Rabbit
        intArrayOf(0b00110001100, 0b00110001100, 0b00110001100, 0b00111111100, 0b00101110100, 0b00111011100, 0b00011111000, 0b00111111100, 0b00110001100),
        // 6: Panda
        intArrayOf(0b01100000110, 0b01111111110, 0b01101110110, 0b01101010110, 0b01111111110, 0b00111111100, 0b01111111110, 0b01101110110, 0b01100000110),
        // 7: Lion
        intArrayOf(0b00111111100, 0b01111111110, 0b11101110111, 0b11111011111, 0b11111111111, 0b01110001110, 0b00111111100, 0b00111111100, 0b00100000100),
        // 8: Bear
        intArrayOf(0b01100000110, 0b01111111110, 0b01101110110, 0b01111011110, 0b00111111100, 0b01111111110, 0b01111111110, 0b00111111100, 0b00110001100),
        // 9: Penguin
        intArrayOf(0b00011111000, 0b00110101100, 0b00111011100, 0b00111111100, 0b01110001110, 0b01110001110, 0b00110001100, 0b00011111000, 0b00110001100),
        // 10: Dolphin
        intArrayOf(0b00001100000, 0b00011110000, 0b00111111100, 0b01111011110, 0b11111111111, 0b10011111000, 0b00001110000, 0b00000100000, 0b00000000000),
        // 11: Turtle
        intArrayOf(0b00011111000, 0b00111111100, 0b01101110110, 0b11111111111, 0b01111111110, 0b00110001100, 0b00100000100, 0b00000000000, 0b00000000000),
        // 12: Butterfly
        intArrayOf(0b01100000110, 0b11110101111, 0b11111111111, 0b11110101111, 0b01111111110, 0b00110101100, 0b01110101110, 0b01100100110, 0b00000100000),
        // 13: Koala
        intArrayOf(0b11000000011, 0b11111111111, 0b11101010111, 0b01111011110, 0b00111011100, 0b00111111100, 0b00011111000, 0b00110001100, 0b00000000000),
        // 14: Tiger
        intArrayOf(0b01100000110, 0b01111111110, 0b10101110101, 0b01111011110, 0b10111111101, 0b00111111100, 0b00101110100, 0b00110001100, 0b00000000000),
        // 15: Hedgehog
        intArrayOf(0b00101010100, 0b01111111110, 0b11111111111, 0b11111101111, 0b01111111111, 0b00111111100, 0b00101010100, 0b00000000000, 0b00000000000),
        // 16: Frog
        intArrayOf(0b00110001100, 0b00101010100, 0b01111111110, 0b11111111111, 0b01111111110, 0b01100000110, 0b11000000011, 0b00000000000, 0b00000000000),
        // 17: Whale
        intArrayOf(0b00000101000, 0b00000010000, 0b00111110000, 0b01111111001, 0b11011111111, 0b11111111110, 0b01111111100, 0b00111111000, 0b00000000000),
        // 18: Squirrel
        intArrayOf(0b00000110000, 0b01100111000, 0b11100101100, 0b11000111110, 0b11101111100, 0b01111111000, 0b00111111000, 0b00011011000, 0b00000000000),
        // 19: Horse
        intArrayOf(0b00011000000, 0b00111100000, 0b01110111000, 0b01111111110, 0b00111111110, 0b00111111100, 0b00101010100, 0b00100000100, 0b00000000000)
    )

    fun drawSprite(
        canvas: Canvas,
        index: Int,
        cx: Float,
        cy: Float,
        dotStep: Float,
        dotRadius: Float,
        color: Int,
        accentColor: Int,
        altFrame: Boolean,
        p: ClockCanvasPrimitives
    ) {
        val rows = sprites[index.coerceIn(0, sprites.lastIndex)]
        val cols = 11
        val numRows = rows.size
        val startX = cx - ((cols - 1) * dotStep) * 0.5f
        val startY = cy - ((numRows - 1) * dotStep) * 0.5f

        for (r in 0 until numRows) {
            val mask = rows[r]
            // Subtle row animation on altFrame (ear/wing/tail wiggle)
            val yJitter = if (altFrame && (r == 0 || r == 8)) -dotStep * 0.18f else 0f
            val py = startY + r * dotStep + yJitter
            for (c in 0 until cols) {
                if ((mask and (1 shl (cols - 1 - c))) != 0) {
                    val px = startX + c * dotStep
                    // Highlight eye/nose dots with accentColor
                    p.fillPaint.color = if (r == 3 && (c == 3 || c == 7)) accentColor else color
                    canvas.drawCircle(px, py, dotRadius, p.fillPaint)
                }
            }
        }
    }
}
