package pl.olekstomek.solarcharger

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import pl.olekstomek.solarcharger.databinding.DialogSettingsBinding
import pl.olekstomek.solarcharger.databinding.ItemSolarPanelOptionBinding

/**
 * The startup warning together with the settings checkboxes and the solar panel picker.
 *
 * A [DialogFragment] survives rotation: the dialog is shown again, and the checkboxes and
 * the picked panel keep what the user chose but has not saved yet. A plain AlertDialog
 * would just disappear.
 *
 * After a save, it sends [REQUEST_KEY] to the activity, which reads the new [Settings]
 * and [SolarPanelBackground] from [SettingsStore].
 */
class SettingsDialogFragment : DialogFragment() {

    /** The panel picked in the dialog, saved only when the user taps Save. */
    private var selectedBackground = SolarPanelBackground.DEFAULT

    init {
        isCancelable = false
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val settingsStore = SettingsStore(requireContext())
        val settings = settingsStore.settings
        val builder = MaterialAlertDialogBuilder(requireContext())
        // Inflate with the dialog's themed context, so the checkboxes get the dialog's colors.
        // The fragment's own layoutInflater would call back into onCreateDialog.
        val binding = DialogSettingsBinding.inflate(LayoutInflater.from(builder.context)).apply {
            skipStartupWarning.isChecked = settings.skipStartupWarning
            manageBrightness.isChecked = settings.manageBrightness
            keepScreenOn.isChecked = settings.keepScreenOn
        }
        selectedBackground = savedInstanceState?.getString(STATE_SELECTED_BACKGROUND)
            ?.let(SolarPanelBackground::fromNameOrDefault)
            ?: settingsStore.background
        addSolarPanelOptions(binding)

        return builder
            .setTitle(R.string.title_message_on_start)
            .setMessage(R.string.message_on_start)
            .setIcon(R.drawable.ic_baseline_wb_sunny_24)
            .setView(binding.root)
            .setPositiveButton(R.string.confirm_and_save) { _, _ ->
                settingsStore.settings = Settings(
                    skipStartupWarning = binding.skipStartupWarning.isChecked,
                    manageBrightness = binding.manageBrightness.isChecked,
                    keepScreenOn = binding.keepScreenOn.isChecked,
                )
                settingsStore.background = selectedBackground
                setFragmentResult(REQUEST_KEY, bundleOf())
                toast(R.string.saved)
            }
            .setNegativeButton(R.string.cancel) { _, _ -> toast(R.string.canceled) }
            .create()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_SELECTED_BACKGROUND, selectedBackground.name)
    }

    /** One checkable preview card per panel; tapping a card picks that panel. */
    private fun addSolarPanelOptions(binding: DialogSettingsBinding) {
        val inflater = LayoutInflater.from(binding.root.context)
        val previewMinSidePx = resources.getDimensionPixelSize(R.dimen.solar_panel_preview_height)
        val cards = mutableMapOf<SolarPanelBackground, MaterialCardView>()
        fun showSelection() = cards.forEach { (background, card) -> card.isChecked = background == selectedBackground }

        SolarPanelBackground.entries.forEach { background ->
            val item = ItemSolarPanelOptionBinding.inflate(inflater, binding.solarPanelOptions, true)
            item.preview.setThumbnail(background.drawableRes, previewMinSidePx)
            item.label.setText(background.labelRes)
            item.card.contentDescription = getString(background.labelRes)
            item.card.setOnClickListener {
                selectedBackground = background
                showSelection()
            }
            cards[background] = item.card
        }
        showSelection()

        // Bring the saved choice into view when it is further down the row.
        binding.solarPanelScroll.post {
            val selectedItem = cards.getValue(selectedBackground).parent as View
            binding.solarPanelScroll.scrollTo(selectedItem.left, 0)
        }
    }

    private fun toast(@StringRes messageRes: Int) {
        Toast.makeText(requireContext(), messageRes, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val TAG = "settings_dialog"
        const val REQUEST_KEY = "settings_saved"
        private const val STATE_SELECTED_BACKGROUND = "selected_background"
    }
}
