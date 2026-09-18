package com.chico.myhomebookkeeping.ui.firstLaunch

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.obj.AccountingMode
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.ui.firstLaunch.firstLaunchSelectCurrenciesFragment.FirstLaunchSelectCurrenciesFragment
import com.chico.myhomebookkeeping.ui.firstLaunch.firstLaunchSelectCurrenciesFragment.FirstLaunchSelectCurrenciesViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class FirstLaunchSetupFragment : Fragment(R.layout.fragment_first_launch_setup) {
    private val currenciesViewModel: FirstLaunchSelectCurrenciesViewModel by viewModels()
    private val firstLaunchViewModel: FirstLaunchViewModel by viewModels()
    private var accountingMode = AccountingMode.FULL
    private var totalSteps = FULL_SETUP_STEPS
    private var currentStep = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    Toast.makeText(
                        requireContext(),
                        R.string.message_complete_first_launch_setup,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
        setAccountingMode(
            savedInstanceState?.getString(KEY_ACCOUNTING_MODE)?.let {
                AccountingMode.valueOf(it)
            } ?: firstLaunchViewModel.getAccountingMode()
        )
        currentStep = savedInstanceState?.getInt(KEY_CURRENT_STEP) ?: currentStep
        if (savedInstanceState == null) {
            showRequiredFirstLaunchStep()
        } else {
            if (currentStep == 0) {
                // Language changes recreate the Activity. Persisted state is the source of truth;
                // do not let FragmentManager restore the language screen after it was completed.
                showRequiredFirstLaunchStep()
            } else {
                restoreCurrentStepIfNeeded()
            }
            updateStepUi()
        }
        view.findViewById<Button>(R.id.firstLaunchStepButton).setOnClickListener {
            submitCurrentStep()
        }
        lifecycleScope.launchWhenStarted {
            currenciesViewModel.onDefaultCurrencyAdded.collect {
                showDefaultCashAccountStep()
            }
        }
    }

    fun setAccountingMode(mode: AccountingMode) {
        accountingMode = mode
        totalSteps = when (mode) {
            AccountingMode.FULL -> FULL_SETUP_STEPS
            AccountingMode.SIMPLE -> SIMPLE_SETUP_STEPS
        }
        updateStepUi()
    }

    fun getAccountingMode(): AccountingMode {
        return accountingMode
    }

    private fun showLanguageStep() {
        val fragment = FirstLaunchLanguageFragment()
        currentStep = 0
        childFragmentManager.beginTransaction()
            .replace(R.id.firstLaunchStepContainer, fragment)
            .setPrimaryNavigationFragment(fragment)
            .commit()
        updateStepUi()
    }

    fun showCurrenciesStep() {
        val fragment = FirstLaunchSelectCurrenciesFragment()
        currentStep = 1
        childFragmentManager.beginTransaction()
            .replace(R.id.firstLaunchStepContainer, fragment)
            .setPrimaryNavigationFragment(fragment)
            .commit()
        updateStepUi()
    }

    fun showSimpleCashAccountsStep() {
        val fragment = FirstLaunchFragment()
        currentStep = SIMPLE_CASH_ACCOUNTS_STEP
        childFragmentManager.beginTransaction()
            .replace(R.id.firstLaunchStepContainer, fragment)
            .setPrimaryNavigationFragment(fragment)
            .commit()
        updateStepUi()
    }

    fun showCategoriesStep() {
        val fragment = FirstLaunchCategoriesFragment()
        currentStep = 6
        childFragmentManager.beginTransaction()
            .replace(R.id.firstLaunchStepContainer, fragment)
            .setPrimaryNavigationFragment(fragment)
            .commit()
        updateStepUi()
    }

    fun showDefaultCashAccountStep() {
        val fragment = FirstLaunchDefaultCashAccountFragment()
        currentStep = 2
        childFragmentManager.beginTransaction()
            .replace(R.id.firstLaunchStepContainer, fragment)
            .setPrimaryNavigationFragment(fragment)
            .commit()
        updateStepUi()
    }

    fun showStartDestinationStep() {
        val fragment = FirstLaunchStartDestinationFragment()
        currentStep = 7
        childFragmentManager.beginTransaction()
            .replace(R.id.firstLaunchStepContainer, fragment)
            .setPrimaryNavigationFragment(fragment)
            .commit()
        updateStepUi()
    }

    fun completeFullSetup() {
        firstLaunchViewModel.saveAllDefaultCategoryGroups()
        firstLaunchViewModel.saveStartFragment(Constants.START_FRAGMENT_CATEGORIES)
        firstLaunchViewModel.addSavedFirstLaunchElements()
        firstLaunchViewModel.setIsFirstLaunchFalse()
        finishFirstLaunch(R.id.nav_money_moving)
    }

    fun completeSimpleSetup() {
        firstLaunchViewModel.saveStartFragment(Constants.START_FRAGMENT_CATEGORIES)
        firstLaunchViewModel.addSavedFirstLaunchElements()
        firstLaunchViewModel.setIsFirstLaunchFalse()
        finishFirstLaunch(R.id.nav_money_moving)
    }

    fun completeCleanTransferInstall() {
        lifecycleScope.launch {
            firstLaunchViewModel.installTechnicalIconDictionaries()
            firstLaunchViewModel.saveStartFragment(Constants.START_FRAGMENT_CATEGORIES)
            firstLaunchViewModel.setCleanInstallMessagePending()
            firstLaunchViewModel.setIsFirstLaunchFalse()
            finishFirstLaunch(R.id.nav_money_moving)
        }
    }

    fun finishFirstLaunch(destinationId: Int = R.id.nav_fast_payments_fragment) {
        findNavController().navigate(
            destinationId,
            null,
            NavOptions.Builder()
                .setPopUpTo(R.id.nav_first_launch_setup_fragment, true)
                .build()
        )
    }

    private fun submitCurrentStep() {
        when (val stepFragment = childFragmentManager.primaryNavigationFragment) {
            is FirstLaunchLanguageFragment -> stepFragment.submitStep()
            is FirstLaunchFragment -> stepFragment.submitStep()
            is FirstLaunchSelectCurrenciesFragment -> stepFragment.submitStep()
            is FirstLaunchDefaultCurrencyFragment -> stepFragment.submitStep()
            is FirstLaunchCategoriesFragment -> stepFragment.submitStep()
            is FirstLaunchDefaultCashAccountFragment -> stepFragment.submitStep()
            is FirstLaunchStartDestinationFragment -> stepFragment.submitStep()
        }
    }

    private fun restoreCurrentStepIfNeeded() {
        if (childFragmentManager.primaryNavigationFragment != null) return
        when (currentStep) {
            SIMPLE_CASH_ACCOUNTS_STEP -> showSimpleCashAccountsStep()
            1 -> showCurrenciesStep()
            2 -> showDefaultCashAccountStep()
            6 -> showCategoriesStep()
            7 -> showStartDestinationStep()
            else -> showRequiredFirstLaunchStep()
        }
    }

    private fun showRequiredFirstLaunchStep() {
        if (FirstLaunchStateManager.isSetupInProgress(requireContext())) {
            when (accountingMode) {
                AccountingMode.SIMPLE -> showSimpleCashAccountsStep()
                AccountingMode.FULL -> showCurrenciesStep()
            }
            return
        }
        when (FirstLaunchStateManager.getState(requireContext())) {
            FirstLaunchState.FIRST_START -> showLanguageStep()
            FirstLaunchState.LANGUAGE_SELECTED,
            FirstLaunchState.CONFIGURING -> showLanguageStep()
            FirstLaunchState.COMPLETED -> finishFirstLaunch(R.id.nav_money_moving)
        }
    }

    fun showDefaultCurrencyStep() {
        val fragment = FirstLaunchDefaultCurrencyFragment()
        currentStep = 4
        childFragmentManager.beginTransaction()
            .replace(R.id.firstLaunchStepContainer, fragment)
            .setPrimaryNavigationFragment(fragment)
            .commit()
        updateStepUi()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_CURRENT_STEP, currentStep)
        outState.putString(KEY_ACCOUNTING_MODE, accountingMode.name)
        super.onSaveInstanceState(outState)
    }

    private fun updateStepUi() {
        val displayedStep = displayedStep()
        view?.findViewById<TextView>(R.id.firstLaunchStepTitle)?.apply {
            visibility = if (currentStep == 0) View.GONE else View.VISIBLE
            if (currentStep > 0) {
                text = getString(
                    R.string.first_launch_setup_step_title,
                    displayedStep,
                    totalSteps
                )
            }
        }
        view?.findViewById<Button>(R.id.firstLaunchStepButton)?.setText(
            if (displayedStep > 0 && displayedStep == totalSteps) {
                R.string.first_launch_setup_done
            } else {
                R.string.first_launch_setup_next
            }
        )
    }

    private fun displayedStep(): Int {
        return when (accountingMode) {
            AccountingMode.FULL -> when (currentStep) {
                1 -> 1
                2 -> 2
                else -> currentStep
            }
            AccountingMode.SIMPLE -> when (currentStep) {
                SIMPLE_CASH_ACCOUNTS_STEP -> 1
                else -> currentStep
            }
        }
    }

    companion object {
        private const val KEY_CURRENT_STEP = "currentFirstLaunchStep"
        private const val KEY_ACCOUNTING_MODE = "currentAccountingMode"
        private const val FULL_SETUP_STEPS = 2
        private const val SIMPLE_SETUP_STEPS = 1
        private const val SIMPLE_CASH_ACCOUNTS_STEP = 3
    }
}
