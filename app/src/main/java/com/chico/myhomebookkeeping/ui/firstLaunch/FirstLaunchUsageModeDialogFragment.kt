package com.chico.myhomebookkeeping.ui.firstLaunch

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.chico.myhomebookkeeping.R

class FirstLaunchUsageModeDialogFragment : DialogFragment() {
    private val viewModel: FirstLaunchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val content = layoutInflater.inflate(R.layout.dialog_first_launch_usage_mode, null)
        return AlertDialog.Builder(requireContext())
            .setView(content)
            .setPositiveButton(R.string.first_launch_setup_next) { _, _ ->
                viewModel.beginFullSetup()
                parentFragmentManager.setFragmentResult(
                    REQUEST_KEY,
                    bundleOf(RESULT_START_FULL_SETUP to true)
                )
            }
            .create()
    }

    companion object {
        const val REQUEST_KEY = "firstLaunchUsageModeRequest"
        const val RESULT_START_FULL_SETUP = "startFullSetup"
        const val TAG = "firstLaunchUsageModeDialog"
    }
}
