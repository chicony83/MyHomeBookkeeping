package com.chico.myhomebookkeeping.obj

object Constants {

    const val ARGS_NEW_PAYMENT_DATE_TIME_KEY = "dateTimeForCreate"
    const val ARGS_NEW_PAYMENT_CASH_ACCOUNT_KEY = "cashAccountForCreate"
    const val ARGS_NEW_PAYMENT_TRANSFER_CASH_ACCOUNT_KEY = "transferCashAccountForCreate"
    const val ARGS_NEW_PAYMENT_IS_TRANSFER_KEY = "isTransferForCreate"
    const val ARGS_NEW_PAYMENT_CASH_ACCOUNT_SELECT_MODE_KEY = "cashAccountSelectModeForCreate"
    const val ARGS_NEW_PAYMENT_CURRENCY_KEY = "currencyForCreate"
    const val ARGS_NEW_PAYMENT_TRANSFER_CURRENCY_KEY = "transferCurrencyForCreate"
    const val ARGS_NEW_PAYMENT_CURRENCY_SELECT_MODE_KEY = "currencySelectModeForCreate"
    const val ARGS_NEW_PAYMENT_TRANSFER_AMOUNT_KEY = "transferAmountForCreate"
    const val ARGS_NEW_PAYMENT_TRANSFER_RATE_KEY = "transferRateForCreate"
    const val ARGS_NEW_PAYMENT_TRANSFER_FEE_KEY = "transferFeeForCreate"
    const val ARGS_NEW_PAYMENT_CATEGORY_KEY = "categoryForCreate"
    const val ARGS_NEW_PAYMENT_AMOUNT_KEY = "amountForCreate"
    const val ARGS_NEW_PAYMENT_DESCRIPTION_KEY = "descriptionForCreate"

    const val ARGS_CHANGE_PAYMENT_ID = "id_money_moving_for_change"
    const val ARGS_CHANGE_PAYMENT_DATE_TIME_KEY = "dateTimeForChange"
    const val ARGS_CHANGE_PAYMENT_CASH_ACCOUNT_KEY = "cashAccountForChange"
    const val ARGS_CHANGE_PAYMENT_CURRENCY_KEY = "currencyForChange"
    const val ARGS_CHANGE_PAYMENT_CATEGORY_KEY = "categoryForChange"
    const val ARGS_CHANGE_PAYMENT_AMOUNT_KEY = "amountForChange"
    const val ARGS_CHANGE_PAYMENT_DESCRIPTION_KEY = "descriptionForChange"

    const val ARGS_QUERY_PAYMENT_START_TIME_PERIOD = "queryStartTimePeriod"
    const val ARGS_QUERY_PAYMENT_END_TIME_PERIOD = "queryEndTimePeriod"
    const val ARGS_QUERY_PAYMENT_TIME_PERIOD_MODE = "queryTimePeriodMode"
    const val ARGS_QUERY_PAYMENT_CASH_ACCOUNT_KEY = "queryCashAccount"
    const val ARGS_QUERY_PAYMENT_CURRENCY_KEY = "queryCurrency"
    const val ARGS_QUERY_PAYMENT_CATEGORY_KEY = "queryCategory"
    const val ARGS_QUERY_PAYMENT_EVENT_KEY = "queryEvent"
    const val ARGS_QUERY_PAYMENT_CATEGORIES_INCOME_SPENDING_KEY = "queryCategoryIncomeSpending"
    const val ARGS_QUERY_PAYMENT_INCOME = "income"
    const val ARGS_QUERY_PAYMENT_SPENDING = "spending"

    const val ARGS_REPORTS_START_TIME_PERIOD = "startTimePeriodForReports"
    const val ARGS_REPORTS_END_TIME_PERIOD = "endTimePeriodForReports"
    const val ARGS_REPORTS_TIME_PERIOD_MODE = "timePeriodModeForReports"
    const val ARGS_REPORTS_CASH_ACCOUNT_KEY = "cashAccountForReports"
    const val ARGS_REPORTS_CURRENCY_KEY = "currencyForReports"
    const val ARGS_REPORTS_CATEGORY_KEY = "categoryForReports"
    const val ARGS_REPORTS_CATEGORIES_INCOME_SPENDING_KEY = "categoryIncomeSpendingForReports"
    const val ARGS_REPORTS_INCOME = "incomeForReports"
    const val ARGS_REPORTS_SPENDING = "spendingForReports"
    const val ARGS_REPORTS_AMOUNT_KEY = "amountForReports"

    const val ARGS_NEW_FAST_PAYMENTS_NAME = "nameNewFastPayment"
    const val ARGS_NEW_FAST_PAYMENT_RATING = "ratingNewFastPayment"
    const val ARGS_NEW_FAST_PAYMENT_CASH_ACCOUNT = "cashAccountNewFastPayment"
    const val ARGS_NEW_FAST_PAYMENT_CURRENCY = "currencyNewFastPayment"
    const val ARGS_NEW_FAST_PAYMENT_CATEGORY = "categoryNewFastPayment"
    const val ARGS_NEW_FAST_PAYMENT_AMOUNT = "amountNewFastPayment"
    const val ARGS_NEW_FAST_PAYMENT_DESCRIPTION = "descriptionNewFastPayment"

    const val ARGS_CHANGE_FAST_PAYMENT_ID = "idFastPaymentForChange"
    const val ARGS_CHANGE_FAST_PAYMENT_NAME = "nameFastPaymentForChange"
    const val ARGS_CHANGE_FAST_PAYMENT_RATING = "ratingFastPaymentForChange"
    const val ARGS_CHANGE_FAST_PAYMENT_CASH_ACCOUNT = "cashAccountFastPaymentForChange"
    const val ARGS_CHANGE_FAST_PAYMENT_CURRENCY = "currencyFastPaymentForChange"
    const val ARGS_CHANGE_FAST_PAYMENT_CATEGORY = "categoryFastPaymentForChange"
    const val ARGS_CHANGE_FAST_PAYMENT_AMOUNT = "amountFastPaymentForChange"
    const val ARGS_CHANGE_FAST_PAYMENT_DESCRIPTION = "descriptionFastPaymentForChange"

    const val FOR_REPORTS_SELECTED_CATEGORIES_LIST_KEY = "reportsSelectedCategoriesList"
    const val REPORT_VIEW_MODE = "reportViewMode"

    const val TIME_PERIOD_MODE_CUSTOM = "custom"
    const val TIME_PERIOD_MODE_ALL_TIME = "all_time"
    const val TIME_PERIOD_MODE_THIS_WEEK = "this_week"
    const val TIME_PERIOD_MODE_LAST_WEEK = "last_week"
    const val TIME_PERIOD_MODE_THIS_MONTH = "this_month"
    const val TIME_PERIOD_MODE_LAST_MONTH = "last_month"
    const val TIME_PERIOD_MODE_LAST_28_DAYS = "last_28_days"
    const val TIME_PERIOD_MODE_LAST_30_DAYS = "last_30_days"
    const val TIME_PERIOD_MODE_LAST_90_DAYS = "last_90_days"
    const val TIME_PERIOD_MODE_LAST_180_DAYS = "last_180_days"
    const val TIME_PERIOD_MODE_LAST_365_DAYS = "last_365_days"

    const val ARGS_NEW_ENTRY_OF_MONEY_MOVING_IN_DB_IS_ADDED = "newEntryOfMoneyMovingInDbIsAdded"
    const val ARGS_NEW_PAYMENT_DRAFT_ACTIVE = "newPaymentDraftActive"
    const val ARGS_NEW_PAYMENT_DRAFT_ID = "newPaymentDraftId"

    const val FOR_QUERY_NONE = ""
    // Legacy compatibility key. It can be removed in a future release after migration to
    // FIRST_LAUNCH_STATE has reached all supported installations.
    const val IS_FIRST_LAUNCH = "isFirstLaunch"
    const val FIRST_LAUNCH_STATE = "firstLaunchState"
    const val IS_FIRST_LAUNCH_FAST_PAYMENTS_ADD_FREE_FAST_PAYMENTS = "isFirstLaunchFastPaymentAddFreeFastPayment"
    const val ACCOUNTING_MODE = "accountingMode"
    const val FIRST_LAUNCH_USAGE_MODE_DIALOG_PENDING = "firstLaunchUsageModeDialogPending"
    const val FIRST_LAUNCH_SETUP_IN_PROGRESS = "firstLaunchSetupInProgress"
    const val CLEAN_INSTALL_MESSAGE_PENDING = "cleanInstallMessagePending"

    const val IS_NIGHT_MODE_ON = "isNightModeOn"
    const val SP_NAME = "SPNewMoneyMoving"

    const val MIN_LENGTH_NAME = 2

    const val SP_PASS = "pass"
    const val SP_PASS_PROMPT = "pass_prompt"

    const val TEXT_EMPTY = ""
    const val TEXT_NONE = ""
    const val MINUS_ONE_VAL_INT: Int = -1
    const val MINUS_ONE_VAL_LONG: Long = -1L

    const val LOCAL_ASSETS_URL = "file:///android_asset/"

    const val CATEGORIES_TOP_ORDER = "categories_top_order"
    const val CATEGORIES_SHOW_USAGE_COUNT = "categories_show_usage_count"
    const val JOURNAL_SHOW_CURRENCY = "journal_show_currency"
    const val CATEGORIES_DISPLAY_MODE = "categories_display_mode"
    const val CATEGORIES_DISPLAY_MODE_LIST = "list"
    const val CATEGORIES_DISPLAY_MODE_GRID = "grid"
    const val CATEGORIES_PANELS_ORDER = "categories_panels_order"
    const val CATEGORIES_PANEL_RECENT = "recent"
    const val CATEGORIES_PANEL_FREQUENT = "frequent"
    const val RECENT_CATEGORIES_PANEL_ENABLED = "recent_categories_panel_enabled"
    const val RECENT_CATEGORIES_PANEL_EXPANDED = "recent_categories_panel_expanded"
    const val RECENT_CATEGORIES_PANEL_SHOW_TITLE = "recent_categories_panel_show_title"
    const val RECENT_CATEGORIES_SHOW_LABELS = "recent_categories_show_labels"
    const val RECENT_CATEGORIES_LIMIT = "recent_categories_limit"
    const val RECENT_CATEGORIES_IDS = "recent_categories_ids"
    const val RECENT_CATEGORIES_DEFAULT_LIMIT = 10
    const val RECENT_CATEGORIES_MIN_LIMIT = 5
    const val RECENT_CATEGORIES_MAX_LIMIT = 20
    const val FREQUENT_CATEGORIES_PANEL_ENABLED = "frequent_categories_panel_enabled"
    const val FREQUENT_CATEGORIES_PANEL_EXPANDED = "frequent_categories_panel_expanded"
    const val FREQUENT_CATEGORIES_PANEL_SHOW_TITLE = "frequent_categories_panel_show_title"
    const val FREQUENT_CATEGORIES_SHOW_LABELS = "frequent_categories_show_labels"
    const val FREQUENT_CATEGORIES_LIMIT = "frequent_categories_limit"
    const val FREQUENT_CATEGORIES_DEFAULT_LIMIT = 10
    const val FREQUENT_CATEGORIES_MIN_LIMIT = 5
    const val FREQUENT_CATEGORIES_MAX_LIMIT = 20
    const val SORTING_FAST_PAYMENTS = "sorting_fast_payments"
    const val ARGS_GET_FAST_PAYMENTS_BY_TYPE = "get_fast_payments_by_type"

    const val QUICK_PAYMENT_CURRENCY_SELECTION_SCROLL = "quick_payment_currency_selection_scroll"
    const val QUICK_PAYMENT_CASH_ACCOUNT_SELECTION_SCROLL = "quick_payment_cash_account_selection_scroll"
    const val QUICK_PAYMENT_DEFAULT_CURRENCY_SELECTION_SCROLL = true
    const val QUICK_PAYMENT_DEFAULT_CASH_ACCOUNT_SELECTION_SCROLL = true
    const val QUICK_PAYMENT_SHOW_CALCULATOR = "quick_payment_show_calculator"
    const val QUICK_PAYMENT_AMOUNT_INPUT_MODE = "quick_payment_amount_input_mode"
    const val QUICK_PAYMENT_AMOUNT_INPUT_DIGITS = "digits"
    const val QUICK_PAYMENT_AMOUNT_INPUT_SCROLL = "scroll"
    const val QUICK_PAYMENT_AMOUNT_WHOLE_DIGITS = "quick_payment_amount_whole_digits"
    const val QUICK_PAYMENT_AMOUNT_FRACTION_DIGITS = "quick_payment_amount_fraction_digits"
    const val QUICK_PAYMENT_AMOUNT_DEFAULT_WHOLE_DIGITS = 4
    const val QUICK_PAYMENT_AMOUNT_DEFAULT_FRACTION_DIGITS = 2
    const val PAGE_SWIPE_SPEED_LEVEL = "page_swipe_speed_level"
    const val PAGE_SWIPE_SPEED_LEVEL_COUNT = 7
    const val PAGE_SWIPE_SPEED_DEFAULT_LEVEL = 4
    const val PAGE_SWIPE_SPEED_MIN_DP_PER_SECOND = 400
    const val PAGE_SWIPE_SPEED_STEP_DP_PER_SECOND = 200

    fun pageSwipeSpeedDpPerSecond(level: Int): Int =
        PAGE_SWIPE_SPEED_MIN_DP_PER_SECOND +
            (level.coerceIn(1, PAGE_SWIPE_SPEED_LEVEL_COUNT) - 1) * PAGE_SWIPE_SPEED_STEP_DP_PER_SECOND

    const val CASH_ACCOUNT_SELECT_MODE_SOURCE = "source"
    const val CASH_ACCOUNT_SELECT_MODE_DESTINATION = "destination"
    const val CURRENCY_SELECT_MODE_SOURCE = "source"
    const val CURRENCY_SELECT_MODE_DESTINATION = "destination"

    const val START_FRAGMENT = "startFragment"
    const val START_FRAGMENT_FAST_PAYMENTS = "fast_payments"
    const val START_FRAGMENT_CATEGORIES = "categories"
    const val START_FRAGMENT_JOURNAL = "journal"

    const val QUICK_ACCESS_PANEL_ITEMS = "quick_access_panel_items"
    const val QUICK_ACCESS_CATEGORIES_PLUS_ENABLED = "quick_access_categories_plus_enabled"

    const val JOURNAL_CURRENCY_DISPLAY_MODE = "journal_currency_display_mode"
    const val JOURNAL_CURRENCY_DISPLAY_NAME = "name"
    const val JOURNAL_CURRENCY_DISPLAY_SHORT_NAME = "short_name"
    const val JOURNAL_CURRENCY_DISPLAY_ISO = "iso"
    const val JOURNAL_SHOW_DATE_SEPARATORS = "journal_show_date_separators"
    const val JOURNAL_PARENT_CATEGORY_DISPLAY_MODE = "journal_parent_category_display_mode"
    const val JOURNAL_PARENT_CATEGORY_DISPLAY_ICON = "icon"
    const val JOURNAL_PARENT_CATEGORY_DISPLAY_ICON_WITH_LABEL = "icon_with_label"
    const val JOURNAL_PARENT_CATEGORY_DISPLAY_LABEL = "label"

    const val APP_LANGUAGE = "app_language"
    const val APP_LANGUAGE_SYSTEM = ""
    const val APP_LANGUAGE_ENGLISH = "en"
    const val APP_LANGUAGE_POLISH = "pl"
    const val APP_LANGUAGE_RUSSIAN = "ru"
    const val APP_LANGUAGE_GERMAN = "de"
    const val APP_LANGUAGE_BELARUSIAN = "be"
    const val APP_LANGUAGE_BELARUSIAN_LATIN = "be-Latn"

}
