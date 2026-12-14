package com.linkobrickz.app.recognition

import com.linkobrickz.app.data.BrickCategory
import com.linkobrickz.app.data.InventoryItem
import org.json.JSONArray
import org.json.JSONObject

/** Ein Vorschlag der Erkennung mit seiner Sicherheit (0 bis 1). */
data class Candidate(val part: InventoryItem, val score: Double)

private const val UNKNOWN_COLOR = "Unbekannt"
private const val MAX_CANDIDATES = 3

/** Ordnet eine Brickognize-Kategorie wie „Technic, Pin“ einer Kategorie der App zu. */
fun categoryFor(name: String?): BrickCategory = when {
    name == null -> BrickCategory.Special
    name.startsWith("Brick") -> BrickCategory.Bricks
    name.startsWith("Plate") -> BrickCategory.Plates
    name.startsWith("Slope") -> BrickCategory.Slopes
    name.startsWith("Technic") -> BrickCategory.Technic
    else -> BrickCategory.Special
}

/** Liest die Antwort von `/predict/parts/`. Wirft, wenn sie unbrauchbar ist. */
fun parseCandidates(json: String): List<Candidate> {
    val root = JSONObject(json)
    val color = root.optJSONArray("colors").objects()
        .maxByOrNull { it.optDouble("score", 0.0) }
        ?.optString("name").orEmpty()
        .ifBlank { UNKNOWN_COLOR }
        .withoutSlash()

    return root.getJSONArray("items").objects()
        .mapNotNull { item ->
            val id = item.optString("id").ifBlank { return@mapNotNull null }
            val name = item.optString("name").ifBlank { return@mapNotNull null }
            val part = InventoryItem(
                name, color, id.withoutSlash(), 1,
                categoryFor(item.optString("category").ifBlank { null })
            )
            Candidate(part, item.optDouble("score", 0.0))
        }
        .sortedByDescending { it.score }
        .take(MAX_CANDIDATES)
}

private fun JSONArray?.objects(): List<JSONObject> =
    if (this == null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }

/** „/“ ist in einer Firestore-Dokument-ID nicht erlaubt. */
private fun String.withoutSlash() = replace('/', '-')
