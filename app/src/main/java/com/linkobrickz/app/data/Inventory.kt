package com.linkobrickz.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class BrickCategory(val label: String) {
    Bricks("Bricks"), Plates("Plates"), Slopes("Slopes"), Technic("Technic"), Special("Special")
}

/** Eine Teilevariante im Inventar: Form (Teilenummer) und Farbe bilden zusammen den Schlüssel. */
data class InventoryItem(
    val name: String,
    val colorName: String,
    val partNumber: String,
    val quantity: Int,
    val category: BrickCategory
) {
    val key: String get() = "$partNumber|$colorName"
}

/**
 * Inventar, bisher nur im Speicher (geht beim Schließen der App verloren).
 * TODO: dauerhaft speichern und mit dem Backend abgleichen.
 */
object InventoryRepository {
    private val _items = MutableStateFlow(
        listOf(
            InventoryItem("Brick 2x4", "Red", "3001", 240, BrickCategory.Bricks),
            InventoryItem("Slope 45 2x2", "Green", "3039", 89, BrickCategory.Slopes),
            InventoryItem("Plate 1x2", "Blue", "3023", 412, BrickCategory.Plates),
            InventoryItem("Technic Pin", "Grey", "32556", 310, BrickCategory.Technic),
            InventoryItem("Brick 1x1", "Yellow", "3005", 156, BrickCategory.Bricks),
            InventoryItem("Minifig Torso", "Custom", "973", 35, BrickCategory.Special)
        )
    )
    val items: StateFlow<List<InventoryItem>> = _items.asStateFlow()

    /** Fügt Teile hinzu. Gibt es die Variante schon, wird ihre Anzahl erhöht. */
    fun add(part: InventoryItem, amount: Int) {
        require(amount > 0) { "Menge muss größer als 0 sein" }
        _items.update { list ->
            val existing = list.firstOrNull { it.key == part.key }
            if (existing == null) list + part.copy(quantity = amount)
            else list.map { if (it.key == part.key) it.copy(quantity = it.quantity + amount) else it }
        }
    }
}
