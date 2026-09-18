package com.chico.myhomebookkeeping.ui.firstLaunch

import android.content.Context
import android.content.SharedPreferences
import com.chico.myhomebookkeeping.helpers.Message
import com.chico.myhomebookkeeping.obj.AccountingMode
import com.chico.myhomebookkeeping.obj.Constants

object FirstLaunchStateManager {
    private const val DATABASE_NAME = "DataBase"
    private var launchWasPreparedInThisProcess = false

    fun prepareForLaunch(context: Context, isColdStart: Boolean): FirstLaunchState {
        val preferences = preferences(context)
        val state = readOrMigrateState(context, preferences)
        val isFirstActivityInThisProcess = !launchWasPreparedInThisProcess
        launchWasPreparedInThisProcess = true

        // Compatibility with builds that stopped between language selection and setup mode.
        if (state == FirstLaunchState.LANGUAGE_SELECTED) {
            completeLanguageSelection(context)
            return FirstLaunchState.COMPLETED
        }

        if ((isColdStart || isFirstActivityInThisProcess) &&
            preferences.getBoolean(Constants.FIRST_LAUNCH_SETUP_IN_PROGRESS, false)
        ) {
            clearDatabase(context)
            clearInterruptedSetupPreferences(preferences)
            check(
                preferences.edit()
                    .putBoolean(Constants.FIRST_LAUNCH_SETUP_IN_PROGRESS, false)
                    .putBoolean(Constants.FIRST_LAUNCH_USAGE_MODE_DIALOG_PENDING, true)
                    .putString(Constants.START_FRAGMENT, Constants.START_FRAGMENT_JOURNAL)
                    .commit()
            ) { "Failed to reset interrupted first launch setup" }
            Message.log("---interrupted first launch setup reset---")
            return FirstLaunchState.COMPLETED
        }

        // Legacy interrupted first-launch configuration did not distinguish language from data
        // setup. Restart it safely from the language screen.
        if ((isColdStart || isFirstActivityInThisProcess) && state == FirstLaunchState.CONFIGURING) {
            clearDatabase(context)
            clearInterruptedSetupPreferences(preferences)
            saveState(preferences, FirstLaunchState.FIRST_START, isFirstLaunch = true)
            Message.log("---legacy interrupted first launch reset---")
            return FirstLaunchState.FIRST_START
        }

        Message.log("---first launch state = $state---")
        return state
    }

    fun shouldOpenSetup(context: Context): Boolean {
        val preferences = preferences(context)
        return readOrMigrateState(context, preferences) != FirstLaunchState.COMPLETED
    }

    fun completeLanguageSelection(context: Context) {
        val preferences = preferences(context)
        check(
            preferences.edit()
                .putString(Constants.FIRST_LAUNCH_STATE, FirstLaunchState.COMPLETED.name)
                .putBoolean(Constants.IS_FIRST_LAUNCH, false)
                .putString(Constants.START_FRAGMENT, Constants.START_FRAGMENT_JOURNAL)
                .putBoolean(Constants.FIRST_LAUNCH_USAGE_MODE_DIALOG_PENDING, true)
                .putBoolean(Constants.FIRST_LAUNCH_SETUP_IN_PROGRESS, false)
                .commit()
        ) { "Failed to complete language selection" }
        Message.log("---language selected; application installation completed---")
    }

    fun beginSetup(context: Context, accountingMode: AccountingMode) {
        val preferences = preferences(context)
        check(
            preferences.edit()
                .putString(Constants.ACCOUNTING_MODE, accountingMode.name)
                .putBoolean(Constants.FIRST_LAUNCH_USAGE_MODE_DIALOG_PENDING, false)
                .putBoolean(Constants.FIRST_LAUNCH_SETUP_IN_PROGRESS, true)
                .commit()
        ) { "Failed to persist first launch setup state" }
        Message.log("---first launch setup started for $accountingMode---")
    }

    fun isUsageModeDialogPending(context: Context): Boolean =
        preferences(context).getBoolean(Constants.FIRST_LAUNCH_USAGE_MODE_DIALOG_PENDING, false)

    fun isSetupInProgress(context: Context): Boolean =
        preferences(context).getBoolean(Constants.FIRST_LAUNCH_SETUP_IN_PROGRESS, false)

    fun completeSetup(context: Context) {
        check(
            preferences(context).edit()
                .putString(Constants.FIRST_LAUNCH_STATE, FirstLaunchState.COMPLETED.name)
                // Compatibility with older app versions. This flag can be removed in a future
                // release after users have had enough time to migrate to FIRST_LAUNCH_STATE.
                .putBoolean(Constants.IS_FIRST_LAUNCH, false)
                .putBoolean(Constants.FIRST_LAUNCH_USAGE_MODE_DIALOG_PENDING, false)
                .putBoolean(Constants.FIRST_LAUNCH_SETUP_IN_PROGRESS, false)
                .commit()
        ) { "Failed to persist completed first launch state" }
        Message.log("---first launch state = ${FirstLaunchState.COMPLETED}---")
    }

    fun getState(context: Context): FirstLaunchState =
        readOrMigrateState(context, preferences(context))

    private fun readOrMigrateState(
        context: Context,
        preferences: SharedPreferences
    ): FirstLaunchState {
        preferences.getString(Constants.FIRST_LAUNCH_STATE, null)?.let { savedState ->
            FirstLaunchState.values().firstOrNull { it.name == savedState }?.let { return it }
        }

        val migratedState = when {
            // IS_FIRST_LAUNCH is kept only for migration from older releases. Its compatibility
            // handling can be removed in a future version after the migration window has passed.
            preferences.contains(Constants.IS_FIRST_LAUNCH) -> {
                if (preferences.getBoolean(Constants.IS_FIRST_LAUNCH, true)) {
                    FirstLaunchState.CONFIGURING
                } else {
                    FirstLaunchState.COMPLETED
                }
            }
            context.getDatabasePath(DATABASE_NAME).exists() -> FirstLaunchState.COMPLETED
            else -> FirstLaunchState.FIRST_START
        }

        check(
            preferences.edit()
                .putString(Constants.FIRST_LAUNCH_STATE, migratedState.name)
                .commit()
        ) { "Failed to migrate first launch state" }
        return migratedState
    }

    private fun clearInterruptedSetupPreferences(preferences: SharedPreferences) {
        check(
            preferences.edit()
                .remove(Constants.ACCOUNTING_MODE)
                .remove(Constants.CLEAN_INSTALL_MESSAGE_PENDING)
                .remove(Constants.START_FRAGMENT)
                .remove(Constants.CATEGORIES_DISPLAY_MODE)
                .commit()
        ) { "Failed to clear interrupted first launch preferences" }
    }

    private fun saveState(
        preferences: SharedPreferences,
        state: FirstLaunchState,
        isFirstLaunch: Boolean
    ) {
        check(
            preferences.edit()
                .putString(Constants.FIRST_LAUNCH_STATE, state.name)
                .putBoolean(Constants.IS_FIRST_LAUNCH, isFirstLaunch)
                .commit()
        ) { "Failed to persist first launch state $state" }
    }

    private fun clearDatabase(context: Context) {
        val databaseFile = context.getDatabasePath(DATABASE_NAME)
        if (databaseFile.exists()) {
            check(context.deleteDatabase(DATABASE_NAME)) {
                "Failed to clear database after interrupted setup"
            }
        }
    }

    private fun preferences(context: Context): SharedPreferences =
        context.getSharedPreferences(Constants.SP_NAME, Context.MODE_PRIVATE)
}
