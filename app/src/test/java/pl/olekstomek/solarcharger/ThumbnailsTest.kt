package pl.olekstomek.solarcharger

import org.junit.Assert.assertEquals
import org.junit.Test

class ThumbnailsTest {

    @Test
    fun `large photo is decoded at a fraction of its size`() {
        // 1016 x 1988: halving twice leaves 254 px on the shorter side, still above 240.
        assertEquals(4, sampleSizeFor(width = 1016, height = 1988, minSidePx = 240))
    }

    @Test
    fun `shorter side never drops below the requested size`() {
        assertEquals(2, sampleSizeFor(width = 1440, height = 1070, minSidePx = 384))
    }

    @Test
    fun `small image is decoded whole`() {
        assertEquals(1, sampleSizeFor(width = 512, height = 512, minSidePx = 384))
    }
}
