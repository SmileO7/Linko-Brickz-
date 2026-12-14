package com.linkobrickz.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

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

/** Inventar eines Kontos in Firestore unter `users/{uid}/inventory`. */
class InventoryRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private fun inventory(uid: String) = db.collection("users").document(uid).collection("inventory")

    fun observe(uid: String): Flow<InventoryState> = callbackFlow {
        val registration = inventory(uid).addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            trySend(
                if (error != null || snapshot == null) InventoryState.Error
                else inventoryStateFrom(
                    snapshot.documents.mapNotNull { inventoryItemFrom(it.data) },
                    snapshot.metadata.isFromCache
                )
            )
        }
        awaitClose { registration.remove() }
    }

    /**
     * Fügt Teile hinzu. Gibt es die Variante schon, wird ihre Anzahl erhöht. Als Transaktion,
     * damit es ohne Netz fehlschlägt, statt auf die Verbindung zu warten.
     */
    suspend fun add(uid: String, part: InventoryItem, amount: Int) {
        val document = inventory(uid).document(part.key)
        db.runTransaction<Unit> { transaction ->
            val existing = transaction.get(document).getLong("quantity")
            transaction.set(document, part.toFirestore(mergedQuantity(existing, amount)))
            Unit
        }.await()
    }

    /**
     * Löscht eine Variante samt aller Stück. Bewusst ohne `await`: Ohne Netz verschwindet sie
     * sofort lokal und wird später an den Server nachgereicht.
     */
    fun remove(uid: String, part: InventoryItem) {
        inventory(uid).document(part.key).delete()
    }
}
