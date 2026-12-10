package pl.olekstomek.solarcharger

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import pl.olekstomek.solarcharger.databinding.DialogSettingsBinding

/**
 * The startup warning together with the settings checkboxes.
 *
 * A [DialogFragment] survives rotation: the dialog is shown again, and the checkboxes keep
 * what the user ticked but has not saved yet. A plain AlertDialog would just disappear.
 *
 * After a save, it sends [REQUEST_KEY] to the activity, which reads the new [Settings]
 * from [SettingsStore].
 */
class SettingsDialogFragment : DialogFragment() {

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
                setFragmentResult(REQUEST_KEY, bundleOf())
                toast(R.string.saved)
            }
            .setNegativeButton(R.string.cancel) { _, _ -> toast(R.string.canceled) }
            .create()
    }

    private fun toast(@StringRes messageRes: Int) {
        Toast.makeText(requireContext(), messageRes, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val TAG = "settings_dialog"
        const val REQUEST_KEY = "settings_saved"
    }
}
