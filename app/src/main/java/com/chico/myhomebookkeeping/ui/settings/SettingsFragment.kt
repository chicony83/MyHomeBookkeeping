package com.chico.myhomebookkeeping.ui.settings

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.findNavController
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.backup.DatabaseBackupManager
import com.chico.myhomebookkeeping.backup.DatabaseRestoreManager
import com.chico.myhomebookkeeping.checks.GetVersionCode
import com.chico.myhomebookkeeping.databinding.FragmentSettingsBinding
import com.chico.myhomebookkeeping.db.entity.CashAccount
import com.chico.myhomebookkeeping.db.entity.Currencies
import com.chico.myhomebookkeeping.helpers.NavControlHelper
import com.chico.myhomebookkeeping.helpers.UiHelper
import com.chico.myhomebookkeeping.helpers.displayName
import com.chico.myhomebookkeeping.obj.AppLanguage
import com.chico.myhomebookkeeping.obj.AccountingMode
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.obj.QuickAccessPanel
import com.chico.myhomebookkeeping.ui.categories.CategoriesFragment
import com.chico.myhomebookkeeping.ui.dialogs.WhatNewInLastVersionDialog
import com.chico.myhomebookkeeping.ui.paymentPackage.newMoneyMoving.QuickPaymentSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess

class SettingsFragment : Fragment() {
    companion object {
        const val ARG_SECTION = "settingsSection"
        const val SECTION_QUICK_PAYMENT = "quickPayment"
        const val SECTION_QUICK_ACCESS = "quickAccess"
        const val SECTION_APPLICATION = "application"
        const val SECTION_CATEGORIES = "categories"
        const val SECTION_JOURNAL = "journal"
        const val SECTION_STARTUP = "startup"
        const val SECTION_BACKUP = "backup"
        const val SECTION_ABOUT = "about"
    }

    private lateinit var settingsViewModel: SettingsViewModel
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var navControlHelper: NavControlHelper
    private lateinit var control: NavController
    private val uiHelper = UiHelper()
    private lateinit var getVersionCode: GetVersionCode
    private var isCurrencyScrollEnabled = Constants.QUICK_PAYMENT_DEFAULT_CURRENCY_SELECTION_SCROLL
    private var isCashAccountScrollEnabled = Constants.QUICK_PAYMENT_DEFAULT_CASH_ACCOUNT_SELECTION_SCROLL
    private var isCalculatorButtonVisible = true
    private var amountInputMode = Constants.QUICK_PAYMENT_AMOUNT_INPUT_DIGITS
    private var amountWholeDigits = 6
    private var amountFractionDigits = 2
    private var pageSwipeSpeedLevel = Constants.PAGE_SWIPE_SPEED_DEFAULT_LEVEL
    private var selectedStartFragmentValue = Constants.START_FRAGMENT_FAST_PAYMENTS
    private var selectedAppLanguageTag = Constants.APP_LANGUAGE_SYSTEM
    private var selectedJournalCurrencyDisplayMode = Constants.JOURNAL_CURRENCY_DISPLAY_NAME
    private var isJournalShowCurrencyEnabled = true
    private var selectedJournalParentCategoryDisplayMode =
        Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_ICON_WITH_LABEL
    private var isJournalDateSeparatorsEnabled = true
    private var isCategoryUsageCountEnabled = true
    private var selectedCategoriesDisplayMode = Constants.CATEGORIES_DISPLAY_MODE_GRID
    private var isRecentCategoriesPanelEnabled = true
    private var recentCategoriesLimit = Constants.RECENT_CATEGORIES_DEFAULT_LIMIT
    private var isRecentCategoriesPanelTitleEnabled = true
    private var isRecentCategoriesLabelsEnabled = false
    private var isFrequentCategoriesPanelEnabled = false
    private var frequentCategoriesLimit = Constants.FREQUENT_CATEGORIES_DEFAULT_LIMIT
    private var isFrequentCategoriesPanelTitleEnabled = true
    private var isFrequentCategoriesLabelsEnabled = false
    private var recentCategoriesSettingsExpanded = false
    private var frequentCategoriesSettingsExpanded = false
    private var quickAccessItemKeys = emptyList<String>()
    private var isBindingSettings = false
    private var isRestoringSettingsViewState = true
    private var pendingBackupPassword: CharArray? = null
    private var pendingRestoreUri: Uri? = null
    private val updateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        _binding?.checkNewVersionButton?.isEnabled = true
        if (result.resultCode != Activity.RESULT_OK) {
            message(getString(R.string.message_update_not_completed))
        }
    }
    private val createBackupDocument = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val password = pendingBackupPassword
        pendingBackupPassword = null
        if (uri == null || password == null) {
            password?.fill('\u0000')
            return@registerForActivityResult
        }
        viewLifecycleOwner.lifecycleScope.launch {
            binding.createBackupButton.isEnabled = false
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    DatabaseBackupManager.createEncryptedBackup(
                        requireContext().applicationContext,
                        uri,
                        password
                    )
                }
            }
            binding.createBackupButton.isEnabled = true
            message(
                getString(
                    if (result.isSuccess) R.string.backup_created else R.string.backup_failed
                )
            )
        }
    }
    private val openBackupDocument = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        pendingRestoreUri = uri
        if (uri != null) showRestorePasswordDialog()
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        control = requireActivity().findNavController(R.id.nav_host_fragment)
        navControlHelper = NavControlHelper(control)
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        settingsViewModel = ViewModelProvider(this).get(SettingsViewModel::class.java)
        pageSwipeSpeedLevel = settingsViewModel.getPageSwipeSpeedLevel()
        getVersionCode = GetVersionCode(requireActivity(), updateLauncher)
        if (AccountingMode.get(requireContext()) == AccountingMode.SIMPLE) {
            binding.changeCategoryOrderRow.visibility = View.GONE
            binding.categoriesDisplayModeRow.visibility = View.GONE
            binding.journalParentCategoryDisplayModeRow.visibility = View.GONE
        }

        with(binding) {
            pageSwipeSpeedSeekBar.max = Constants.PAGE_SWIPE_SPEED_LEVEL_COUNT - 1
            pageSwipeSpeedSeekBar.progress = pageSwipeSpeedLevel - 1
            pageSwipeSpeedSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    pageSwipeSpeedLevel = progress + 1
                    updatePageSwipeSpeedTicks()
                    if (fromUser) settingsViewModel.savePageSwipeSpeedLevel(pageSwipeSpeedLevel)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
//            changePasswordButton.setOnClickListener {
//                navControlHelper.moveToSelectedFragment(R.id.nav_select_password)
//            }
            defaultCurrencyRow.setOnClickListener {
                showSelectDefaultCurrencyDialog()
            }
            defaultCashAccountRow.setOnClickListener {
                showSelectDefaultCashAccountDialog()
            }
            currencySelectionModeRow.setOnClickListener {
                showBooleanChoiceDialog(
                    title = getString(R.string.quick_payment_currency_selection_mode),
                    currentValue = isCurrencyScrollEnabled,
                    trueLabel = getString(R.string.settings_value_scroll),
                    falseLabel = getString(R.string.settings_value_list)
                ) {
                    isCurrencyScrollEnabled = it
                    updateSettingsValues()
                    saveQuickPaymentSettings()
                }
            }
            cashAccountSelectionModeRow.setOnClickListener {
                showBooleanChoiceDialog(
                    title = getString(R.string.quick_payment_cash_account_selection_mode),
                    currentValue = isCashAccountScrollEnabled,
                    trueLabel = getString(R.string.settings_value_scroll),
                    falseLabel = getString(R.string.settings_value_list)
                ) {
                    isCashAccountScrollEnabled = it
                    updateSettingsValues()
                    saveQuickPaymentSettings()
                }
            }
            calculatorCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isCalculatorButtonVisible = isChecked
                if (!isBindingSettings) saveQuickPaymentSettings()
            }
            quickAccessCategoriesPlusCheckBox.setOnCheckedChangeListener { _, isChecked ->
                if (!isBindingSettings && !isRestoringSettingsViewState) {
                    settingsViewModel.saveCategoriesPlusEnabled(isChecked)
                }
            }
            amountInputModeRow.setOnClickListener {
                showChoiceDialog(
                    title = getString(R.string.quick_payment_amount_input),
                    labels = arrayOf(
                        getString(R.string.quick_payment_amount_input_digits),
                        getString(R.string.quick_payment_amount_input_scroll)
                    ),
                    selectedIndex = if (amountInputMode == Constants.QUICK_PAYMENT_AMOUNT_INPUT_SCROLL) 1 else 0
                ) { index ->
                    amountInputMode = if (index == 1) {
                        Constants.QUICK_PAYMENT_AMOUNT_INPUT_SCROLL
                    } else {
                        Constants.QUICK_PAYMENT_AMOUNT_INPUT_DIGITS
                    }
                    updateSettingsValues()
                    saveQuickPaymentSettings()
                }
            }
            amountWholeDigitsRow.setOnClickListener {
                showNumberChoiceDialog(
                    title = getString(R.string.quick_payment_amount_whole_digits),
                    min = 1,
                    max = 9,
                    currentValue = amountWholeDigits
                ) {
                    amountWholeDigits = it
                    updateSettingsValues()
                    saveQuickPaymentSettings()
                }
            }
            amountFractionDigitsRow.setOnClickListener {
                showNumberChoiceDialog(
                    title = getString(R.string.quick_payment_amount_fraction_digits),
                    min = 0,
                    max = 4,
                    currentValue = amountFractionDigits
                ) {
                    amountFractionDigits = it
                    updateSettingsValues()
                    saveQuickPaymentSettings()
                }
            }
            startFragmentRow.setOnClickListener {
                val values = arrayOf(
                    Constants.START_FRAGMENT_FAST_PAYMENTS,
                    Constants.START_FRAGMENT_CATEGORIES,
                    Constants.START_FRAGMENT_JOURNAL
                )
                showChoiceDialog(
                    title = getString(R.string.settings_start_fragment_title),
                    labels = arrayOf(
                        getString(R.string.first_launch_start_destination_fast_payments),
                        getString(R.string.first_launch_start_destination_categories),
                        getString(R.string.first_launch_start_destination_journal)
                    ),
                    selectedIndex = values.indexOf(selectedStartFragmentValue).coerceAtLeast(0)
                ) { index ->
                    selectedStartFragmentValue = values[index]
                    updateSettingsValues()
                    settingsViewModel.saveStartFragment(selectedStartFragmentValue)
                }
            }
            appLanguageRow.setOnClickListener {
                showAppLanguageDialog()
            }
            journalCurrencyDisplayModeRow.setOnClickListener {
                showJournalCurrencyDisplayModeDialog()
            }
            journalShowCurrencyCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isJournalShowCurrencyEnabled = isChecked
                if (!isBindingSettings) settingsViewModel.saveJournalShowCurrency(isChecked)
            }
            journalParentCategoryDisplayModeRow.setOnClickListener {
                showJournalParentCategoryDisplayModeDialog()
            }
            journalDateSeparatorsCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isJournalDateSeparatorsEnabled = isChecked
                if (!isBindingSettings) {
                    settingsViewModel.saveJournalDateSeparatorsEnabled(isChecked)
                }
            }
            changeCategoryOrderRow.setOnClickListener {
                if (selectedCategoriesDisplayMode == Constants.CATEGORIES_DISPLAY_MODE_GRID) {
                    return@setOnClickListener
                }
                navControlHelper.toSelectedFragment(
                    R.id.nav_categories,
                    CategoriesFragment.openModeArgs(CategoriesFragment.OPEN_MODE_STANDALONE).apply {
                        putBoolean(CategoriesFragment.ARG_ENABLE_ORDER_EDIT_MODE, true)
                    }
                )
            }
            categoriesDisplayModeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
                if (!isChecked || isBindingSettings) return@addOnButtonCheckedListener
                val displayMode = if (checkedId == R.id.categoriesListModeButton) {
                    Constants.CATEGORIES_DISPLAY_MODE_LIST
                } else {
                    Constants.CATEGORIES_DISPLAY_MODE_GRID
                }
                selectedCategoriesDisplayMode = displayMode
                updateCategoryOrderAvailability()
                settingsViewModel.saveCategoriesDisplayMode(displayMode)
            }
            categoryUsageCountCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isCategoryUsageCountEnabled = isChecked
                if (!isBindingSettings) {
                    settingsViewModel.saveCategoryUsageCountEnabled(isChecked)
                }
            }
            recentCategoriesSettingsHeader.setOnClickListener {
                setRecentCategoriesSettingsExpanded(!recentCategoriesSettingsExpanded)
            }
            recentCategoriesPanelCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isRecentCategoriesPanelEnabled = isChecked
                if (!isBindingSettings) {
                    settingsViewModel.saveRecentCategoriesPanelEnabled(isChecked)
                }
            }
            recentCategoriesLimitRow.setOnClickListener {
                showRecentCategoriesLimitDialog()
            }
            recentCategoriesPanelTitleCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isRecentCategoriesPanelTitleEnabled = isChecked
                if (!isBindingSettings) {
                    settingsViewModel.saveRecentCategoriesPanelTitleEnabled(isChecked)
                }
            }
            recentCategoriesLabelsCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isRecentCategoriesLabelsEnabled = isChecked
                if (!isBindingSettings) {
                    settingsViewModel.saveRecentCategoriesLabelsEnabled(isChecked)
                }
            }
            frequentCategoriesSettingsHeader.setOnClickListener {
                setFrequentCategoriesSettingsExpanded(!frequentCategoriesSettingsExpanded)
            }
            frequentCategoriesPanelCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isFrequentCategoriesPanelEnabled = isChecked
                if (!isBindingSettings) {
                    settingsViewModel.saveFrequentCategoriesPanelEnabled(isChecked)
                }
            }
            frequentCategoriesLimitRow.setOnClickListener {
                showFrequentCategoriesLimitDialog()
            }
            frequentCategoriesPanelTitleCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isFrequentCategoriesPanelTitleEnabled = isChecked
                if (!isBindingSettings) {
                    settingsViewModel.saveFrequentCategoriesPanelTitleEnabled(isChecked)
                }
            }
            frequentCategoriesLabelsCheckBox.setOnCheckedChangeListener { _, isChecked ->
                isFrequentCategoriesLabelsEnabled = isChecked
                if (!isBindingSettings) {
                    settingsViewModel.saveFrequentCategoriesLabelsEnabled(isChecked)
                }
            }
            bindToggleRow(calculatorRow, calculatorCheckBox)
            bindToggleRow(quickAccessCategoriesPlusRow, quickAccessCategoriesPlusCheckBox)
            bindToggleRow(categoryUsageCountRow, categoryUsageCountCheckBox)
            bindToggleRow(recentCategoriesPanelRow, recentCategoriesPanelCheckBox)
            bindToggleRow(recentCategoriesPanelTitleRow, recentCategoriesPanelTitleCheckBox)
            bindToggleRow(recentCategoriesLabelsRow, recentCategoriesLabelsCheckBox)
            bindToggleRow(frequentCategoriesPanelRow, frequentCategoriesPanelCheckBox)
            bindToggleRow(frequentCategoriesPanelTitleRow, frequentCategoriesPanelTitleCheckBox)
            bindToggleRow(frequentCategoriesLabelsRow, frequentCategoriesLabelsCheckBox)
            bindToggleRow(journalDateSeparatorsRow, journalDateSeparatorsCheckBox)
            bindToggleRow(journalShowCurrencyRow, journalShowCurrencyCheckBox)
            checkNewVersionButton.setOnClickListener {
                checkNewVersion()
            }
            versionHistoryButton.setOnClickListener {
                WhatNewInLastVersionDialog().show(
                    childFragmentManager,
                    getString(R.string.tag_show_dialog)
                )
            }
            createBackupButton.setOnClickListener {
                showBackupPasswordDialog()
            }
            restoreBackupButton.setOnClickListener {
                openBackupDocument.launch(arrayOf("application/octet-stream", "*/*"))
            }
        }
        with(settingsViewModel){
            appVersion.observe(viewLifecycleOwner, {
                binding.appVersion.text = it.toString()
            })
            quickPaymentSettings.observe(viewLifecycleOwner) {
                bindQuickPaymentSettings(it)
            }
            startFragment.observe(viewLifecycleOwner) {
                selectedStartFragmentValue = it
                isBindingSettings = true
                updateSettingsValues()
                isBindingSettings = false
            }
            quickAccessItems.observe(viewLifecycleOwner) {
                quickAccessItemKeys = it
                bindQuickAccessSettings()
            }
            categoriesPlusEnabled.observe(viewLifecycleOwner) {
                isBindingSettings = true
                binding.quickAccessCategoriesPlusCheckBox.isChecked = it
                isBindingSettings = false
            }
            appLanguage.observe(viewLifecycleOwner) {
                selectedAppLanguageTag = it
                binding.appLanguageValue.text = appLanguageTitle(it)
            }
            journalCurrencyDisplayMode.observe(viewLifecycleOwner) {
                selectedJournalCurrencyDisplayMode = it
                binding.journalCurrencyDisplayModeValue.text = journalCurrencyDisplayModeTitle(it)
            }
            journalShowCurrency.observe(viewLifecycleOwner) {
                isJournalShowCurrencyEnabled = it
                isBindingSettings = true
                binding.journalShowCurrencyCheckBox.isChecked = it
                isBindingSettings = false
            }
            journalParentCategoryDisplayMode.observe(viewLifecycleOwner) {
                selectedJournalParentCategoryDisplayMode = it
                binding.journalParentCategoryDisplayModeValue.text =
                    journalParentCategoryDisplayModeTitle(it)
            }
            journalDateSeparatorsEnabled.observe(viewLifecycleOwner) {
                isJournalDateSeparatorsEnabled = it
                isBindingSettings = true
                binding.journalDateSeparatorsCheckBox.isChecked = it
                isBindingSettings = false
            }
            categoryUsageCountEnabled.observe(viewLifecycleOwner) {
                isCategoryUsageCountEnabled = it
                isBindingSettings = true
                binding.categoryUsageCountCheckBox.isChecked = it
                isBindingSettings = false
            }
            categoriesDisplayMode.observe(viewLifecycleOwner) {
                selectedCategoriesDisplayMode = it
                isBindingSettings = true
                binding.categoriesDisplayModeToggle.check(
                    if (it == Constants.CATEGORIES_DISPLAY_MODE_LIST) {
                        R.id.categoriesListModeButton
                    } else {
                        R.id.categoriesGridModeButton
                    }
                )
                isBindingSettings = false
                updateCategoryOrderAvailability()
            }
            recentCategoriesPanelEnabled.observe(viewLifecycleOwner) {
                isRecentCategoriesPanelEnabled = it
                isBindingSettings = true
                updateRecentCategoriesSettingsValues()
                isBindingSettings = false
            }
            recentCategoriesLimit.observe(viewLifecycleOwner) {
                this@SettingsFragment.recentCategoriesLimit = it
                isBindingSettings = true
                updateRecentCategoriesSettingsValues()
                isBindingSettings = false
            }
            recentCategoriesPanelTitleEnabled.observe(viewLifecycleOwner) {
                isRecentCategoriesPanelTitleEnabled = it
                isBindingSettings = true
                updateRecentCategoriesSettingsValues()
                isBindingSettings = false
            }
            recentCategoriesLabelsEnabled.observe(viewLifecycleOwner) {
                isRecentCategoriesLabelsEnabled = it
                isBindingSettings = true
                updateRecentCategoriesSettingsValues()
                isBindingSettings = false
            }
            frequentCategoriesPanelEnabled.observe(viewLifecycleOwner) {
                isFrequentCategoriesPanelEnabled = it
                isBindingSettings = true
                updateFrequentCategoriesSettingsValues()
                isBindingSettings = false
            }
            frequentCategoriesLimit.observe(viewLifecycleOwner) {
                this@SettingsFragment.frequentCategoriesLimit = it
                isBindingSettings = true
                updateFrequentCategoriesSettingsValues()
                isBindingSettings = false
            }
            frequentCategoriesPanelTitleEnabled.observe(viewLifecycleOwner) {
                isFrequentCategoriesPanelTitleEnabled = it
                isBindingSettings = true
                updateFrequentCategoriesSettingsValues()
                isBindingSettings = false
            }
            frequentCategoriesLabelsEnabled.observe(viewLifecycleOwner) {
                isFrequentCategoriesLabelsEnabled = it
                isBindingSettings = true
                updateFrequentCategoriesSettingsValues()
                isBindingSettings = false
            }
        }
        loadDefaultSelectionTitles()

        return binding.root
    }

    private fun bindToggleRow(row: View, checkBox: CheckBox) {
        row.setOnClickListener {
            checkBox.isChecked = !checkBox.isChecked
        }
    }

    private fun setRecentCategoriesSettingsExpanded(expanded: Boolean) {
        recentCategoriesSettingsExpanded = expanded
        binding.recentCategoriesSettingsContent.visibility = if (expanded) View.VISIBLE else View.GONE
        binding.recentCategoriesSettingsHeader.setBackgroundResource(
            if (expanded) {
                R.drawable.category_group_header_expanded_background
            } else {
                R.drawable.category_group_background
            }
        )
        binding.recentCategoriesSettingsExpandIcon.setImageResource(
            if (expanded) R.drawable.ic_expand_remove else R.drawable.ic_expand_add
        )
    }

    private fun setFrequentCategoriesSettingsExpanded(expanded: Boolean) {
        frequentCategoriesSettingsExpanded = expanded
        binding.frequentCategoriesSettingsContent.visibility = if (expanded) View.VISIBLE else View.GONE
        binding.frequentCategoriesSettingsHeader.setBackgroundResource(
            if (expanded) {
                R.drawable.category_group_header_expanded_background
            } else {
                R.drawable.category_group_background
            }
        )
        binding.frequentCategoriesSettingsExpandIcon.setImageResource(
            if (expanded) R.drawable.ic_expand_remove else R.drawable.ic_expand_add
        )
    }

    private fun checkNewVersion() {
        binding.checkNewVersionButton.isEnabled = false
        getVersionCode.getNewVersion {
            _binding?.checkNewVersionButton?.isEnabled = true
        }
    }

    private fun bindQuickPaymentSettings(settings: QuickPaymentSettings) {
        isBindingSettings = true
        isCurrencyScrollEnabled = settings.isCurrencyScrollEnabled
        isCashAccountScrollEnabled = settings.isCashAccountScrollEnabled
        isCalculatorButtonVisible = settings.isCalculatorButtonVisible
        amountInputMode = settings.amountInputMode
        amountWholeDigits = settings.amountWholeDigits.coerceIn(1, 9)
        amountFractionDigits = settings.amountFractionDigits.coerceIn(0, 4)
        updateSettingsValues()
        isBindingSettings = false
    }

    private fun updateSettingsValues() {
        binding.pageSwipeSpeedSeekBar.progress = pageSwipeSpeedLevel - 1
        updatePageSwipeSpeedTicks()
        binding.currencySelectionModeValue.text = selectionModeTitle(isCurrencyScrollEnabled)
        binding.cashAccountSelectionModeValue.text = selectionModeTitle(isCashAccountScrollEnabled)
        binding.calculatorCheckBox.isChecked = isCalculatorButtonVisible
        binding.amountInputModeValue.text = getString(
            if (amountInputMode == Constants.QUICK_PAYMENT_AMOUNT_INPUT_SCROLL) {
                R.string.quick_payment_amount_input_scroll
            } else {
                R.string.quick_payment_amount_input_digits
            }
        )
        binding.amountWholeDigitsValue.text = amountWholeDigits.toString()
        binding.amountFractionDigitsValue.text = amountFractionDigits.toString()
        binding.startFragmentValue.text = startFragmentTitle(selectedStartFragmentValue)
        binding.appLanguageValue.text = appLanguageTitle(selectedAppLanguageTag)
        binding.journalCurrencyDisplayModeValue.text =
            journalCurrencyDisplayModeTitle(selectedJournalCurrencyDisplayMode)
        binding.journalShowCurrencyCheckBox.isChecked = isJournalShowCurrencyEnabled
        binding.journalParentCategoryDisplayModeValue.text =
            journalParentCategoryDisplayModeTitle(selectedJournalParentCategoryDisplayMode)
        binding.journalDateSeparatorsCheckBox.isChecked = isJournalDateSeparatorsEnabled
        binding.categoryUsageCountCheckBox.isChecked = isCategoryUsageCountEnabled
        updateCategoryOrderAvailability()
        updateRecentCategoriesSettingsValues()
        updateFrequentCategoriesSettingsValues()
        binding.amountScrollDigitsContainer.visibility =
            if (amountInputMode == Constants.QUICK_PAYMENT_AMOUNT_INPUT_SCROLL) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun updatePageSwipeSpeedTicks() {
        val tickRow = _binding?.pageSwipeSpeedTickRow ?: return
        for (index in 0 until tickRow.childCount) {
            val tick = tickRow.getChildAt(index) as? TextView ?: continue
            val isSelected = index + 1 == pageSwipeSpeedLevel
            tick.alpha = if (isSelected) 1f else 0.6f
            tick.setTypeface(null, if (isSelected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
        }
    }

    private fun updateCategoryOrderAvailability() {
        val isAvailable = selectedCategoriesDisplayMode == Constants.CATEGORIES_DISPLAY_MODE_LIST
        binding.changeCategoryOrderRow.isEnabled = isAvailable
        binding.changeCategoryOrderRow.alpha = if (isAvailable) 1f else 0.45f
    }

    private fun updateRecentCategoriesSettingsValues() {
        binding.recentCategoriesPanelCheckBox.isChecked = isRecentCategoriesPanelEnabled
        binding.recentCategoriesLimitValue.text = recentCategoriesLimit.toString()
        binding.recentCategoriesPanelTitleCheckBox.isChecked = isRecentCategoriesPanelTitleEnabled
        binding.recentCategoriesLabelsCheckBox.isChecked = isRecentCategoriesLabelsEnabled
    }

    private fun updateFrequentCategoriesSettingsValues() {
        binding.frequentCategoriesPanelCheckBox.isChecked = isFrequentCategoriesPanelEnabled
        binding.frequentCategoriesLimitValue.text = frequentCategoriesLimit.toString()
        binding.frequentCategoriesPanelTitleCheckBox.isChecked =
            isFrequentCategoriesPanelTitleEnabled
        binding.frequentCategoriesLabelsCheckBox.isChecked = isFrequentCategoriesLabelsEnabled
    }

    private fun bindQuickAccessSettings() {
        binding.quickAccessButtonsContainer.removeAllViews()
        quickAccessItemKeys.forEachIndexed { index, key ->
            val item = QuickAccessPanel.findByKey(key) ?: return@forEachIndexed
            binding.quickAccessButtonsContainer.addView(
                createQuickAccessRow(
                    label = getString(R.string.quick_access_button_title, index + 1),
                    value = getString(item.titleRes)
                ) {
                    showQuickAccessChoiceDialog(index)
                }
            )
        }
        if (quickAccessItemKeys.size < QuickAccessPanel.MAX_ITEMS) {
            binding.quickAccessButtonsContainer.addView(
                createQuickAccessRow(
                    label = getString(R.string.quick_access_button_title, quickAccessItemKeys.size + 1),
                    value = getString(R.string.quick_access_add_button)
                ) {
                    showQuickAccessChoiceDialog(quickAccessItemKeys.size)
                }
            )
        }
    }

    private fun createQuickAccessRow(
        label: String,
        value: String,
        onClick: () -> Unit
    ): View {
        val row = LinearLayout(requireContext(), null, 0, R.style.SettingsValueRow).apply {
            setOnClickListener { onClick() }
        }
        val labelView = TextView(requireContext(), null, 0, R.style.SettingsValueLabel).apply {
            text = label
        }
        val valueView = TextView(requireContext(), null, 0, R.style.SettingsValueText).apply {
            text = value
        }
        row.addView(
            labelView,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        row.addView(
            valueView,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = resources.getDimensionPixelSize(R.dimen.margin_double)
            }
        )
        return row
    }

    private fun showQuickAccessChoiceDialog(position: Int) {
        val isExistingPosition = position < quickAccessItemKeys.size
        val currentKey = quickAccessItemKeys.getOrNull(position)
        val canRemove = isExistingPosition && quickAccessItemKeys.size > QuickAccessPanel.MIN_ITEMS
        val items = QuickAccessPanel.availableItems
        val labels = items
            .map { getString(it.titleRes) }
            .let { if (canRemove) it + getString(R.string.quick_access_none) else it }
            .toTypedArray()
        val selectedIndex = items.indexOfFirst { it.key == currentKey }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.quick_access_select_title)
            .setSingleChoiceItems(labels, selectedIndex) { dialog, which ->
                if (canRemove && which == items.size) {
                    settingsViewModel.saveQuickAccessItems(
                        quickAccessItemKeys.toMutableList().apply { removeAt(position) }
                    )
                    dialog.dismiss()
                    return@setSingleChoiceItems
                }

                val selectedKey = items[which].key
                val selectedDestinationId = items[which].destinationId
                val destinationAlreadyAdded = quickAccessItemKeys
                    .withIndex()
                    .any { (index, key) ->
                        index != position &&
                            QuickAccessPanel.findByKey(key)?.destinationId == selectedDestinationId
                    }
                if (selectedKey != currentKey && destinationAlreadyAdded) {
                    message(getString(R.string.quick_access_already_added))
                    val alertDialog = dialog as AlertDialog
                    if (selectedIndex >= 0) {
                        alertDialog.listView.setItemChecked(selectedIndex, true)
                    } else {
                        alertDialog.listView.clearChoices()
                        alertDialog.listView.requestLayout()
                    }
                    return@setSingleChoiceItems
                }

                val updatedItems = quickAccessItemKeys.toMutableList()
                if (isExistingPosition) {
                    updatedItems[position] = selectedKey
                } else {
                    updatedItems.add(selectedKey)
                }
                settingsViewModel.saveQuickAccessItems(updatedItems)
                dialog.dismiss()
            }
            .show()
    }

    private fun selectionModeTitle(isScrollEnabled: Boolean): String {
        return getString(
            if (isScrollEnabled) R.string.settings_value_scroll else R.string.settings_value_list
        )
    }

    private fun loadDefaultSelectionTitles() {
        viewLifecycleOwner.lifecycleScope.launch {
            val defaultCurrency = withContext(Dispatchers.IO) {
                settingsViewModel.getDefaultCurrency()
            }
            val defaultCashAccount = withContext(Dispatchers.IO) {
                settingsViewModel.getDefaultCashAccount()
            }
            binding.defaultCurrencyValue.text = defaultCurrency?.let(::currencyTitle)
                ?: getString(R.string.quick_payment_default_currency)
            binding.defaultCashAccountValue.text = defaultCashAccount?.let(::cashAccountTitle)
                ?: getString(R.string.quick_payment_default_cash_account)
        }
    }

    private fun showSelectDefaultCurrencyDialog() {
        viewLifecycleOwner.lifecycleScope.launch {
            val currencies = withContext(Dispatchers.IO) {
                settingsViewModel.getAllCurrencies()
            }
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.quick_payment_default_currency)
                .setItems(currencies.map(::currencyTitle).toTypedArray()) { _, which ->
                    val currency = currencies[which]
                    viewLifecycleOwner.lifecycleScope.launch {
                        withContext(Dispatchers.IO) {
                            settingsViewModel.setDefaultCurrency(currency)
                        }
                        binding.defaultCurrencyValue.text = currencyTitle(currency)
                    }
                }
                .show()
        }
    }

    private fun showSelectDefaultCashAccountDialog() {
        viewLifecycleOwner.lifecycleScope.launch {
            val cashAccounts = withContext(Dispatchers.IO) {
                settingsViewModel.getAllCashAccounts()
            }
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.quick_payment_default_cash_account)
                .setItems(cashAccounts.map(::cashAccountTitle).toTypedArray()) { _, which ->
                    val cashAccount = cashAccounts[which]
                    viewLifecycleOwner.lifecycleScope.launch {
                        withContext(Dispatchers.IO) {
                            settingsViewModel.setDefaultCashAccount(cashAccount)
                        }
                        binding.defaultCashAccountValue.text = cashAccountTitle(cashAccount)
                    }
                }
                .show()
        }
    }

    private fun saveQuickPaymentSettings() {
        settingsViewModel.saveQuickPaymentSettings(createQuickPaymentSettings())
    }

    private fun createQuickPaymentSettings(): QuickPaymentSettings {
        return QuickPaymentSettings(
            isCurrencyScrollEnabled = isCurrencyScrollEnabled,
            isCashAccountScrollEnabled = isCashAccountScrollEnabled,
            isCalculatorButtonVisible = isCalculatorButtonVisible,
            amountInputMode = amountInputMode,
            amountWholeDigits = amountWholeDigits,
            amountFractionDigits = amountFractionDigits
        )
    }

    private fun startFragmentTitle(startFragment: String): String {
        return getString(
            when (startFragment) {
                Constants.START_FRAGMENT_CATEGORIES -> R.string.first_launch_start_destination_categories
                Constants.START_FRAGMENT_JOURNAL -> R.string.first_launch_start_destination_journal
                else -> R.string.first_launch_start_destination_fast_payments
            }
        )
    }

    private fun showAppLanguageDialog() {
        val values = AppLanguage.supportedTags.toTypedArray()
        val labels = values.map { AppLanguage.selectionTitle(requireContext(), it) }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_app_language_title)
            .setSingleChoiceItems(
                labels,
                values.indexOf(selectedAppLanguageTag).coerceAtLeast(0)
            ) { dialog, index ->
                val languageTag = values[index]
                if (languageTag != selectedAppLanguageTag) {
                    selectedAppLanguageTag = languageTag
                    settingsViewModel.saveAppLanguage(languageTag)
                    AppLanguage.applyLanguageTag(languageTag)
                }
                dialog.dismiss()
            }
            .show()
    }

    private fun showJournalCurrencyDisplayModeDialog() {
        val values = arrayOf(
            Constants.JOURNAL_CURRENCY_DISPLAY_NAME,
            Constants.JOURNAL_CURRENCY_DISPLAY_SHORT_NAME,
            Constants.JOURNAL_CURRENCY_DISPLAY_ISO
        )
        showChoiceDialog(
            title = getString(R.string.settings_journal_currency_display_title),
            labels = values.map(::journalCurrencyDisplayModeTitle).toTypedArray(),
            selectedIndex = values.indexOf(selectedJournalCurrencyDisplayMode).coerceAtLeast(0)
        ) { index ->
            selectedJournalCurrencyDisplayMode = values[index]
            binding.journalCurrencyDisplayModeValue.text =
                journalCurrencyDisplayModeTitle(selectedJournalCurrencyDisplayMode)
            settingsViewModel.saveJournalCurrencyDisplayMode(selectedJournalCurrencyDisplayMode)
        }
    }

    private fun showJournalParentCategoryDisplayModeDialog() {
        val values = arrayOf(
            Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_ICON,
            Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_ICON_WITH_LABEL,
            Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_LABEL
        )
        showChoiceDialog(
            title = getString(R.string.settings_journal_parent_category_display_title),
            labels = values.map(::journalParentCategoryDisplayModeTitle).toTypedArray(),
            selectedIndex = values.indexOf(selectedJournalParentCategoryDisplayMode)
                .coerceAtLeast(0)
        ) { index ->
            selectedJournalParentCategoryDisplayMode = values[index]
            binding.journalParentCategoryDisplayModeValue.text =
                journalParentCategoryDisplayModeTitle(selectedJournalParentCategoryDisplayMode)
            settingsViewModel.saveJournalParentCategoryDisplayMode(
                selectedJournalParentCategoryDisplayMode
            )
        }
    }

    private fun appLanguageTitle(languageTag: String): String {
        return getString(AppLanguage.findLanguage(languageTag).titleRes)
    }

    private fun journalCurrencyDisplayModeTitle(displayMode: String): String {
        return getString(
            when (displayMode) {
                Constants.JOURNAL_CURRENCY_DISPLAY_SHORT_NAME ->
                    R.string.settings_journal_currency_display_short_name
                Constants.JOURNAL_CURRENCY_DISPLAY_ISO ->
                    R.string.settings_journal_currency_display_iso
                else -> R.string.settings_journal_currency_display_name
            }
        )
    }

    private fun journalParentCategoryDisplayModeTitle(displayMode: String): String {
        return getString(
            when (displayMode) {
                Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_ICON ->
                    R.string.settings_journal_parent_category_display_icon
                Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_LABEL ->
                    R.string.settings_journal_parent_category_display_label
                else ->
                    R.string.settings_journal_parent_category_display_icon_with_label
            }
        )
    }

    private fun currencyTitle(currency: Currencies): String {
        return currency.iso4217
            ?.takeIf { it.isNotBlank() }
            ?: currency.currencyNameShort
            ?: currency.currencyName
    }

    private fun cashAccountTitle(cashAccount: CashAccount): String {
        val languageTag = AppLanguage.getSelectedTag(requireContext())
        val accountName = cashAccount.displayName(languageTag)
        return cashAccount.bankAccountNumber.takeIf { it.isNotBlank() }?.let {
            "$accountName *${it.takeLast(4)}"
        } ?: accountName
    }

    private fun showBooleanChoiceDialog(
        title: String,
        currentValue: Boolean,
        trueLabel: String,
        falseLabel: String,
        onSelected: (Boolean) -> Unit
    ) {
        showChoiceDialog(
            title = title,
            labels = arrayOf(falseLabel, trueLabel),
            selectedIndex = if (currentValue) 1 else 0
        ) { index ->
            onSelected(index == 1)
        }
    }

    private fun showChoiceDialog(
        title: String,
        labels: Array<String>,
        selectedIndex: Int,
        onSelected: (Int) -> Unit
    ) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setSingleChoiceItems(labels, selectedIndex) { dialog, which ->
                onSelected(which)
                dialog.dismiss()
            }
            .show()
    }

    private fun showNumberChoiceDialog(
        title: String,
        min: Int,
        max: Int,
        currentValue: Int,
        onSelected: (Int) -> Unit
    ) {
        val picker = NumberPicker(requireContext()).apply {
            minValue = min
            maxValue = max
            wrapSelectorWheel = false
            value = currentValue.coerceIn(min, max)
        }
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setView(picker)
            .setNegativeButton(R.string.text_on_button_cancel, null)
            .setPositiveButton(R.string.text_on_button_submit) { _, _ ->
                onSelected(picker.value)
            }
            .show()
    }

    private fun showRecentCategoriesLimitDialog() {
        showCategoriesLimitDialog(
            titleRes = R.string.settings_recent_categories_limit,
            rangeRes = R.string.settings_recent_categories_limit_range,
            currentValue = recentCategoriesLimit,
            min = Constants.RECENT_CATEGORIES_MIN_LIMIT,
            max = Constants.RECENT_CATEGORIES_MAX_LIMIT
        ) { value ->
            recentCategoriesLimit = value
            updateRecentCategoriesSettingsValues()
            settingsViewModel.saveRecentCategoriesLimit(value)
        }
    }

    private fun showFrequentCategoriesLimitDialog() {
        showCategoriesLimitDialog(
            titleRes = R.string.settings_frequent_categories_limit,
            rangeRes = R.string.settings_frequent_categories_limit_range,
            currentValue = frequentCategoriesLimit,
            min = Constants.FREQUENT_CATEGORIES_MIN_LIMIT,
            max = Constants.FREQUENT_CATEGORIES_MAX_LIMIT
        ) { value ->
            frequentCategoriesLimit = value
            updateFrequentCategoriesSettingsValues()
            settingsViewModel.saveFrequentCategoriesLimit(value)
        }
    }

    private fun showCategoriesLimitDialog(
        titleRes: Int,
        rangeRes: Int,
        currentValue: Int,
        min: Int,
        max: Int,
        onSubmit: (Int) -> Unit
    ) {
        val padding = (20 * resources.displayMetrics.density).toInt()
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(currentValue.toString())
            selectAll()
            hint = getString(rangeRes)
        }
        val fields = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, 0, padding, 0)
            addView(TextView(requireContext()).apply {
                text = getString(rangeRes)
                textSize = 12f
            })
            addView(input)
        }
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(titleRes)
            .setView(fields)
            .setNegativeButton(R.string.text_on_button_cancel, null)
            .setPositiveButton(R.string.text_on_button_submit, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val value = input.text.toString().toIntOrNull()
                if (value == null || value !in min..max) {
                    input.error = getString(rangeRes)
                    return@setOnClickListener
                }
                onSubmit(value)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun showBackupPasswordDialog() {
        val padding = (20 * resources.displayMetrics.density).toInt()
        val password = passwordField(R.string.backup_password_hint)
        val repeatedPassword = passwordField(R.string.backup_password_repeat_hint)
        val fields = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, 0, padding, 0)
            addView(password)
            addView(repeatedPassword)
        }
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(R.string.backup_password_title)
            .setView(fields)
            .setNegativeButton(R.string.text_on_button_cancel, null)
            .setPositiveButton(R.string.backup_create_button, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val first = password.text.toString()
                val second = repeatedPassword.text.toString()
                when {
                    first.length < 8 -> password.error = getString(R.string.backup_password_too_short)
                    first != second -> repeatedPassword.error = getString(R.string.backup_password_mismatch)
                    else -> {
                        pendingBackupPassword?.fill('\u0000')
                        pendingBackupPassword = first.toCharArray()
                        password.text.clear()
                        repeatedPassword.text.clear()
                        dialog.dismiss()
                        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                        val version = requireContext().packageManager
                            .getPackageInfo(requireContext().packageName, 0)
                            .versionName ?: "unknown"
                        createBackupDocument.launch(
                            getString(R.string.backup_file_name, version, date)
                        )
                    }
                }
            }
        }
        dialog.show()
    }

    private fun passwordField(hintRes: Int) = EditText(requireContext()).apply {
        hint = getString(hintRes)
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
    }

    private fun showRestorePasswordDialog() {
        val password = passwordField(R.string.restore_password_hint)
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.restore_password_title)
            .setView(password)
            .setNegativeButton(R.string.text_on_button_cancel) { _, _ ->
                pendingRestoreUri = null
                password.text.clear()
            }
            .setPositiveButton(R.string.text_on_button_submit) { _, _ ->
                val uri = pendingRestoreUri
                pendingRestoreUri = null
                val secret = password.text.toString().toCharArray()
                password.text.clear()
                if (uri != null) stageRestore(uri, secret)
            }
            .show()
    }

    private fun stageRestore(uri: Uri, password: CharArray) {
        viewLifecycleOwner.lifecycleScope.launch {
            binding.restoreBackupButton.isEnabled = false
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    DatabaseRestoreManager.stageRestore(
                        requireContext().applicationContext,
                        uri,
                        password
                    )
                }
            }
            binding.restoreBackupButton.isEnabled = true
            if (result.isFailure) {
                message(getString(R.string.restore_failed))
                return@launch
            }
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.restore_ready_title)
                .setMessage(R.string.restore_ready_message)
                .setCancelable(false)
                .setPositiveButton(R.string.text_on_button_submit) { _, _ ->
                    android.os.Process.killProcess(android.os.Process.myPid())
                    exitProcess(0)
                }
                .show()
        }
    }

    private fun message(text: String) {
        Toast.makeText(requireContext(),text,Toast.LENGTH_LONG).show()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        when (arguments?.getString(ARG_SECTION)) {
            SECTION_QUICK_PAYMENT -> binding.quickPaymentBlock
            SECTION_QUICK_ACCESS -> binding.quickAccessBlock
            SECTION_APPLICATION -> binding.applicationBlock
            SECTION_CATEGORIES -> binding.categoriesBlock
            SECTION_JOURNAL -> binding.journalBlock
            SECTION_STARTUP -> binding.startupBlock
            SECTION_BACKUP -> binding.backupBlock
            SECTION_ABOUT -> binding.aboutBlock
            else -> null
        }?.let { section ->
            binding.settingsScroll.post {
                binding.settingsScroll.smoothScrollTo(0, section.top)
            }
        }
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        isRestoringSettingsViewState = false
    }

    override fun onResume() {
        super.onResume()
        if (::getVersionCode.isInitialized) {
            getVersionCode.completeDownloadedUpdateIfNeeded()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        pendingBackupPassword?.fill('\u0000')
        pendingBackupPassword = null
        pendingRestoreUri = null
        _binding = null
    }
}
