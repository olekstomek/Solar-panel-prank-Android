package pl.olekstomek.solarcharger

import android.content.Context
import androidx.core.content.edit

/** The user's choices from the settings dialog. */
data class Settings(
    val skipStartupWarning: Boolean = false,
    val manageBrightness: Boolean = false,
    val keepScreenOn: Boolean = false,
)

/**
 * Keeps [Settings] and the chosen [SolarPanelBackground] in SharedPreferences.
 */
class SettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var settings: Settings
        get() = Settings(
            skipStartupWarning = preferences.getBoolean(KEY_SKIP_STARTUP_WARNING, false),
            manageBrightness = preferences.getBoolean(KEY_MANAGE_BRIGHTNESS, false),
            keepScreenOn = preferences.getBoolean(KEY_KEEP_SCREEN_ON, false),
        )
        set(value) = preferences.edit {
            putBoolean(KEY_SKIP_STARTUP_WARNING, value.skipStartupWarning)
            putBoolean(KEY_MANAGE_BRIGHTNESS, value.manageBrightness)
            putBoolean(KEY_KEEP_SCREEN_ON, value.keepScreenOn)
        }

    var background: SolarPanelBackground
        get() = SolarPanelBackground.fromNameOrDefault(preferences.getString(KEY_BACKGROUND, null))
        set(value) = preferences.edit { putString(KEY_BACKGROUND, value.name) }

    private companion object {
        const val FILE_NAME = "settings"
        const val KEY_SKIP_STARTUP_WARNING = "skip_startup_warning"
        const val KEY_MANAGE_BRIGHTNESS = "manage_brightness"
        const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        const val KEY_BACKGROUND = "solar_panel_background"
    }
}
