package pl.olekstomek.solarcharger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SolarPanelBackgroundTest {

    @Test
    fun `menu item maps to its background`() {
        assertEquals(
            SolarPanelBackground.PANEL_2,
            SolarPanelBackground.fromMenuItemId(R.id.change_background_to_solar_2),
        )
    }

    @Test
    fun `other menu items are not backgrounds`() {
        assertNull(SolarPanelBackground.fromMenuItemId(R.id.settings))
    }

    @Test
    fun `unknown stored name falls back to default`() {
        assertEquals(SolarPanelBackground.DEFAULT, SolarPanelBackground.fromNameOrDefault(null))
        assertEquals(SolarPanelBackground.DEFAULT, SolarPanelBackground.fromNameOrDefault("PANEL_99"))
        assertEquals(SolarPanelBackground.PANEL_3, SolarPanelBackground.fromNameOrDefault("PANEL_3"))
    }
}
