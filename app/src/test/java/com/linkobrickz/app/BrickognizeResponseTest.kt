package com.linkobrickz.app

import com.linkobrickz.app.data.BrickCategory
import com.linkobrickz.app.recognition.Candidate
import com.linkobrickz.app.recognition.categoryFor
import com.linkobrickz.app.recognition.parseCandidates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BrickognizeResponseTest {
    private fun item(id: String, score: Double, category: String = "Brick") =
        """{"id":"$id","name":"N$id","category":"$category","score":$score,"type":"part"}"""

    private fun response(
        vararg items: String,
        colors: String = """[{"id":"5","name":"Red","score":0.9}]"""
    ) = """{"items":[${items.joinToString(",")}],"colors":$colors}"""

    @Test
    fun bestThreeSortedWithColor() {
        val result = parseCandidates(response(item("a", 0.5), item("b", 0.9), item("c", 0.7), item("d", 0.6)))
        assertEquals(listOf("b", "c", "d"), result.map { it.part.partNumber })
        assertEquals("Red", result[0].part.colorName)
        assertEquals(1, result[0].part.quantity)
        assertEquals(0.9, result[0].score, 0.0001)
    }

    @Test
    fun bestColorWins() {
        val colors = """[{"name":"Black","score":0.1},{"name":"Red","score":0.7}]"""
        assertEquals("Red", parseCandidates(response(item("a", 0.5), colors = colors))[0].part.colorName)
    }

    @Test
    fun categories() {
        assertEquals(BrickCategory.Bricks, categoryFor("Brick, Modified"))
        assertEquals(BrickCategory.Plates, categoryFor("Plate"))
        assertEquals(BrickCategory.Slopes, categoryFor("Slope, Curved"))
        assertEquals(BrickCategory.Technic, categoryFor("Technic, Pin"))
        assertEquals(BrickCategory.Special, categoryFor("Tile"))
        assertEquals(BrickCategory.Special, categoryFor(null))
    }

    @Test
    fun missingColorIsUnknown() =
        assertEquals("Unbekannt", parseCandidates(response(item("a", 0.5), colors = "[]"))[0].part.colorName)

    @Test
    fun slashIsNotAllowedInIds() =
        assertEquals("a-b", parseCandidates(response(item("a/b", 0.5)))[0].part.partNumber)

    @Test
    fun incompleteItemsAreSkipped() =
        assertEquals(1, parseCandidates(response("""{"score":0.9}""", item("a", 0.5))).size)

    @Test
    fun noItems() = assertEquals(emptyList<Candidate>(), parseCandidates(response()))

    @Test
    fun garbageThrows() {
        assertThrows(Exception::class.java) { parseCandidates("<html>502</html>") }
    }
}
