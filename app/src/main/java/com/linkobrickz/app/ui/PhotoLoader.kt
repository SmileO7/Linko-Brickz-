package com.linkobrickz.app.ui

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.net.Uri

private const val MAX_PHOTO_SIDE = 4096 // größer braucht niemand, kostet nur Speicher

/** Um welchen Faktor (1, 2, 4 …) das Foto beim Laden verkleinert wird. */
fun sampleSize(width: Int, height: Int): Int {
    var size = 1
    while (maxOf(width, height) / size > MAX_PHOTO_SIDE) size *= 2
    return size
}

/** Lädt das gewählte Foto aufrecht gedreht, oder `null`, wenn es sich nicht lesen lässt. */
fun loadPhoto(resolver: ContentResolver, uri: Uri): Bitmap? = try {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    options.inSampleSize = sampleSize(options.outWidth, options.outHeight)
    options.inJustDecodeBounds = false
    // Kameras speichern Hochkant-Fotos oft quer und merken sich die Drehung nur im EXIF.
    val degrees = resolver.openInputStream(uri)?.use {
        when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 0)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
    } ?: 0
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }?.rotated(degrees)
} catch (e: Exception) {
    null
}
