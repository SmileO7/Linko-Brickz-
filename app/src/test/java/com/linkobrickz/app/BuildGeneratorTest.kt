package com.linkobrickz.app

import com.linkobrickz.app.data.BrickCategory
import com.linkobrickz.app.data.InventoryItem
import com.linkobrickz.app.data.Piece
import com.linkobrickz.app.data.Shape
import com.linkobrickz.app.data.buildPlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildGeneratorTest {
    private fun item(name: String, quantity: Int) =
        InventoryItem(name, "Red", name, quantity, BrickCategory.entries.first())

    private val mixed = listOf(
        item("Brick 2 x 4", 5), item("Brick 2 x 2", 4), item("Brick 1 x 2", 7),
        item("Brick 1 x 4", 6), item("Plate 2 x 2", 3), item("Plate 1 x 2", 5)
    )

    private fun Piece.overlaps(o: Piece) =
        x < o.x + o.width && o.x < x + width && y < o.y + o.depth && o.y < y + depth

    @Test
    fun onlyPlainBricksAndPlatesAreUsed() {
        val items = listOf(item("Brick 2 x 4 with Holes", 9), item("Slope 45 2 x 2", 9))
        Shape.entries.forEach { assertNull(buildPlan(it, items)) }
    }

    @Test
    fun towerStacksFullLayers() {
        val plan = buildPlan(Shape.Tower, listOf(item("Brick 2 x 4", 3)))!!
        assertEquals(3, plan.size)
        assertTrue(plan.all { it.single().label == "Brick 2 x 4" })
    }

    @Test
    fun towerTurnsSmallPartsFromLayerToLayer() {
        val plan = buildPlan(Shape.Tower, listOf(item("Brick 1 x 2", 4)))!!
        assertEquals(2, plan.size)
        assertEquals(2, plan[0][0].width)
        assertEquals(1, plan[1][0].width)
    }

    @Test
    fun wallJointsNeverSitOnEachOther() {
        val plan = buildPlan(Shape.Wall, listOf(item("Brick 1 x 4", 6), item("Brick 1 x 2", 4)))!!
        assertTrue(plan.size >= 2)
        fun joints(layer: List<Piece>) = layer.map { it.x }.filter { it > 0 }.toSet()
        plan.zipWithNext().forEach { (a, b) -> assertTrue(joints(a).intersect(joints(b)).isEmpty()) }
    }

    @Test
    fun pyramidGetsSmaller() {
        val plan = buildPlan(Shape.Pyramid, mixed)!!
        val widths = plan.map { layer -> layer.sumOf { it.width } }
        assertTrue(widths.size >= 2)
        widths.zipWithNext().forEach { (a, b) -> assertEquals(a - 2, b) }
    }

    @Test
    fun nothingFloatsAndOnlyOwnedPartsAreUsed() = Shape.entries.forEach { shape ->
        val plan = buildPlan(shape, mixed)!!
        plan.zipWithNext().forEach { (below, layer) ->
            assertTrue(layer.all { piece -> below.any { piece.overlaps(it) } })
        }
        assertTrue(plan.all { layer -> layer.map { it.plate }.distinct().size == 1 })
        plan.flatten().groupBy { it.label }.forEach { (label, used) ->
            assertTrue(used.size <= mixed.first { it.name == label }.quantity)
        }
    }

    @Test
    fun emptyInventoryGivesNoPlan() = Shape.entries.forEach { assertNull(buildPlan(it, emptyList())) }
}
