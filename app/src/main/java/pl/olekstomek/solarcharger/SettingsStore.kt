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
 *
 * The file name and keys are the same as in version 1.x, so users keep their settings
 * after the update.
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
        const val FILE_NAME = "sharedPreferences"
        // Legacy key name: it stores "don't show the warning", not "show the warning".
        const val KEY_SKIP_STARTUP_WARNING = "BOOLEAN_KEY_SHOW_ALERT"
        const val KEY_MANAGE_BRIGHTNESS = "BOOLEAN_KEY_BRIGHTNESS_MANAGE"
        const val KEY_KEEP_SCREEN_ON = "BOOLEAN_KEY_KEEP_SCREEN_ON"
        const val KEY_BACKGROUND = "SOLAR_PANEL_BACKGROUND"
    }
}
