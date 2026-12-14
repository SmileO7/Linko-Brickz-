package com.linkobrickz.app

import com.linkobrickz.app.data.BrickCategory
import com.linkobrickz.app.data.InventoryItem
import com.linkobrickz.app.data.InventoryState
import com.linkobrickz.app.data.inventoryItemFrom
import com.linkobrickz.app.data.inventoryStateFrom
import com.linkobrickz.app.data.mergedQuantity
import com.linkobrickz.app.data.toFirestore
import com.linkobrickz.app.data.totalText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class InventoryDataTest {
    private val brick = InventoryItem("Brick 2x4", "Red", "3001", 1, BrickCategory.Bricks)

    @Test
    fun roundTrip() =
        assertEquals(brick.copy(quantity = 5), inventoryItemFrom(brick.toFirestore(5)))

    @Test
    fun numbersFromFirestoreAreLong() =
        assertEquals(5, inventoryItemFrom(brick.toFirestore(1) + ("quantity" to 5L))?.quantity)

    @Test
    fun brokenDocumentsAreSkipped() {
        assertNull(inventoryItemFrom(null))
        assertNull(inventoryItemFrom(brick.toFirestore(1) - "name"))
        assertNull(inventoryItemFrom(brick.toFirestore(1) + ("category" to "Tiles")))
        assertNull(inventoryItemFrom(brick.toFirestore(1) + ("quantity" to 0L)))
    }

    @Test
    fun emptyCacheIsStillLoading() {
        assertEquals(InventoryState.Loading, inventoryStateFrom(emptyList(), fromCache = true))
        assertEquals(InventoryState.Ready(emptyList()), inventoryStateFrom(emptyList(), fromCache = false))
        assertEquals(InventoryState.Ready(listOf(brick)), inventoryStateFrom(listOf(brick), fromCache = true))
    }

    @Test
    fun quantitiesAdd() {
        assertEquals(3, mergedQuantity(null, 3))
        assertEquals(8, mergedQuantity(5L, 3))
        assertThrows(IllegalArgumentException::class.java) { mergedQuantity(5L, 0) }
    }

    @Test
    fun totalOnlyWhenReady() {
        assertEquals("–", InventoryState.Loading.totalText())
        assertEquals("3", InventoryState.Ready(listOf(brick.copy(quantity = 3))).totalText())
    }
}
