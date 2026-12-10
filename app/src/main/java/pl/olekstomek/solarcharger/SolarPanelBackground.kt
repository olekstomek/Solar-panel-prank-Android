package pl.olekstomek.solarcharger

import androidx.annotation.DrawableRes
import androidx.annotation.IdRes

/** The solar panel pictures the user can pick from the menu. */
enum class SolarPanelBackground(@param:IdRes val menuItemId: Int, @param:DrawableRes val drawableRes: Int) {
    PANEL_1(R.id.change_background_to_solar_1, R.drawable.solar_panel_1),
    PANEL_2(R.id.change_background_to_solar_2, R.drawable.solar_panel_2),
    PANEL_3(R.id.change_background_to_solar_3, R.drawable.solar_panel_3);

    companion object {
        val DEFAULT = PANEL_1

        fun fromMenuItemId(@IdRes id: Int): SolarPanelBackground? = entries.firstOrNull { it.menuItemId == id }

        fun fromNameOrDefault(name: String?): SolarPanelBackground =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
