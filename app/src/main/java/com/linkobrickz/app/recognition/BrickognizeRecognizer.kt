package com.linkobrickz.app.recognition

import android.graphics.Bitmap
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Ohne `min_similarity_items` filtert der Dienst alles unter 50 % weg, das wäre fast immer leer.
private const val ENDPOINT =
    "https://api.brickognize.com/predict/parts/?predict_color=true&min_similarity_items=0.2"
private const val BOUNDARY = "linkobrickz-scan"
private const val MAX_SIDE = 1024
private const val TIMEOUT_MS = 15_000

/** Schickt das Foto an Brickognize. Es wird nur im Arbeitsspeicher gehalten. */
class BrickognizeRecognizer : PartRecognizer {
    override suspend fun recognize(image: Bitmap): List<Candidate> = withContext(Dispatchers.IO) {
        val connection = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$BOUNDARY")
            connection.outputStream.use { out ->
                out.write(
                    ("--$BOUNDARY\r\n" +
                        "Content-Disposition: form-data; name=\"query_image\"; filename=\"scan.jpg\"\r\n" +
                        "Content-Type: image/jpeg\r\n\r\n").toByteArray()
                )
                image.scaledDown().compress(Bitmap.CompressFormat.JPEG, 85, out)
                out.write("\r\n--$BOUNDARY--\r\n".toByteArray())
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("Brickognize antwortet mit ${connection.responseCode}")
            }
            parseCandidates(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    private fun Bitmap.scaledDown(): Bitmap {
        val factor = MAX_SIDE.toFloat() / maxOf(width, height)
        if (factor >= 1f) return this
        return Bitmap.createScaledBitmap(this, (width * factor).toInt(), (height * factor).toInt(), true)
    }
}
