package com.linkobrickz.app.recognition

import android.graphics.Bitmap

private const val SEARCH_SIDE = 400 // zum Finden reicht ein kleines Bild

/** Schneidet jeden gefundenen Stein aus dem Foto in voller Auflösung aus. */
fun Bitmap.stoneCrops(): List<Bitmap> {
    val factor = minOf(1f, SEARCH_SIDE.toFloat() / maxOf(width, height))
    val small = Bitmap.createScaledBitmap(
        this, (width * factor).toInt(), (height * factor).toInt(), true
    )
    val pixels = IntArray(small.width * small.height)
    small.getPixels(pixels, 0, small.width, 0, 0, small.width, small.height)
    val scaleX = width.toFloat() / small.width
    val scaleY = height.toFloat() / small.height

    return findStones(pixels, small.width, small.height).map { box ->
        val left = (box.left * scaleX).toInt()
        val top = (box.top * scaleY).toInt()
        Bitmap.createBitmap(
            this, left, top,
            minOf(width, (box.right * scaleX).toInt()) - left,
            minOf(height, (box.bottom * scaleY).toInt()) - top
        )
    }
}
