package com.linkobrickz.app

import com.linkobrickz.app.recognition.Box
import com.linkobrickz.app.ui.cropBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Anzeige 200x400, Foto 100x100: doppelt so groß dargestellt, 100 Punkte Rand oben und unten.
class FrameScreenTest {
    private fun crop(startX: Float, startY: Float, endX: Float, endY: Float) =
        cropBox(startX, startY, endX, endY, 200, 400, 100, 100)

    @Test
    fun dragIsMappedToPhotoPixels() = assertEquals(Box(10, 10, 60, 60), crop(20f, 120f, 120f, 220f))

    @Test
    fun dragDirectionDoesNotMatter() = assertEquals(Box(10, 10, 60, 60), crop(120f, 220f, 20f, 120f))

    @Test
    fun dragBeyondThePhotoIsClipped() = assertEquals(Box(0, 0, 100, 100), crop(-50f, 0f, 500f, 500f))

    @Test
    fun aTapIsNoFrame() = assertNull(crop(50f, 150f, 52f, 152f))
}
