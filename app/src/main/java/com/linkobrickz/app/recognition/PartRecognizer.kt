package com.linkobrickz.app.recognition

import android.graphics.Bitmap
import com.linkobrickz.app.data.BrickCategory
import com.linkobrickz.app.data.InventoryItem

/** Ergebnis der Erkennung: ein Baustein mit Name, Farbe und Teilenummer (Menge ist 1). */
typealias RecognizedPart = InventoryItem

/**
 * Erkennt einen Baustein auf einem Foto. Das Bild wird nur ausgewertet und nicht gespeichert.
 * Die echte Erkennung (auf dem Handy oder im Backend) ist noch offen.
 */
interface PartRecognizer {
    /** Liefert null, wenn nichts erkannt wurde. */
    suspend fun recognize(image: Bitmap): RecognizedPart?
}

/** Platzhalter: liefert reihum feste Beispielteile, ohne das Bild auszuwerten. */
class FakePartRecognizer : PartRecognizer {
    private var next = 0
    private val samples = listOf(
        InventoryItem("Brick 2x4", "Red", "3001", 1, BrickCategory.Bricks),
        InventoryItem("Plate 2x4", "Yellow", "3020", 1, BrickCategory.Plates),
        InventoryItem("Technic Pin", "Grey", "32556", 1, BrickCategory.Technic)
    )

    override suspend fun recognize(image: Bitmap): RecognizedPart? {
        kotlinx.coroutines.delay(600) // simuliert die Auswertung
        return samples[next++ % samples.size]
    }
}
