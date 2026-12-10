package pl.olekstomek.solarcharger

import org.junit.Assert.assertEquals
import org.junit.Test

class ChargingStateTest {

    @Test
    fun `darkness does not charge`() {
        assertEquals(ChargingState.NOT_CHARGING, ChargingState.fromLux(0f))
        assertEquals(ChargingState.NOT_CHARGING, ChargingState.fromLux(20f))
    }

    @Test
    fun `room light charges normally`() {
        assertEquals(ChargingState.NORMAL, ChargingState.fromLux(20.1f))
        assertEquals(ChargingState.NORMAL, ChargingState.fromLux(45f))
    }

    @Test
    fun `bright light charges fast`() {
        assertEquals(ChargingState.FAST, ChargingState.fromLux(45.1f))
        assertEquals(ChargingState.FAST, ChargingState.fromLux(100_000f))
    }
}
