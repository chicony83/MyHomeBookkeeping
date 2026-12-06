package com.chico.myhomebookkeeping.ui.settings

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.db.dao.CashAccountDao
import com.chico.myhomebookkeeping.db.dao.CurrenciesDao
import com.chico.myhomebookkeeping.db.dataBase
import com.chico.myhomebookkeeping.db.entity.CashAccount
import com.chico.myhomebookkeeping.db.entity.Currencies
import com.chico.myhomebookkeeping.domain.CashAccountsUseCase
import com.chico.myhomebookkeeping.domain.CurrenciesUseCase
import com.chico.myhomebookkeeping.obj.AppLanguage
import com.chico.myhomebookkeeping.obj.AccountingMode
import com.chico.myhomebookkeeping.obj.CategoriesPanelsOrder
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.obj.FrequentCategoriesPanel
import com.chico.myhomebookkeeping.obj.QuickAccessPanel
import com.chico.myhomebookkeeping.obj.RecentCategoriesPanel
import com.chico.myhomebookkeeping.ui.paymentPackage.newMoneyMoving.QuickPaymentSettings

class SettingsViewModel(
    val app: Application
) : AndroidViewModel(app) {
    private val sharedPreferences =
        app.getSharedPreferences(Constants.SP_NAME, Context.MODE_PRIVATE)
    private val dbCurrencies: CurrenciesDao =
        dataBase.getDataBase(app.applicationContext).currenciesDao()
    private val dbCashAccount: CashAccountDao =
        dataBase.getDataBase(app.applicationContext).cashAccountDao()

    private val _appVersion = MutableLiveData<String>()
    val appVersion: LiveData<String>
        get() = _appVersion

    private val _quickPaymentSettings = MutableLiveData<QuickPaymentSettings>()
    val quickPaymentSettings: LiveData<QuickPaymentSettings>
        get() = _quickPaymentSettings

    private val _startFragment = MutableLiveData<String>()
    val startFragment: LiveData<String>
        get() = _startFragment

    private val _quickAccessItems = MutableLiveData<List<String>>()
    val quickAccessItems: LiveData<List<String>>
        get() = _quickAccessItems

    private val _categoriesPlusEnabled = MutableLiveData<Boolean>()
    val categoriesPlusEnabled: LiveData<Boolean>
        get() = _categoriesPlusEnabled

    private val _appLanguage = MutableLiveData<String>()
    val appLanguage: LiveData<String>
        get() = _appLanguage

    private val _journalCurrencyDisplayMode = MutableLiveData<String>()
    val journalCurrencyDisplayMode: LiveData<String>
        get() = _journalCurrencyDisplayMode

    private val _journalShowCurrency = MutableLiveData<Boolean>()
    val journalShowCurrency: LiveData<Boolean> get() = _journalShowCurrency

    private val _journalDateSeparatorsEnabled = MutableLiveData<Boolean>()
    val journalDateSeparatorsEnabled: LiveData<Boolean>
        get() = _journalDateSeparatorsEnabled

    private val _journalParentCategoryDisplayMode = MutableLiveData<String>()
    val journalParentCategoryDisplayMode: LiveData<String>
        get() = _journalParentCategoryDisplayMode

    private val _categoryUsageCountEnabled = MutableLiveData<Boolean>()
    val categoryUsageCountEnabled: LiveData<Boolean>
        get() = _categoryUsageCountEnabled

    private val _categoriesDisplayMode = MutableLiveData<String>()
    val categoriesDisplayMode: LiveData<String>
        get() = _categoriesDisplayMode

    private val _recentCategoriesPanelEnabled = MutableLiveData<Boolean>()
    val recentCategoriesPanelEnabled: LiveData<Boolean>
        get() = _recentCategoriesPanelEnabled

    private val _recentCategoriesLimit = MutableLiveData<Int>()
    val recentCategoriesLimit: LiveData<Int>
        get() = _recentCategoriesLimit

    private val _recentCategoriesPanelTitleEnabled = MutableLiveData<Boolean>()
    val recentCategoriesPanelTitleEnabled: LiveData<Boolean>
        get() = _recentCategoriesPanelTitleEnabled

    private val _recentCategoriesLabelsEnabled = MutableLiveData<Boolean>()
    val recentCategoriesLabelsEnabled: LiveData<Boolean>
        get() = _recentCategoriesLabelsEnabled

    private val _frequentCategoriesPanelEnabled = MutableLiveData<Boolean>()
    val frequentCategoriesPanelEnabled: LiveData<Boolean>
        get() = _frequentCategoriesPanelEnabled

    private val _frequentCategoriesLimit = MutableLiveData<Int>()
    val frequentCategoriesLimit: LiveData<Int>
        get() = _frequentCategoriesLimit

    private val _frequentCategoriesPanelTitleEnabled = MutableLiveData<Boolean>()
    val frequentCategoriesPanelTitleEnabled: LiveData<Boolean>
        get() = _frequentCategoriesPanelTitleEnabled

    private val _frequentCategoriesLabelsEnabled = MutableLiveData<Boolean>()
    val frequentCategoriesLabelsEnabled: LiveData<Boolean>
        get() = _frequentCategoriesLabelsEnabled

    init {
        val currentVersion = app.getString(R.string.current_version)
        val packageInfo = app.packageManager.getPackageInfo(app.packageName, 0)
        @Suppress("DEPRECATION")
        val versionCode = packageInfo.versionCode
        _appVersion.value = "$currentVersion ${packageInfo.versionName} ($versionCode)"
        _quickPaymentSettings.value = getQuickPaymentSettings()
        _startFragment.value = getStartFragment()
        _quickAccessItems.value = QuickAccessPanel.getKeys(sharedPreferences)
        _categoriesPlusEnabled.value = QuickAccessPanel.isCategoriesPlusEnabled(sharedPreferences)
        _appLanguage.value = AppLanguage.getSelectedTag(app.applicationContext)
        _journalCurrencyDisplayMode.value = getJournalCurrencyDisplayMode()
        _journalShowCurrency.value = getJournalShowCurrency()
        _journalDateSeparatorsEnabled.value = getJournalDateSeparatorsEnabled()
        _journalParentCategoryDisplayMode.value = getJournalParentCategoryDisplayMode()
        _categoryUsageCountEnabled.value = getCategoryUsageCountEnabled()
        _categoriesDisplayMode.value = getCategoriesDisplayMode()
        _recentCategoriesPanelEnabled.value = RecentCategoriesPanel.isEnabled(sharedPreferences)
        _recentCategoriesLimit.value = RecentCategoriesPanel.limit(sharedPreferences)
        _recentCategoriesPanelTitleEnabled.value =
            RecentCategoriesPanel.shouldShowTitle(sharedPreferences)
        _recentCategoriesLabelsEnabled.value =
            RecentCategoriesPanel.shouldShowLabels(sharedPreferences)
        _frequentCategoriesPanelEnabled.value = FrequentCategoriesPanel.isEnabled(sharedPreferences)
        _frequentCategoriesLimit.value = FrequentCategoriesPanel.limit(sharedPreferences)
        _frequentCategoriesPanelTitleEnabled.value =
            FrequentCategoriesPanel.shouldShowTitle(sharedPreferences)
        _frequentCategoriesLabelsEnabled.value =
            FrequentCategoriesPanel.shouldShowLabels(sharedPreferences)
    }

    fun saveQuickPaymentSettings(settings: QuickPaymentSettings) {
        sharedPreferences.edit()
            .putBoolean(
                Constants.QUICK_PAYMENT_CURRENCY_SELECTION_SCROLL,
                settings.isCurrencyScrollEnabled
            )
            .putBoolean(
                Constants.QUICK_PAYMENT_CASH_ACCOUNT_SELECTION_SCROLL,
                settings.isCashAccountScrollEnabled
            )
            .putBoolean(
                Constants.QUICK_PAYMENT_SHOW_CALCULATOR,
                settings.isCalculatorButtonVisible
            )
            .putString(Constants.QUICK_PAYMENT_AMOUNT_INPUT_MODE, settings.amountInputMode)
            .putInt(Constants.QUICK_PAYMENT_AMOUNT_WHOLE_DIGITS, settings.amountWholeDigits)
            .putInt(Constants.QUICK_PAYMENT_AMOUNT_FRACTION_DIGITS, settings.amountFractionDigits)
            .apply()
        _quickPaymentSettings.value = settings
    }

    fun getPageSwipeSpeedLevel(): Int = sharedPreferences.getInt(
        Constants.PAGE_SWIPE_SPEED_LEVEL,
        Constants.PAGE_SWIPE_SPEED_DEFAULT_LEVEL
    ).coerceIn(1, Constants.PAGE_SWIPE_SPEED_LEVEL_COUNT)

    fun savePageSwipeSpeedLevel(level: Int) {
        sharedPreferences.edit()
            .putInt(
                Constants.PAGE_SWIPE_SPEED_LEVEL,
                level.coerceIn(1, Constants.PAGE_SWIPE_SPEED_LEVEL_COUNT)
            )
            .apply()
    }

    fun saveStartFragment(startFragment: String) {
        sharedPreferences.edit()
            .putString(Constants.START_FRAGMENT, startFragment)
            .apply()
        _startFragment.value = startFragment
    }

    fun saveQuickAccessItems(items: List<String>) {
        items.firstOrNull { it == "categories" || it == "categories_plus" }?.let { categoryKey ->
            val enabled = categoryKey == "categories_plus"
            sharedPreferences.edit()
                .putBoolean(Constants.QUICK_ACCESS_CATEGORIES_PLUS_ENABLED, enabled)
                .apply()
            _categoriesPlusEnabled.value = enabled
        }
        QuickAccessPanel.saveKeys(sharedPreferences, items)
        _quickAccessItems.value = QuickAccessPanel.getKeys(sharedPreferences)
    }

    fun saveCategoriesPlusEnabled(enabled: Boolean) {
        QuickAccessPanel.setCategoriesPlusEnabled(sharedPreferences, enabled)
        _categoriesPlusEnabled.value = QuickAccessPanel.isCategoriesPlusEnabled(sharedPreferences)
        _quickAccessItems.value = QuickAccessPanel.getKeys(sharedPreferences)
    }

    fun saveAppLanguage(languageTag: String) {
        AppLanguage.saveSelectedTag(app.applicationContext, languageTag)
        _appLanguage.value = AppLanguage.getSelectedTag(app.applicationContext)
    }

    fun saveJournalCurrencyDisplayMode(displayMode: String) {
        sharedPreferences.edit()
            .putString(Constants.JOURNAL_CURRENCY_DISPLAY_MODE, displayMode)
            .apply()
        _journalCurrencyDisplayMode.value = getJournalCurrencyDisplayMode()
    }

    fun saveJournalShowCurrency(enabled: Boolean) {
        sharedPreferences.edit().putBoolean(Constants.JOURNAL_SHOW_CURRENCY, enabled).apply()
        _journalShowCurrency.value = enabled
    }

    fun saveJournalDateSeparatorsEnabled(isEnabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(Constants.JOURNAL_SHOW_DATE_SEPARATORS, isEnabled)
            .apply()
        _journalDateSeparatorsEnabled.value = getJournalDateSeparatorsEnabled()
    }

    fun saveJournalParentCategoryDisplayMode(displayMode: String) {
        sharedPreferences.edit()
            .putString(Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_MODE, displayMode)
            .apply()
        _journalParentCategoryDisplayMode.value = getJournalParentCategoryDisplayMode()
    }

    fun saveCategoryUsageCountEnabled(isEnabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(Constants.CATEGORIES_SHOW_USAGE_COUNT, isEnabled)
            .apply()
        _categoryUsageCountEnabled.value = getCategoryUsageCountEnabled()
    }

    fun saveCategoriesDisplayMode(displayMode: String) {
        sharedPreferences.edit()
            .putString(Constants.CATEGORIES_DISPLAY_MODE, displayMode)
            .apply()
        _categoriesDisplayMode.value = getCategoriesDisplayMode()
    }

    fun saveRecentCategoriesPanelEnabled(isEnabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(Constants.RECENT_CATEGORIES_PANEL_ENABLED, isEnabled)
            .apply()
        if (isEnabled) {
            CategoriesPanelsOrder.moveToBottom(sharedPreferences, Constants.CATEGORIES_PANEL_RECENT)
        }
        _recentCategoriesPanelEnabled.value = RecentCategoriesPanel.isEnabled(sharedPreferences)
    }

    fun saveRecentCategoriesLimit(limit: Int) {
        sharedPreferences.edit()
            .putInt(
                Constants.RECENT_CATEGORIES_LIMIT,
                limit.coerceIn(
                    Constants.RECENT_CATEGORIES_MIN_LIMIT,
                    Constants.RECENT_CATEGORIES_MAX_LIMIT
                )
            )
            .apply()
        _recentCategoriesLimit.value = RecentCategoriesPanel.limit(sharedPreferences)
    }

    fun saveRecentCategoriesPanelTitleEnabled(isEnabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(Constants.RECENT_CATEGORIES_PANEL_SHOW_TITLE, isEnabled)
            .apply()
        _recentCategoriesPanelTitleEnabled.value =
            RecentCategoriesPanel.shouldShowTitle(sharedPreferences)
    }

    fun saveRecentCategoriesLabelsEnabled(isEnabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(Constants.RECENT_CATEGORIES_SHOW_LABELS, isEnabled)
            .apply()
        _recentCategoriesLabelsEnabled.value =
            RecentCategoriesPanel.shouldShowLabels(sharedPreferences)
    }

    fun saveFrequentCategoriesPanelEnabled(isEnabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(Constants.FREQUENT_CATEGORIES_PANEL_ENABLED, isEnabled)
            .apply()
        if (isEnabled) {
            CategoriesPanelsOrder.moveToBottom(
                sharedPreferences,
                Constants.CATEGORIES_PANEL_FREQUENT
            )
        }
        _frequentCategoriesPanelEnabled.value =
            FrequentCategoriesPanel.isEnabled(sharedPreferences)
    }

    fun saveFrequentCategoriesLimit(limit: Int) {
        sharedPreferences.edit()
            .putInt(
                Constants.FREQUENT_CATEGORIES_LIMIT,
                limit.coerceIn(
                    Constants.FREQUENT_CATEGORIES_MIN_LIMIT,
                    Constants.FREQUENT_CATEGORIES_MAX_LIMIT
                )
            )
            .apply()
        _frequentCategoriesLimit.value = FrequentCategoriesPanel.limit(sharedPreferences)
    }

    fun saveFrequentCategoriesPanelTitleEnabled(isEnabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(Constants.FREQUENT_CATEGORIES_PANEL_SHOW_TITLE, isEnabled)
            .apply()
        _frequentCategoriesPanelTitleEnabled.value =
            FrequentCategoriesPanel.shouldShowTitle(sharedPreferences)
    }

    fun saveFrequentCategoriesLabelsEnabled(isEnabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(Constants.FREQUENT_CATEGORIES_SHOW_LABELS, isEnabled)
            .apply()
        _frequentCategoriesLabelsEnabled.value =
            FrequentCategoriesPanel.shouldShowLabels(sharedPreferences)
    }

    suspend fun getAllCurrencies(): List<Currencies> {
        return CurrenciesUseCase.getAllCurrenciesSortNameAsc(dbCurrencies)
    }

    suspend fun getAllCashAccounts(): List<CashAccount> {
        return CashAccountsUseCase.getAllCashAccountsSortNameAsc(dbCashAccount)
    }

    suspend fun getDefaultCurrency(): Currencies? {
        return CurrenciesUseCase.getDefaultCurrency(dbCurrencies)
    }

    suspend fun getDefaultCashAccount(): CashAccount? {
        return CashAccountsUseCase.getDefaultCashAccount(dbCashAccount)
    }

    suspend fun setDefaultCurrency(currency: Currencies) {
        currency.currencyId?.let { CurrenciesUseCase.setDefaultCurrency(dbCurrencies, it) }
    }

    suspend fun setDefaultCashAccount(cashAccount: CashAccount) {
        cashAccount.cashAccountId?.let { CashAccountsUseCase.setDefaultCashAccount(dbCashAccount, it) }
    }

    private fun getQuickPaymentSettings(): QuickPaymentSettings {
        return QuickPaymentSettings(
            isCurrencyScrollEnabled = sharedPreferences.getBoolean(
                Constants.QUICK_PAYMENT_CURRENCY_SELECTION_SCROLL,
                Constants.QUICK_PAYMENT_DEFAULT_CURRENCY_SELECTION_SCROLL
            ),
            isCashAccountScrollEnabled = sharedPreferences.getBoolean(
                Constants.QUICK_PAYMENT_CASH_ACCOUNT_SELECTION_SCROLL,
                Constants.QUICK_PAYMENT_DEFAULT_CASH_ACCOUNT_SELECTION_SCROLL
            ),
            isCalculatorButtonVisible = sharedPreferences.getBoolean(
                Constants.QUICK_PAYMENT_SHOW_CALCULATOR,
                true
            ),
            amountInputMode = sharedPreferences.getString(
                Constants.QUICK_PAYMENT_AMOUNT_INPUT_MODE,
                Constants.QUICK_PAYMENT_AMOUNT_INPUT_DIGITS
            )?.takeIf { it.isNotBlank() } ?: Constants.QUICK_PAYMENT_AMOUNT_INPUT_DIGITS,
            amountWholeDigits = sharedPreferences.getInt(
                Constants.QUICK_PAYMENT_AMOUNT_WHOLE_DIGITS,
                Constants.QUICK_PAYMENT_AMOUNT_DEFAULT_WHOLE_DIGITS
            ).coerceIn(1, 9),
            amountFractionDigits = sharedPreferences.getInt(
                Constants.QUICK_PAYMENT_AMOUNT_FRACTION_DIGITS,
                Constants.QUICK_PAYMENT_AMOUNT_DEFAULT_FRACTION_DIGITS
            ).coerceIn(0, 4)
        )
    }

    private fun getStartFragment(): String {
        return sharedPreferences.getString(
            Constants.START_FRAGMENT,
            Constants.START_FRAGMENT_FAST_PAYMENTS
        ) ?: Constants.START_FRAGMENT_FAST_PAYMENTS
    }

    private fun getJournalCurrencyDisplayMode(): String {
        return sharedPreferences.getString(
            Constants.JOURNAL_CURRENCY_DISPLAY_MODE,
            Constants.JOURNAL_CURRENCY_DISPLAY_NAME
        )?.takeIf(::isSupportedJournalCurrencyDisplayMode)
            ?: Constants.JOURNAL_CURRENCY_DISPLAY_NAME
    }

    private fun getJournalShowCurrency(): Boolean = sharedPreferences.getBoolean(
        Constants.JOURNAL_SHOW_CURRENCY,
        AccountingMode.get(app.applicationContext).showJournalCurrencyByDefault
    )

    private fun getJournalDateSeparatorsEnabled(): Boolean {
        return sharedPreferences.getBoolean(Constants.JOURNAL_SHOW_DATE_SEPARATORS, true)
    }

    private fun getJournalParentCategoryDisplayMode(): String {
        return sharedPreferences.getString(
            Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_MODE,
            Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_ICON_WITH_LABEL
        )?.takeIf(::isSupportedJournalParentCategoryDisplayMode)
            ?: Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_ICON_WITH_LABEL
    }

    private fun getCategoryUsageCountEnabled(): Boolean {
        return sharedPreferences.getBoolean(
            Constants.CATEGORIES_SHOW_USAGE_COUNT,
            AccountingMode.get(app.applicationContext).showCategoryUsageCountByDefault
        )
    }

    private fun getCategoriesDisplayMode(): String {
        return sharedPreferences.getString(
            Constants.CATEGORIES_DISPLAY_MODE,
            Constants.CATEGORIES_DISPLAY_MODE_LIST
        )?.takeIf {
            it == Constants.CATEGORIES_DISPLAY_MODE_LIST ||
                it == Constants.CATEGORIES_DISPLAY_MODE_GRID
        } ?: Constants.CATEGORIES_DISPLAY_MODE_LIST
    }

    private fun isSupportedJournalCurrencyDisplayMode(displayMode: String): Boolean {
        return displayMode == Constants.JOURNAL_CURRENCY_DISPLAY_NAME ||
            displayMode == Constants.JOURNAL_CURRENCY_DISPLAY_SHORT_NAME ||
            displayMode == Constants.JOURNAL_CURRENCY_DISPLAY_ISO
    }

    private fun isSupportedJournalParentCategoryDisplayMode(displayMode: String): Boolean {
        return displayMode == Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_ICON ||
            displayMode == Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_ICON_WITH_LABEL ||
            displayMode == Constants.JOURNAL_PARENT_CATEGORY_DISPLAY_LABEL
    }
}
