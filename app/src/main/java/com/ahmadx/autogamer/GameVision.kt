package com.ahmadx.autogamer

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Vision core calibrated for the Bubble Shooter layout in the supplied recording.
 * Coordinates are normalized so it can adapt to different screen resolutions.
 */
object GameVision {
    data class Bubble(val x: Float, val y: Float, val color: Int, val radius: Float)
    data class Shot(val targetX: Float, val targetY: Float, val score: Float, val color: Int)

    private val palette = listOf(
        Color.rgb(239, 42, 155), // pink
        Color.rgb(0, 190, 220),  // cyan
        Color.rgb(35, 105, 238), // blue
        Color.rgb(145, 35, 220)  // purple
    )

    /** Samples the known playfield and groups pixels into the four observed bubble colors. */
    fun detectBubbles(bitmap: Bitmap): List<Bubble> {
        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()
        val left = (w * .12f).roundToInt()
        val right = (w * .88f).roundToInt()
        val top = (h * .055f).roundToInt()
        val bottom = (h * .34f).roundToInt()
        val stepX = w * .073f
        val stepY = stepX * .86f
        val radius = stepX * .34f
        val found = ArrayList<Bubble>()
        var row = 0
        var y = top.toFloat() + radius
        while (y < bottom && row < 12) {
            var x = left.toFloat() + radius + if (row % 2 == 1) stepX / 2f else 0f
            while (x < right && found.size < 180) {
                val px = x.roundToInt().coerceIn(0, bitmap.width - 1)
                val py = y.roundToInt().coerceIn(0, bitmap.height - 1)
                val sampled = sampleDominantColor(bitmap, px, py, radius * .48f)
                if (sampled != null) found.add(Bubble(x / w, y / h, sampled, radius / w))
                x += stepX
            }
            y += stepY
            row++
        }
        return found
    }

    /** Selects the color with the largest nearby group, then aims at its lowest exposed bubble. */
    fun chooseShot(bubbles: List<Bubble>, currentColor: Int, shooterX: Float = .5f, shooterY: Float = .64f): Shot? {
        if (bubbles.isEmpty()) return null
        val same = bubbles.filter { colorDistance(it.color, currentColor) < 95 }
        val candidates = if (same.isNotEmpty()) same else bubbles
        val target = candidates.maxByOrNull { bubble ->
            val neighbors = bubbles.count { other ->
                other !== bubble && colorDistance(other.color, bubble.color) < 95 &&
                    hypot((other.x - bubble.x) * 10f, (other.y - bubble.y) * 10f) < 1.65f
            }
            neighbors * 3f + bubble.y * 2f - abs(bubble.x - shooterX) * .3f
        } ?: return null
        val dx = target.x - shooterX
        val dy = target.y - shooterY
        if (dy >= -.04f) return null
        return Shot(target.x, target.y, (candidates.size.toFloat() / bubbles.size), currentColor)
    }

    private fun sampleDominantColor(bitmap: Bitmap, cx: Int, cy: Int, radius: Float): Int? {
        val r = radius.roundToInt().coerceAtLeast(2)
        val counts = IntArray(palette.size)
        for (dy in -r..r step 2) for (dx in -r..r step 2) {
            if (dx * dx + dy * dy > r * r) continue
            val color = bitmap.getPixel((cx + dx).coerceIn(0, bitmap.width - 1), (cy + dy).coerceIn(0, bitmap.height - 1))
            val nearest = palette.indices.minByOrNull { colorDistance(color, palette[it]) } ?: continue
            if (colorDistance(color, palette[nearest]) < 115) counts[nearest]++
        }
        val best = counts.indices.maxByOrNull { counts[it] } ?: return null
        return if (counts[best] >= 3) palette[best] else null
    }

    private fun colorDistance(a: Int, b: Int): Int =
        abs(Color.red(a) - Color.red(b)) + abs(Color.green(a) - Color.green(b)) + abs(Color.blue(a) - Color.blue(b))
}
