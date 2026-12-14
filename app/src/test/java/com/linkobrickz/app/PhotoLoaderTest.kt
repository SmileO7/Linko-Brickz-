package com.linkobrickz.app

import com.linkobrickz.app.ui.sampleSize
import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoLoaderTest {
    @Test
    fun sampleSizeKeepsLongSideUnder4096() {
        assertEquals(1, sampleSize(4000, 3000))
        assertEquals(1, sampleSize(4096, 100))
        assertEquals(2, sampleSize(8160, 6120))
        assertEquals(4, sampleSize(16320, 12240))
    }
}
