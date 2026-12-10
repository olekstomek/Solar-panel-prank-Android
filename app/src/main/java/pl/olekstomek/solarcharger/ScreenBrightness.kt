package pl.olekstomek.solarcharger

/**
 * Maps ambient light to the brightness of the app's window: the brighter the room,
 * the brighter the screen.
 *
 * The result is a value for [android.view.WindowManager.LayoutParams.screenBrightness]
 * (0.0 to 1.0). It only affects this app's window, so the user's system brightness
 * settings stay untouched and no special permission is needed.
 */
object ScreenBrightness {
    /** Light level, in lux, at and above which the screen is at full brightness. */
    const val FULL_BRIGHTNESS_LUX = 255f

    /** Never go fully dark, so the user can still see the screen in a dark room. */
    const val MIN_BRIGHTNESS = 0.05f

    fun fromLux(lux: Float): Float = (lux / FULL_BRIGHTNESS_LUX).coerceIn(MIN_BRIGHTNESS, 1f)
}
