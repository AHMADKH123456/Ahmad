package com.ahmadx.autogamer

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

object GameVision {
    data class Bubble(val x: Float, val y: Float, val color: Int, val radius: Float)
    data class Shot(val x: Float, val y: Float, val confidence: Float)

    private val palette = listOf(
        Color.rgb(239, 42, 155), Color.rgb(0, 190, 220),
        Color.rgb(35, 105, 238), Color.rgb(145, 35, 220)
    )

    fun detectBubbles(bitmap: Bitmap): List<Bubble> {
        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()
        val stepX = w * .073f
        val stepY = stepX * .86f
        val radius = stepX * .34f
        val found = ArrayList<Bubble>()
        var row = 0
        var y = h * .055f + radius
        while (y < h * .34f && row < 12) {
            var x = w * .12f + radius + if (row % 2 == 1) stepX / 2f else 0f
            while (x < w * .88f && found.size < 180) {
                val color = dominantColor(bitmap, x.roundToInt(), y.roundToInt(), radius * .48f)
                if (color != null) found.add(Bubble(x / w, y / h, color, radius / w))
                x += stepX
            }
            y += stepY
            row++
        }
        return found
    }

    fun detectShooterColor(bitmap: Bitmap): Int? {
        val x = (bitmap.width * .5f).roundToInt()
        val y = (bitmap.height * .875f).roundToInt()
        return dominantColor(bitmap, x, y, bitmap.width * .035f)
    }

    fun chooseShot(bubbles: List<Bubble>, currentColor: Int, shooterX: Float = .5f): Shot? {
        if (bubbles.isEmpty()) return null
        val same = bubbles.filter { distance(it.color, currentColor) < 100 }
        if (same.isEmpty()) return null
        val target = same.maxByOrNull { bubble ->
            val neighbors = same.count { other ->
                other !== bubble && hypot((other.x - bubble.x) * 10f, (other.y - bubble.y) * 10f) < 1.65f
            }
            neighbors * 3f + bubble.y * 2f - abs(bubble.x - shooterX) * .3f
        } ?: return null
        return Shot(target.x, target.y, same.size.toFloat() / bubbles.size.coerceAtLeast(1))
    }

    private fun dominantColor(bitmap: Bitmap, cx: Int, cy: Int, radius: Float): Int? {
        val r = radius.roundToInt().coerceAtLeast(2)
        val counts = IntArray(palette.size)
        for (dy in -r..r step 2) for (dx in -r..r step 2) {
            if (dx * dx + dy * dy > r * r) continue
            val c = bitmap.getPixel((cx + dx).coerceIn(0, bitmap.width - 1), (cy + dy).coerceIn(0, bitmap.height - 1))
            val idx = palette.indices.minByOrNull { distance(c, palette[it]) } ?: continue
            if (distance(c, palette[idx]) < 115) counts[idx]++
        }
        val best = counts.indices.maxByOrNull { counts[it] } ?: return null
        return if (counts[best] >= 3) palette[best] else null
    }

    private fun distance(a: Int, b: Int): Int =
        abs(Color.red(a) - Color.red(b)) + abs(Color.green(a) - Color.green(b)) + abs(Color.blue(a) - Color.blue(b))
}
