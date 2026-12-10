package pl.olekstomek.solarcharger

import androidx.annotation.DrawableRes

/**
 * What the fake battery shows for a given light level, measured in lux by the light sensor.
 */
enum class ChargingState(@param:DrawableRes val animationRes: Int) {
    FAST(R.drawable.animation_fast_charging),
    NORMAL(R.drawable.animation_normal_charging),
    NOT_CHARGING(R.drawable.animation_not_charging);

    companion object {
        const val FAST_CHARGING_MIN_LUX = 45f
        const val NORMAL_CHARGING_MIN_LUX = 20f

        fun fromLux(lux: Float): ChargingState = when {
            lux > FAST_CHARGING_MIN_LUX -> FAST
            lux > NORMAL_CHARGING_MIN_LUX -> NORMAL
            else -> NOT_CHARGING
        }
    }
}
