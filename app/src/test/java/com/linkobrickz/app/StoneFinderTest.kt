package com.linkobrickz.app

import com.linkobrickz.app.recognition.Box
import com.linkobrickz.app.recognition.findStones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val W = 200
private const val H = 100
private val WHITE = 0xFFFFFFFF.toInt()
private val RED = 0xFFD01012.toInt()

class StoneFinderTest {
    private fun image(vararg stones: Box, background: (x: Int) -> Int = { WHITE }) =
        IntArray(W * H) { i ->
            val x = i % W
            val y = i / W
            if (stones.any { x >= it.left && x < it.right && y >= it.top && y < it.bottom }) RED
            else background(x)
        }

    private fun Box.contains(other: Box) =
        left <= other.left && top <= other.top && right >= other.right && bottom >= other.bottom

    @Test
    fun threeStonesWithMargin() {
        val stones = arrayOf(Box(10, 10, 50, 40), Box(70, 50, 100, 80), Box(130, 20, 190, 35))
        val found = findStones(image(*stones), W, H)
        assertEquals(3, found.size)
        stones.forEach { stone -> assertTrue(found.any { it.contains(stone) && it != stone }) }
    }

    @Test
    fun emptyBackground() = assertEquals(emptyList<Box>(), findStones(image(), W, H))

    @Test
    fun dustIsIgnored() =
        assertEquals(1, findStones(image(Box(10, 10, 50, 40), Box(150, 50, 153, 53)), W, H).size)

    @Test
    fun softShadowIsBackground() {
        val shaded = image(Box(10, 10, 50, 40)) { x ->
            val v = 250 - x / 5
            (0xFF shl 24) or (v shl 16) or (v shl 8) or v
        }
        assertEquals(1, findStones(shaded, W, H).size)
    }

    @Test
    fun overlappingPartsAreOneStone() {
        // Ein L und ein Stück in seiner Ecke: getrennte Flächen, aber überlappende Rechtecke.
        val parts = arrayOf(Box(10, 10, 20, 60), Box(10, 50, 60, 60), Box(30, 20, 55, 40))
        assertEquals(1, findStones(image(*parts), W, H).size)
    }

    @Test
    fun atMostTenLargestFirst() {
        val small = (0 until 11).map { Box(5 + it * 17, 5, 13 + it * 17, 13) }
        val big = Box(10, 40, 80, 90)
        val found = findStones(image(*(small + big).toTypedArray()), W, H)
        assertEquals(10, found.size)
        assertTrue(found.first().contains(big))
    }

    @Test
    fun busyBackgroundFindsNothing() {
        // Gestreifter Untergrund: Ausschneiden wäre geraten, also das ganze Foto verwenden.
        val striped = image(Box(10, 10, 50, 40)) { x -> if (x / 10 % 2 == 0) WHITE else 0xFF404040.toInt() }
        assertEquals(emptyList<Box>(), findStones(striped, W, H))
    }
}
