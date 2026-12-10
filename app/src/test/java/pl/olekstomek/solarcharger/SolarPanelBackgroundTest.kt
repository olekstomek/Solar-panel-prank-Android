package pl.olekstomek.solarcharger

import org.junit.Assert.assertEquals
import org.junit.Test

class SolarPanelBackgroundTest {

    @Test
    fun `unknown stored name falls back to default`() {
        assertEquals(SolarPanelBackground.DEFAULT, SolarPanelBackground.fromNameOrDefault(null))
        assertEquals(SolarPanelBackground.DEFAULT, SolarPanelBackground.fromNameOrDefault("PANEL_99"))
        assertEquals(SolarPanelBackground.THIN_FILM, SolarPanelBackground.fromNameOrDefault("THIN_FILM"))
    }

    @Test
    fun `next goes through every picture and wraps around`() {
        val visited = generateSequence(SolarPanelBackground.DEFAULT) { it.next() }
            .take(SolarPanelBackground.entries.size + 1)
            .toList()

        assertEquals(SolarPanelBackground.entries.toSet(), visited.dropLast(1).toSet())
        assertEquals(SolarPanelBackground.DEFAULT, visited.last())
    }

    @Test
    fun `every picture has its own drawable`() {
        val drawables = SolarPanelBackground.entries.map { it.drawableRes }
        assertEquals(drawables.size, drawables.toSet().size)
    }
}
