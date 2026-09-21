package com.chico.myhomebookkeeping

import android.app.Application
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.chico.myhomebookkeeping.db.dataBase
import com.chico.myhomebookkeeping.db.entity.Currencies
import com.chico.myhomebookkeeping.obj.AccountingMode
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.ui.firstLaunch.FirstLaunchState
import com.chico.myhomebookkeeping.ui.firstLaunch.FirstLaunchStateManager
import com.chico.myhomebookkeeping.ui.firstLaunch.FirstLaunchViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FirstLaunchStateManagerInstrumentedTest {
    private val context by lazy {
        InstrumentationRegistry.getInstrumentation().targetContext
    }
    private val preferences by lazy {
        context.getSharedPreferences(Constants.SP_NAME, Context.MODE_PRIVATE)
    }

    @Before
    fun resetAppState() {
        context.deleteDatabase(DATABASE_NAME)
        preferences.edit().clear().commit()
    }

    @After
    fun cleanUpAppState() {
        context.deleteDatabase(DATABASE_NAME)
        preferences.edit().clear().commit()
    }

    @Test
    fun newInstallationStartsWithLanguageSelection() {
        assertEquals(
            FirstLaunchState.FIRST_START,
            FirstLaunchStateManager.prepareForLaunch(context, isColdStart = true)
        )

        assertTrue(FirstLaunchStateManager.shouldOpenSetup(context))
        assertEquals(FirstLaunchState.FIRST_START, FirstLaunchStateManager.getState(context))
        assertFalse(preferences.getBoolean(Constants.IS_FIRST_LAUNCH, false))
    }

    @Test
    fun completedLanguageSelectionOpensUsageModeWithoutStartingFullSetup() {
        FirstLaunchStateManager.prepareForLaunch(context, isColdStart = true)

        FirstLaunchStateManager.completeLanguageSelection(context)

        assertEquals(
            FirstLaunchState.COMPLETED,
            FirstLaunchStateManager.getState(context)
        )
        assertFalse(FirstLaunchStateManager.shouldOpenSetup(context))
        assertFalse(preferences.getBoolean(Constants.IS_FIRST_LAUNCH, true))
        assertEquals(
            Constants.START_FRAGMENT_JOURNAL,
            preferences.getString(Constants.START_FRAGMENT, null)
        )
        assertTrue(FirstLaunchStateManager.isUsageModeDialogPending(context))
        assertFalse(FirstLaunchStateManager.isSetupInProgress(context))
    }

    @Test
    fun languageSelectedStateFromPreviousBuildCompletesInstallation() = runBlocking {
        preferences.edit()
            .putString(
                Constants.FIRST_LAUNCH_STATE,
                FirstLaunchState.LANGUAGE_SELECTED.name
            )
            .commit()
        addCurrencyToDatabase()

        assertEquals(
            FirstLaunchState.COMPLETED,
            FirstLaunchStateManager.prepareForLaunch(context, isColdStart = true)
        )
        assertFalse(FirstLaunchStateManager.shouldOpenSetup(context))
        assertTrue(FirstLaunchStateManager.isUsageModeDialogPending(context))

        val database = dataBase.getDataBase(context)
        try {
            assertEquals(1, database.currenciesDao().getCurrenciesCount())
        } finally {
            database.close()
        }
    }

    @Test
    fun simpleAccountingModeIsKeptAfterSetupCompletion() {
        FirstLaunchStateManager.completeLanguageSelection(context)
        FirstLaunchStateManager.beginSetup(context, AccountingMode.SIMPLE)

        assertEquals(AccountingMode.SIMPLE, AccountingMode.get(context))
        assertTrue(FirstLaunchStateManager.isSetupInProgress(context))
        assertFalse(FirstLaunchStateManager.isUsageModeDialogPending(context))

        FirstLaunchStateManager.completeSetup(context)

        assertEquals(AccountingMode.SIMPLE, AccountingMode.get(context))
        assertFalse(FirstLaunchStateManager.isSetupInProgress(context))
    }

    @Test
    fun emptySetupCreatesOnlyTechnicalIconDictionaries() = runBlocking {
        FirstLaunchStateManager.completeLanguageSelection(context)
        FirstLaunchStateManager.beginSetup(context, AccountingMode.FULL)

        FirstLaunchViewModel(context.applicationContext as Application)
            .completeCleanTransferInstall()

        val database = dataBase.getDataBase(context)
        try {
            assertEquals(0, database.currenciesDao().getCurrenciesCount())
            assertEquals(0, database.cashAccountDao().getCashAccountsCount())
            assertEquals(0, database.categoryDao().getCategoriesCount())
            assertTrue(database.parentCategoriesDao().getAllParentCategoriesSortNameAsc().isEmpty())
            assertEquals(4, database.iconCategoryDao().getAllIconCategories().size)
            assertTrue(database.iconResourcesDao().getListIcons().isNotEmpty())
        } finally {
            database.close()
        }
        assertFalse(FirstLaunchStateManager.isSetupInProgress(context))
        assertFalse(FirstLaunchStateManager.isUsageModeDialogPending(context))
        assertTrue(preferences.getBoolean(Constants.CLEAN_INSTALL_MESSAGE_PENDING, false))
        assertEquals(
            Constants.START_FRAGMENT_JOURNAL,
            preferences.getString(Constants.START_FRAGMENT, null)
        )
    }

    @Test
    fun interruptedFullSetupReturnsToDialogOverJournal() = runBlocking {
        preferences.edit()
            .putString(Constants.FIRST_LAUNCH_STATE, FirstLaunchState.COMPLETED.name)
            .putBoolean(Constants.IS_FIRST_LAUNCH, false)
            .putBoolean(Constants.FIRST_LAUNCH_SETUP_IN_PROGRESS, true)
            .putString(Constants.ACCOUNTING_MODE, AccountingMode.FULL.name)
            .putString(Constants.START_FRAGMENT, Constants.START_FRAGMENT_CATEGORIES)
            .putString(Constants.APP_LANGUAGE, Constants.APP_LANGUAGE_RUSSIAN)
            .commit()
        addCurrencyToDatabase()

        FirstLaunchStateManager.prepareForLaunch(context, isColdStart = true)

        assertFalse(context.getDatabasePath(DATABASE_NAME).exists())
        assertFalse(preferences.contains(Constants.ACCOUNTING_MODE))
        assertEquals(
            Constants.START_FRAGMENT_JOURNAL,
            preferences.getString(Constants.START_FRAGMENT, null)
        )
        assertEquals(
            Constants.APP_LANGUAGE_RUSSIAN,
            preferences.getString(Constants.APP_LANGUAGE, null)
        )
        assertEquals(
            FirstLaunchState.COMPLETED,
            FirstLaunchStateManager.getState(context)
        )
        assertTrue(FirstLaunchStateManager.isUsageModeDialogPending(context))
        assertFalse(FirstLaunchStateManager.isSetupInProgress(context))
    }

    @Test
    fun activityRecreationDoesNotClearFullSetupDatabase() = runBlocking {
        FirstLaunchStateManager.prepareForLaunch(context, isColdStart = false)
        preferences.edit()
            .putString(Constants.FIRST_LAUNCH_STATE, FirstLaunchState.COMPLETED.name)
            .putBoolean(Constants.FIRST_LAUNCH_SETUP_IN_PROGRESS, true)
            .commit()
        addCurrencyToDatabase()

        FirstLaunchStateManager.prepareForLaunch(context, isColdStart = false)

        val database = dataBase.getDataBase(context)
        try {
            assertEquals(1, database.currenciesDao().getCurrenciesCount())
        } finally {
            database.close()
        }
    }

    @Test
    fun completedLegacyInstallationIsMigratedWithoutDeletingDatabase() = runBlocking {
        preferences.edit().putBoolean(Constants.IS_FIRST_LAUNCH, false).commit()
        addCurrencyToDatabase()

        assertEquals(
            FirstLaunchState.COMPLETED,
            FirstLaunchStateManager.prepareForLaunch(context, isColdStart = true)
        )
        assertFalse(FirstLaunchStateManager.shouldOpenSetup(context))

        val database = dataBase.getDataBase(context)
        try {
            assertEquals(1, database.currenciesDao().getCurrenciesCount())
        } finally {
            database.close()
        }
    }

    @Test
    fun existingDatabaseWithoutFirstLaunchPreferencesIsTreatedAsCompleted() = runBlocking {
        addCurrencyToDatabase()

        assertEquals(
            FirstLaunchState.COMPLETED,
            FirstLaunchStateManager.prepareForLaunch(context, isColdStart = true)
        )
        assertFalse(FirstLaunchStateManager.shouldOpenSetup(context))

        val database = dataBase.getDataBase(context)
        try {
            assertEquals(1, database.currenciesDao().getCurrenciesCount())
        } finally {
            database.close()
        }
    }

    @Test
    fun interruptedLegacyInstallationIsReset() = runBlocking {
        preferences.edit().putBoolean(Constants.IS_FIRST_LAUNCH, true).commit()
        addCurrencyToDatabase()

        assertEquals(
            FirstLaunchState.FIRST_START,
            FirstLaunchStateManager.prepareForLaunch(context, isColdStart = true)
        )
        assertFalse(context.getDatabasePath(DATABASE_NAME).exists())
        assertTrue(FirstLaunchStateManager.shouldOpenSetup(context))
    }

    @Test
    fun completionUpdatesNewStateAndLegacyFlag() {
        preferences.edit()
            .putString(Constants.FIRST_LAUNCH_STATE, FirstLaunchState.CONFIGURING.name)
            .putBoolean(Constants.IS_FIRST_LAUNCH, true)
            .putBoolean(Constants.FIRST_LAUNCH_SETUP_IN_PROGRESS, true)
            .putBoolean(Constants.FIRST_LAUNCH_USAGE_MODE_DIALOG_PENDING, true)
            .commit()

        FirstLaunchStateManager.completeSetup(context)

        assertEquals(FirstLaunchState.COMPLETED, FirstLaunchStateManager.getState(context))
        assertFalse(preferences.getBoolean(Constants.IS_FIRST_LAUNCH, true))
        assertFalse(FirstLaunchStateManager.isUsageModeDialogPending(context))
        assertFalse(FirstLaunchStateManager.isSetupInProgress(context))
    }

    private suspend fun addCurrencyToDatabase() {
        val database = dataBase.getDataBase(context)
        try {
            database.currenciesDao().addCurrency(
                Currencies("Euro", "EUR", "EUR", null, true)
            )
        } finally {
            database.close()
        }
    }

    private companion object {
        const val DATABASE_NAME = "DataBase"
    }
}
