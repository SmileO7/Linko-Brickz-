package com.linkobrickz.app.recognition

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Rechteck in Pixeln, `right` und `bottom` gehören nicht mehr dazu. */
data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val area: Int get() = (right - left) * (bottom - top)
}

private const val COLOR_DISTANCE = 60 // darunter zählt ein Pixel als Untergrund (auch weicher Schatten)
private const val PLAIN_BORDER = 0.8  // so viel vom Bildrand muss Untergrund sein
private const val MIN_AREA = 0.003    // Anteil am Bild, kleinere Flächen sind Staub
private const val MARGIN = 0.08       // Rand um jeden Stein, bezogen auf seine längere Seite
private const val MAX_STONES = 10

/**
 * Findet Steine auf einem hellen, einfarbigen Untergrund: Alles, was sich deutlich von der Farbe
 * am Bildrand abhebt, wird zu zusammenhängenden Flächen gruppiert. Größte zuerst.
 */
fun findStones(pixels: IntArray, width: Int, height: Int): List<Box> {
    val border = borderPixels(pixels, width, height)
    val background = medianColor(border)
    // Unruhiger Untergrund: Ausschneiden wäre geraten, der Aufrufer nimmt dann das ganze Foto.
    if (border.count { distance(it, background) <= COLOR_DISTANCE } < border.size * PLAIN_BORDER) {
        return emptyList()
    }
    val open = BooleanArray(pixels.size) { distance(pixels[it], background) > COLOR_DISTANCE }
    val stack = IntArray(pixels.size)
    val boxes = mutableListOf<Box>()

    for (start in pixels.indices) {
        if (!open[start]) continue
        open[start] = false
        stack[0] = start
        var size = 1
        var count = 0
        var left = width
        var top = height
        var right = 0
        var bottom = 0

        fun visit(i: Int) {
            if (open[i]) {
                open[i] = false
                stack[size++] = i
            }
        }

        while (size > 0) {
            val i = stack[--size]
            val x = i % width
            val y = i / width
            count++
            left = min(left, x)
            top = min(top, y)
            right = max(right, x + 1)
            bottom = max(bottom, y + 1)
            if (x > 0) visit(i - 1)
            if (x < width - 1) visit(i + 1)
            if (y > 0) visit(i - width)
            if (y < height - 1) visit(i + width)
        }
        if (count >= pixels.size * MIN_AREA) boxes += Box(left, top, right, bottom)
    }

    return merged(boxes)
        .sortedByDescending { it.area }
        .take(MAX_STONES)
        .map { it.withMargin(width, height) }
}

/** Überlappende Rechtecke gehören zum selben Stein (z. B. durch Glanzlichter zerteilt). */
private fun merged(boxes: List<Box>): List<Box> {
    val result = boxes.toMutableList()
    var i = 0
    while (i < result.size) {
        val a = result[i]
        val j = (i + 1 until result.size).firstOrNull {
            val b = result[it]
            a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom
        }
        if (j == null) {
            i++
        } else {
            val b = result.removeAt(j)
            result[i] = Box(
                min(a.left, b.left), min(a.top, b.top), max(a.right, b.right), max(a.bottom, b.bottom)
            )
            i = 0 // das größere Rechteck kann jetzt frühere berühren
        }
    }
    return result
}

private fun Box.withMargin(width: Int, height: Int): Box {
    val margin = (max(right - left, bottom - top) * MARGIN).toInt()
    return Box(
        max(0, left - margin), max(0, top - margin),
        min(width, right + margin), min(height, bottom + margin)
    )
}

private fun borderPixels(pixels: IntArray, width: Int, height: Int): List<Int> =
    (0 until width).flatMap { listOf(pixels[it], pixels[(height - 1) * width + it]) } +
        (0 until height).flatMap { listOf(pixels[it * width], pixels[it * width + width - 1]) }

/** Mittlerer Farbwert (Median je Kanal). */
private fun medianColor(colors: List<Int>): Int {
    fun median(shift: Int) = colors.map { it shr shift and 0xFF }.sorted()[colors.size / 2]
    return (median(16) shl 16) or (median(8) shl 8) or median(0)
}

private fun distance(a: Int, b: Int): Int = maxOf(
    abs((a shr 16 and 0xFF) - (b shr 16 and 0xFF)),
    abs((a shr 8 and 0xFF) - (b shr 8 and 0xFF)),
    abs((a and 0xFF) - (b and 0xFF))
)
