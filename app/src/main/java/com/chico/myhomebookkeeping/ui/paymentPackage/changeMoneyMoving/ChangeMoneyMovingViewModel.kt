package com.chico.myhomebookkeeping.ui.paymentPackage.changeMoneyMoving

import android.app.Application
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.chico.myhomebookkeeping.checks.ModelCheck
import com.chico.myhomebookkeeping.sp.GetSP
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.db.dao.CashAccountDao
import com.chico.myhomebookkeeping.db.dao.CategoryDao
import com.chico.myhomebookkeeping.db.dao.CurrenciesDao
import com.chico.myhomebookkeeping.db.dao.MoneyMovementDao
import com.chico.myhomebookkeeping.db.dao.ParentCategoriesDao
import com.chico.myhomebookkeeping.db.dataBase
import com.chico.myhomebookkeeping.db.entity.CashAccount
import com.chico.myhomebookkeeping.db.entity.Categories
import com.chico.myhomebookkeeping.db.entity.Currencies
import com.chico.myhomebookkeeping.db.entity.MoneyMovement
import com.chico.myhomebookkeeping.domain.*
import com.chico.myhomebookkeeping.helpers.displayName
import com.chico.myhomebookkeeping.helpers.ParentCategoryHelper
import com.chico.myhomebookkeeping.obj.AppLanguage
import com.chico.myhomebookkeeping.obj.PaymentTypeIds
import com.chico.myhomebookkeeping.obj.RecentCategoriesPanel
import com.chico.myhomebookkeeping.sp.SetSP
import com.chico.myhomebookkeeping.ui.paymentPackage.newMoneyMoving.QuickPaymentSettings
import com.chico.myhomebookkeeping.utils.launchIo
import com.chico.myhomebookkeeping.utils.launchUi
import com.chico.myhomebookkeeping.utils.parseTimeFromMillis
import com.chico.myhomebookkeeping.utils.parseTimeToMillis
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.util.*

class ChangeMoneyMovingViewModel(
    val app: Application
) : AndroidViewModel(app) {

    private val argsIdMoneyMovingForChange = Constants.ARGS_CHANGE_PAYMENT_ID
    private val argsDateTimeChangeKey = Constants.ARGS_CHANGE_PAYMENT_DATE_TIME_KEY
    private val argsCashAccountChangeKey = Constants.ARGS_CHANGE_PAYMENT_CASH_ACCOUNT_KEY
    private val argsCurrencyChangeKey = Constants.ARGS_CHANGE_PAYMENT_CURRENCY_KEY
    private val argsCategoryChangeKey = Constants.ARGS_CHANGE_PAYMENT_CATEGORY_KEY
    private val argsDescriptionChangeKey = Constants.ARGS_CHANGE_PAYMENT_DESCRIPTION_KEY
    private val argsAmountChangeKey = Constants.ARGS_CHANGE_PAYMENT_AMOUNT_KEY

    private val minusOneInt = Constants.MINUS_ONE_VAL_INT
    private val minusOneLong = Constants.MINUS_ONE_VAL_LONG
    private val textEmpty = Constants.TEXT_EMPTY

    private var dataTimeSPLong: Long = minusOneLong
    private var cashAccountSPInt: Int = minusOneInt
    private var currencySPInt: Int = minusOneInt
    private var categorySPInt: Int = minusOneInt
    private var descriptionSPString: String = textEmpty
    private var amountSPDouble: Double = minusOneInt.toDouble()

    private val spName = Constants.SP_NAME
    private val modelCheck = ModelCheck()
    private val sharedPreferences: SharedPreferences =
        app.getSharedPreferences(spName, MODE_PRIVATE)

    private val getSP = GetSP(sharedPreferences)
    private val setSP = SetSP(spEditor = sharedPreferences.edit())

    private var idMoneyMovingForChangeLong: Long = minusOneLong

    private val dbMoneyMovement: MoneyMovementDao =
        dataBase.getDataBase(app.applicationContext).moneyMovementDao()
    private val dbCashAccount: CashAccountDao =
        dataBase.getDataBase(app.applicationContext).cashAccountDao()
    private val dbCurrencies: CurrenciesDao =
        dataBase.getDataBase(app.applicationContext).currenciesDao()
    private val dbCategory: CategoryDao =
        dataBase.getDataBase(app.applicationContext).categoryDao()
    private val dbParentCategory: ParentCategoriesDao =
        dataBase.getDataBase(app.applicationContext).parentCategoriesDao()


    private val _dateTime = MutableLiveData<String>()
    val dataTime: LiveData<String>
        get() = _dateTime

    private var date: Long = 0
    private var time: Long = 0

    private val _selectedCurrency = MutableLiveData<Currencies>()
    val selectedCurrency: LiveData<Currencies>
        get() = _selectedCurrency

    private val _selectedCashAccount = MutableLiveData<CashAccount>()
    val selectedCashAccount: LiveData<CashAccount>
        get() = _selectedCashAccount

    private val _selectedCategory = MutableLiveData<Categories>()
    val selectedCategory: LiveData<Categories>
        get() = _selectedCategory

    private val _amountMoney = MutableLiveData<String?>()
    val amountMoney: LiveData<String?>
        get() = _amountMoney

    private val _descriptionText = MutableLiveData<String?>()
    val descriptionText: LiveData<String?>
        get() = _descriptionText

    private val _quickPaymentSettings = MutableLiveData<QuickPaymentSettings>()
    val quickPaymentSettings: LiveData<QuickPaymentSettings>
        get() = _quickPaymentSettings

    fun getPaymentForChange() {
        _quickPaymentSettings.value = getQuickPaymentSettings()
        idMoneyMovingForChangeLong = getIdPaymentForChange()
        if (modelCheck.isPositiveValue(idMoneyMovingForChangeLong)) {
            launchIo {
                getMoneyMovement()
            }
        }
    }

    private suspend fun getMoneyMovement() = coroutineScope {
        val moneyMovement =
            async {
                MoneyMovingUseCase
                    .getOneMoneyMoving(
                        dbMoneyMovement, idMoneyMovingForChangeLong
                    )
            }

        postDateTime(moneyMovement.await())
        postCashAccount(moneyMovement.await())
        postCategory(moneyMovement.await())
        postCurrency(moneyMovement.await())
        postDescription(moneyMovement.await())
        postAmount(moneyMovement.await())
    }

    private fun postDateTime(moneyMovement: MoneyMovement?) {
        launchUi {
            var postingDateTime = ""
            Log.i("TAG", " dataTimeLong = $dataTimeSPLong")
            if (modelCheck.isPositiveValue(dataTimeSPLong)) {
                postingDateTime = dataTimeSPLong.parseTimeFromMillis()
            }
            if (!modelCheck.isPositiveValue(dataTimeSPLong)) {
                postingDateTime =
                    moneyMovement?.timeStamp?.parseTimeFromMillis() ?: "select date/time"
            }

//            messageLog(postingDateTime)
            _dateTime.postValue(postingDateTime)
        }
    }

    private fun messageLog(text: String) {
        Log.i("TAG", " WTF $text")
    }

    private suspend fun postCategory(moneyMovement: MoneyMovement?) {
        launchUi {
            val postingId: Int = if (modelCheck.isPositiveValue(categorySPInt)) {
                categorySPInt
            } else {
                moneyMovement?.category ?: 0
            }
            if (!modelCheck.isPositiveValue(postingId)) return@launchUi
            _selectedCategory.postValue(
                CategoriesUseCase.getOneCategory(
                    dbCategory,
                    postingId
                )
            )
        }
    }

    private suspend fun postCashAccount(moneyMovement: MoneyMovement?) {
        val postingId: Int = if (modelCheck.isPositiveValue(cashAccountSPInt)) {
            cashAccountSPInt
        } else {
            moneyMovement?.cashAccount ?: 0
        }
        _selectedCashAccount.postValue(
            CashAccountsUseCase.getOneCashAccountById(
                dbCashAccount,
                postingId
            )
        )
    }

    private suspend fun postCurrency(moneyMovement: MoneyMovement?) {
        val postingId: Int = if (modelCheck.isPositiveValue(currencySPInt)) {
            currencySPInt
        } else {
            moneyMovement?.currency ?: 0
        }
        _selectedCurrency.postValue(
            CurrenciesUseCase.getOneCurrency(
                dbCurrencies,
                postingId
            )
        )
    }

    private fun postDescription(moneyMovement: MoneyMovement?) {
        val postingValue = if (descriptionSPString.isNotEmpty()) {
            descriptionSPString
        } else {
            moneyMovement?.description
        }
        _descriptionText.postValue(postingValue)
    }

    private fun postAmount(moneyMovement: MoneyMovement?) {
        val postingValue = if (modelCheck.isPositiveValue(amountSPDouble)) {
            amountSPDouble
        } else {
            moneyMovement?.amount
        }
        _amountMoney.postValue(postingValue.toString())
    }

    private fun getIdPaymentForChange(): Long {
        return getSP.getLong(argsIdMoneyMovingForChange)
    }

    fun currentPaymentId(): Long = idMoneyMovingForChangeLong
    fun currentPaymentTimestamp(): Long = _dateTime.value?.parseTimeToMillis() ?: System.currentTimeMillis()

    fun setDate(it: Long?) {
        date = it ?: 0
    }

    fun setTime(hour: Int, minute: Int) {
        val timeZone: Int = getTZ()
        time = (((hour * 60 * 60 * 1000) - timeZone).toLong()) + ((minute * 60 * 1000).toLong())
    }

    private fun getTZ(): Int {
        return TimeZone.getDefault().getOffset(System.currentTimeMillis())
    }

    fun setDateTimeOnButton() {
        val dateTime: String = (date + time).parseTimeFromMillis()
        _dateTime.postValue(dateTime)
    }

    fun saveDataToSp(amount: Double, description: String) {
        with(setSP) {
            saveToSP(argsIdMoneyMovingForChange, idMoneyMovingForChangeLong)
            saveToSP(argsDateTimeChangeKey, _dateTime.value.toString().parseTimeToMillis())
            saveToSP(argsCashAccountChangeKey, _selectedCashAccount.value?.cashAccountId ?: -1)
            saveToSP(argsCurrencyChangeKey, _selectedCurrency.value?.currencyId ?: -1)
            saveToSP(argsCategoryChangeKey, _selectedCategory.value?.categoriesId ?: -1)
            saveToSP(argsDescriptionChangeKey, description)
            saveToSP(argsAmountChangeKey, amount.toString())
        }
    }

    fun getSPForChangeMoneyMovingLine() {
//        idMoneyMovingForChangeLong = getSP.getLong(argsDateTimeChangeKey)
        dataTimeSPLong = getSP.getLong(argsDateTimeChangeKey)
        cashAccountSPInt = getSP.getInt(argsCashAccountChangeKey)
        currencySPInt = getSP.getInt(argsCurrencyChangeKey)
        categorySPInt = getSP.getInt(argsCategoryChangeKey)
        descriptionSPString = getSP.getString(argsDescriptionChangeKey).toString()
        amountSPDouble = getSP.getString(argsAmountChangeKey)?.toDoubleOrNull()
            ?: minusOneInt.toDouble()
    }

    fun selectCurrency(currency: Currencies) {
        _selectedCurrency.value = currency
    }

    fun selectCashAccount(cashAccount: CashAccount) {
        _selectedCashAccount.value = cashAccount
    }

    suspend fun getAllCurrencies(): List<Currencies> {
        return CurrenciesUseCase.getAllCurrenciesSortNameAsc(dbCurrencies)
    }

    suspend fun getAllCashAccounts(): List<CashAccount> {
        return CashAccountsUseCase.getAllCashAccountsSortNameAsc(dbCashAccount)
    }

    suspend fun getSelectedCategoryDisplayName(category: Categories): String {
        val languageTag = AppLanguage.getSelectedTag(app.applicationContext)
        val parentCategoryName = category.parentCategoryId
            ?.takeIf { it > 0 }
            ?.let {
                ParentCategoriesUseCase.getSelectedParentCategory(dbParentCategory, it)
                    .displayName(languageTag)
            }

        return ParentCategoryHelper.getCategoryDisplayName(
            parentCategoryName,
            category.displayName(languageTag)
        ) ?: category.displayName(languageTag)
    }

    private fun getQuickPaymentSettings(): QuickPaymentSettings {
        return QuickPaymentSettings(
            isCurrencyScrollEnabled = getSP.getBoolean(
                Constants.QUICK_PAYMENT_CURRENCY_SELECTION_SCROLL,
                Constants.QUICK_PAYMENT_DEFAULT_CURRENCY_SELECTION_SCROLL
            ),
            isCashAccountScrollEnabled = getSP.getBoolean(
                Constants.QUICK_PAYMENT_CASH_ACCOUNT_SELECTION_SCROLL,
                Constants.QUICK_PAYMENT_DEFAULT_CASH_ACCOUNT_SELECTION_SCROLL
            ),
            isCalculatorButtonVisible = getSP.getBooleanElseReturnTrue(
                Constants.QUICK_PAYMENT_SHOW_CALCULATOR
            ),
            amountInputMode = getSP.getString(Constants.QUICK_PAYMENT_AMOUNT_INPUT_MODE)
                ?.takeIf { it.isNotBlank() }
                ?: Constants.QUICK_PAYMENT_AMOUNT_INPUT_DIGITS,
            amountWholeDigits = getSP.getInt(Constants.QUICK_PAYMENT_AMOUNT_WHOLE_DIGITS)
                .takeIf { it > 0 }
                ?: Constants.QUICK_PAYMENT_AMOUNT_DEFAULT_WHOLE_DIGITS,
            amountFractionDigits = getSP.getInt(Constants.QUICK_PAYMENT_AMOUNT_FRACTION_DIGITS)
                .takeIf { it >= 0 }
                ?: Constants.QUICK_PAYMENT_AMOUNT_DEFAULT_FRACTION_DIGITS
        )
    }

    suspend fun changeMoneyMovementInDB(amount: Double, description: String): Int {
        val dateTimeVal = _dateTime.value?.parseTimeToMillis() ?: 0
        val oldMoneyMovement = MoneyMovingUseCase.getOneMoneyMoving(
            dbMoneyMovement,
            idMoneyMovingForChangeLong
        )
        val newCategoryId = _selectedCategory.value?.categoriesId
        val newPaymentTypeId = getPaymentTypeId()
        messageLog("amount = $amount")
        val result = ChangeMoneyMovingUseCase.changeMoneyMovingLine(
            db = dbMoneyMovement,
            id = idMoneyMovingForChangeLong,
            dateTime = dateTimeVal,
            cashAccountId = _selectedCashAccount.value?.cashAccountId ?: 0,
            categoryId = newCategoryId ?: 0,
            paymentTypeId = newPaymentTypeId,
            currencyId = _selectedCurrency.value?.currencyId ?: 0,
            amount = amount,
            description = description
        )
        if (result > 0 && oldMoneyMovement?.category != newCategoryId) {
            oldMoneyMovement?.category
                ?.takeIf { isUsageCountedCategory(oldMoneyMovement.paymentTypeId, it) }
                ?.let { CategoriesUseCase.decrementUsageCount(dbCategory, it) }
            newCategoryId
                ?.takeIf { isUsageCountedCategory(newPaymentTypeId, it) }
                ?.let {
                    CategoriesUseCase.incrementUsageCount(dbCategory, it)
                    RecentCategoriesPanel.record(sharedPreferences, it)
                }
        }
        return result
    }

    private fun getPaymentTypeId(): Int {
        return if (_selectedCategory.value?.isIncome == true) {
            PaymentTypeIds.INCOME
        } else {
            PaymentTypeIds.SPENDING
        }
    }

    suspend fun deleteLine(): Int {
        val oldMoneyMovement = MoneyMovingUseCase.getOneMoneyMoving(
            dbMoneyMovement,
            idMoneyMovingForChangeLong
        )
        val result = ChangeMoneyMovingUseCase.deleteLine(dbMoneyMovement, idMoneyMovingForChangeLong)
        if (result > 0) {
            oldMoneyMovement?.category
                ?.takeIf { isUsageCountedCategory(oldMoneyMovement.paymentTypeId, it) }
                ?.let { CategoriesUseCase.decrementUsageCount(dbCategory, it) }
        }
        return result
    }

    private suspend fun isUsageCountedCategory(paymentTypeId: Int, categoryId: Int): Boolean {
        val category = CategoriesUseCase.getOneCategory(dbCategory, categoryId) ?: return false
        return (paymentTypeId == PaymentTypeIds.INCOME || paymentTypeId == PaymentTypeIds.SPENDING) &&
            category.categoryName != TRANSFER_FEE_CATEGORY_NAME
    }

    companion object {
        private const val TRANSFER_FEE_CATEGORY_NAME = "Transfer fee"
    }
}
