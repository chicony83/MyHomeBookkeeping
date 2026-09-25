package com.chico.myhomebookkeeping.ui.firstLaunch

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.RadioGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.obj.AccountingMode

class FirstLaunchUsageModeDialogFragment : DialogFragment() {
    private val viewModel: FirstLaunchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val content = layoutInflater.inflate(R.layout.dialog_first_launch_usage_mode, null)
        val usageModeRadioGroup = content.findViewById<RadioGroup>(R.id.usageModeRadioGroup)
        val usageModeHint = content.findViewById<TextView>(R.id.usageModeHint)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(content)
            .setPositiveButton(R.string.first_launch_setup_next) { _, _ ->
                val leaveEmpty =
                    usageModeRadioGroup.checkedRadioButtonId == R.id.usageModeEmptyRadioButton
                val accountingMode = when (usageModeRadioGroup.checkedRadioButtonId) {
                    R.id.usageModeSimpleRadioButton -> AccountingMode.SIMPLE
                    else -> AccountingMode.FULL
                }
                viewModel.beginSetup(accountingMode)
                parentFragmentManager.setFragmentResult(
                    REQUEST_KEY,
                    bundleOf(
                        RESULT_START_SETUP to !leaveEmpty,
                        RESULT_LEAVE_EMPTY to leaveEmpty
                    )
                )
            }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            fun updatePositiveButtonState(checkedId: Int) {
                positiveButton.isEnabled = checkedId == R.id.usageModeSimpleRadioButton ||
                    checkedId == R.id.usageModeFullRadioButton ||
                    checkedId == R.id.usageModeEmptyRadioButton
            }
            fun updateHint(checkedId: Int) {
                usageModeHint.setText(
                    when (checkedId) {
                        R.id.usageModeSimpleRadioButton -> R.string.first_launch_usage_mode_quick_hint
                        R.id.usageModeFullRadioButton -> R.string.first_launch_usage_mode_full_hint
                        R.id.usageModeEmptyRadioButton -> R.string.first_launch_usage_mode_empty_hint
                        else -> R.string.first_launch_usage_mode_quick_hint
                    }
                )
            }

            usageModeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
                updatePositiveButtonState(checkedId)
                updateHint(checkedId)
            }
            updatePositiveButtonState(usageModeRadioGroup.checkedRadioButtonId)
            updateHint(usageModeRadioGroup.checkedRadioButtonId)
        }

        return dialog
    }

    companion object {
        const val REQUEST_KEY = "firstLaunchUsageModeRequest"
        const val RESULT_START_SETUP = "startSetup"
        const val RESULT_LEAVE_EMPTY = "leaveEmpty"
        const val TAG = "firstLaunchUsageModeDialog"
    }
}
