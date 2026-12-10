package pl.olekstomek.solarcharger

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.drawable.AnimationDrawable
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Bundle
import android.util.TypedValue
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updateLayoutParams
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import pl.olekstomek.solarcharger.databinding.ActivityFullscreenBinding
import pl.olekstomek.solarcharger.databinding.DialogSettingsBinding

class FullscreenActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityFullscreenBinding
    private lateinit var settingsStore: SettingsStore
    private lateinit var settings: Settings
    private lateinit var sensorManager: SensorManager
    private var lightSensor: Sensor? = null

    private var chargingState: ChargingState? = null
    private var batteryRotation = 0f
    private var systemBarsVisible = true

    private val insetsController: WindowInsetsControllerCompat by lazy {
        WindowCompat.getInsetsController(window, window.decorView)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityFullscreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        settingsStore = SettingsStore(this)
        settings = settingsStore.settings
        sensorManager = requireNotNull(getSystemService<SensorManager>())
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        keepBatteryClearOfSystemBars()

        binding.solarPanel.setImageResource(settingsStore.background.drawableRes)
        binding.solarPanel.setOnClickListener { toggleSystemBars() }

        batteryRotation = savedInstanceState?.getFloat(STATE_BATTERY_ROTATION) ?: 0f
        binding.batteryAnimation.rotation = batteryRotation
        binding.batteryAnimation.setOnClickListener { rotateBattery() }
        showChargingState(ChargingState.NOT_CHARGING)

        applySettings(settings)
        hideSystemBars()

        if (savedInstanceState == null) {
            showBatteryLevel()
            if (lightSensor == null) {
                toast(R.string.no_light_sensor, Toast.LENGTH_LONG)
            }
            if (!settings.skipStartupWarning) {
                showSettingsDialog()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lightSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putFloat(STATE_BATTERY_ROTATION, batteryRotation)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val lux = event.values[0]
        showChargingState(ChargingState.fromLux(lux))
        if (settings.manageBrightness) {
            setWindowBrightness(ScreenBrightness.fromLux(lux))
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        SolarPanelBackground.fromMenuItemId(item.itemId)?.let { background ->
            settingsStore.background = background
            binding.solarPanel.setImageResource(background.drawableRes)
            return true
        }
        return when (item.itemId) {
            R.id.settings -> {
                showSettingsDialog()
                true
            }
            R.id.action_open_github -> {
                openLink(R.string.link_to_GitHub)
                true
            }
            R.id.action_issues -> {
                openLink(R.string.link_to_issues)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * Swaps the battery animation only when the state really changes. The sensor reports
     * many times a second, and restarting the animation on every reading would freeze it
     * on its first frame.
     */
    private fun showChargingState(state: ChargingState) {
        if (state == chargingState) return
        chargingState = state
        binding.batteryAnimation.setImageResource(state.animationRes)
        (binding.batteryAnimation.drawable as? AnimationDrawable)?.start()
    }

    private fun applySettings(settings: Settings) {
        this.settings = settings
        binding.root.keepScreenOn = settings.keepScreenOn
        if (!settings.manageBrightness) {
            setWindowBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
        }
    }

    private fun setWindowBrightness(brightness: Float) {
        if (window.attributes.screenBrightness == brightness) return
        window.attributes = window.attributes.apply { screenBrightness = brightness }
    }

    private fun showSettingsDialog() {
        val dialogBinding = DialogSettingsBinding.inflate(layoutInflater).apply {
            skipStartupWarning.isChecked = settings.skipStartupWarning
            manageBrightness.isChecked = settings.manageBrightness
            keepScreenOn.isChecked = settings.keepScreenOn
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_message_on_start)
            .setMessage(R.string.message_on_start)
            .setIcon(R.drawable.ic_baseline_wb_sunny_24)
            .setView(dialogBinding.root)
            .setCancelable(false)
            .setPositiveButton(R.string.confirm_and_save) { _, _ ->
                val newSettings = Settings(
                    skipStartupWarning = dialogBinding.skipStartupWarning.isChecked,
                    manageBrightness = dialogBinding.manageBrightness.isChecked,
                    keepScreenOn = dialogBinding.keepScreenOn.isChecked,
                )
                settingsStore.settings = newSettings
                applySettings(newSettings)
                toast(R.string.saved)
            }
            .setNegativeButton(R.string.cancel) { _, _ -> toast(R.string.canceled) }
            .show()
    }

    private fun showBatteryLevel() {
        val batteryLevel = getSystemService<BatteryManager>()
            ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.takeIf { it in 0..100 }
            ?: return

        val snackbar = Snackbar.make(binding.root, getString(R.string.battery_level, batteryLevel), Snackbar.LENGTH_LONG)
            .setBackgroundTint(getColor(R.color.charging_green))
            .setTextColor(getColor(R.color.white))
        snackbar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
            ?.setTextSize(TypedValue.COMPLEX_UNIT_SP, BATTERY_LEVEL_TEXT_SIZE_SP)
        snackbar.show()
    }

    private fun rotateBattery() {
        batteryRotation += 90f
        binding.batteryAnimation.animate()
            .rotation(batteryRotation)
            .setDuration(BATTERY_ROTATION_DURATION_MS)
            .setInterpolator(DecelerateInterpolator())
    }

    private fun toggleSystemBars() {
        if (systemBarsVisible) hideSystemBars() else showSystemBars()
    }

    private fun hideSystemBars() {
        supportActionBar?.hide()
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
        systemBarsVisible = false
    }

    private fun showSystemBars() {
        supportActionBar?.show()
        insetsController.show(WindowInsetsCompat.Type.systemBars())
        systemBarsVisible = true
    }

    /** Edge-to-edge is always on from Android 15, so keep the battery away from the status bar and cutout. */
    private fun keepBatteryClearOfSystemBars() {
        val battery = binding.batteryAnimation
        val params = battery.layoutParams as ViewGroup.MarginLayoutParams
        val baseTopMargin = params.topMargin
        val baseEndMargin = params.marginEnd
        ViewCompat.setOnApplyWindowInsetsListener(battery) { view, insets ->
            val bars = insets.getInsetsIgnoringVisibility(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            val endInset = if (view.layoutDirection == View.LAYOUT_DIRECTION_RTL) bars.left else bars.right
            view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = baseTopMargin + bars.top
                marginEnd = baseEndMargin + endInset
            }
            insets
        }
    }

    private fun openLink(@StringRes urlRes: Int) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, getString(urlRes).toUri()))
        } catch (e: ActivityNotFoundException) {
            toast(R.string.no_browser)
        }
    }

    private fun toast(@StringRes messageRes: Int, duration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(this, messageRes, duration).show()
    }

    private companion object {
        const val STATE_BATTERY_ROTATION = "battery_rotation"
        const val BATTERY_ROTATION_DURATION_MS = 200L
        const val BATTERY_LEVEL_TEXT_SIZE_SP = 28f
    }
}
