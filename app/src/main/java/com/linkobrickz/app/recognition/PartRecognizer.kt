package com.linkobrickz.app.recognition

import android.graphics.Bitmap

/** Erkennt einen Baustein auf einem Foto. Das Bild wird nur ausgewertet und nicht gespeichert. */
interface PartRecognizer {
    /** Beste Vorschläge zuerst, leer, wenn nichts erkannt wurde. Netz- und Dienstfehler werfen. */
    suspend fun recognize(image: Bitmap): List<Candidate>
}
