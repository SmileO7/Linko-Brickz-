package com.linkobrickz.app.data

/** Stand des Inventars, wie ihn die Bildschirme anzeigen. */
sealed interface InventoryState {
    data object Loading : InventoryState
    data object Error : InventoryState
    data class Ready(val items: List<InventoryItem>) : InventoryState
}

/** Gesamtzahl der Steine; „–“, solange sie nicht bekannt ist. */
fun InventoryState.totalText(): String =
    if (this is InventoryState.Ready) "%,d".format(items.sumOf { it.quantity }) else "–"

fun InventoryItem.toFirestore(quantity: Int): Map<String, Any> = mapOf(
    "name" to name,
    "colorName" to colorName,
    "partNumber" to partNumber,
    "quantity" to quantity,
    "category" to category.name
)

/** Liefert null für unvollständige oder ungültige Einträge, damit sie übersprungen werden. */
fun inventoryItemFrom(data: Map<String, Any?>?): InventoryItem? {
    val name = data?.get("name") as? String ?: return null
    val colorName = data["colorName"] as? String ?: return null
    val partNumber = data["partNumber"] as? String ?: return null
    val quantity = (data["quantity"] as? Number)?.toInt()?.takeIf { it > 0 } ?: return null
    val category = BrickCategory.entries.firstOrNull { it.name == data["category"] } ?: return null
    return InventoryItem(name, colorName, partNumber, quantity, category)
}

/** Ein leerer Zwischenspeicher heißt noch nicht „leeres Inventar“: Der Server hat nicht geantwortet. */
fun inventoryStateFrom(items: List<InventoryItem>, fromCache: Boolean): InventoryState =
    if (items.isEmpty() && fromCache) InventoryState.Loading else InventoryState.Ready(items)

fun mergedQuantity(existing: Long?, amount: Int): Int {
    require(amount > 0) { "Menge muss größer als 0 sein" }
    return (existing ?: 0L).toInt() + amount
}
