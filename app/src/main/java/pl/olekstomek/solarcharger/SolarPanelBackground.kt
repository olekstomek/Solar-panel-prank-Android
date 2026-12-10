package pl.olekstomek.solarcharger

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * The solar panel pictures the user can pick in the settings dialog.
 *
 * The [name] of each entry is what [SettingsStore] saves, so renaming an entry resets
 * the user's choice to [DEFAULT].
 */
enum class SolarPanelBackground(@param:DrawableRes val drawableRes: Int, @param:StringRes val labelRes: Int) {
    BLUE_CELLS(R.drawable.solar_panel_1, R.string.solar_panel_blue_cells),
    MONO_PHOTO(R.drawable.solar_panel_2, R.string.solar_panel_mono_photo),
    POLYCRYSTALLINE(R.drawable.solar_panel_3, R.string.solar_panel_polycrystalline),
    FULL_BLACK(R.drawable.solar_panel_full_black, R.string.solar_panel_full_black),
    HALF_CUT(R.drawable.solar_panel_half_cut, R.string.solar_panel_half_cut),
    THIN_FILM(R.drawable.solar_panel_thin_film, R.string.solar_panel_thin_film),
    SHINGLED(R.drawable.solar_panel_shingled, R.string.solar_panel_shingled);

    /** The next picture, wrapping around after the last one. */
    fun next(): SolarPanelBackground = entries[(ordinal + 1) % entries.size]

    companion object {
        val DEFAULT = BLUE_CELLS

        fun fromNameOrDefault(name: String?): SolarPanelBackground =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
