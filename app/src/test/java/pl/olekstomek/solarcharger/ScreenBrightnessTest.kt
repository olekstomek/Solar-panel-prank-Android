package pl.olekstomek.solarcharger

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenBrightnessTest {

    @Test
    fun `dark room keeps the screen dim but visible`() {
        assertEquals(ScreenBrightness.MIN_BRIGHTNESS, ScreenBrightness.fromLux(0f), DELTA)
        assertEquals(ScreenBrightness.MIN_BRIGHTNESS, ScreenBrightness.fromLux(-5f), DELTA)
    }

    @Test
    fun `brightness grows with light`() {
        assertEquals(0.5f, ScreenBrightness.fromLux(127.5f), DELTA)
    }

    @Test
    fun `strong light gives full brightness`() {
        assertEquals(1f, ScreenBrightness.fromLux(255f), DELTA)
        assertEquals(1f, ScreenBrightness.fromLux(10_000f), DELTA)
    }

    private companion object {
        const val DELTA = 0.0001f
    }
}
