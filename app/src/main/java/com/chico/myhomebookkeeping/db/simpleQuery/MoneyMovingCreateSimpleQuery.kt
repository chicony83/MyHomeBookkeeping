package com.chico.myhomebookkeeping.db.simpleQuery

import android.util.Log
import androidx.sqlite.db.SimpleSQLiteQuery
import com.chico.myhomebookkeeping.obj.Constants


object MoneyMovingCreateSimpleQuery {

    private const val argsIncome: String = Constants.ARGS_QUERY_PAYMENT_INCOME
    private const val argsSpending = Constants.ARGS_QUERY_PAYMENT_SPENDING
    private const val argsNone = Constants.FOR_QUERY_NONE

    fun createQueryOneLine(
        id: Long,
        languageTag: String = Constants.APP_LANGUAGE_ENGLISH
    ): SimpleSQLiteQuery {
        var queryString = mainQueryFullMoneyMoving(languageTag)
        val argsList: ArrayList<Any> = arrayListOf()

        if (id > 0) {
            queryString += addAnd()
            queryString += " money_moving_table.id = :id"
            argsList.add(id)
        }
        val args = argsList.toArray()
        Log.i("TAG", queryString)
        return SimpleSQLiteQuery(queryString, args)
    }

    fun createQueryList(
        currencyVal: Int,
        categoryVal: Int,
        cashAccountVal: Int,
        incomeSpendingSP: String,
        startTimePeriodLongSP: Long,
        endTimePeriodLongSP: Long,
        eventId: Long = -1,
        languageTag: String = Constants.APP_LANGUAGE_ENGLISH
    ): SimpleSQLiteQuery {

        var queryString = mainQueryFullMoneyMoving(languageTag)
        val argsList: ArrayList<Any> = arrayListOf()

        queryString =
            addSelectedTimePeriod(startTimePeriodLongSP, endTimePeriodLongSP, queryString, argsList)
        queryString =
            addNotEndedTimePeriod(startTimePeriodLongSP, endTimePeriodLongSP, queryString, argsList)
        queryString = addCurrency(currencyVal, queryString, argsList)
        queryString = addIsIncomeCategory(incomeSpendingSP, queryString)
        queryString = addIsSpendingCategory(incomeSpendingSP, queryString)
        queryString = addCategory(categoryVal, queryString, argsList)
        queryString = addCashAccount(cashAccountVal, queryString, argsList)
        queryString = addEvent(eventId, queryString, argsList)

        queryString = addSortingByTimeStampDesc(queryString)

        Log.i("TAG", queryString)
        val args: Array<Any> = argsList.toArray()

        return SimpleSQLiteQuery(queryString, args)
    }

    private fun addEvent(eventId: Long, query: String, args: ArrayList<Any>): String {
        if (eventId <= 0) return query
        args.add(eventId)
        return query + " AND EXISTS (SELECT 1 FROM payment_event_table pe WHERE pe.payment_id = money_moving_table.id AND pe.event_id = ?)"
    }

    fun createQueryListForReports(
        currencyVal: Int,
        cashAccountVal: Int,
        incomeSpendingStringSP: String,
        startTimePeriodLongSP: Long,
        endTimePeriodLongSP: Long,
        languageTag: String = Constants.APP_LANGUAGE_ENGLISH
    ): SimpleSQLiteQuery {

        var queryString = mainQueryFullMoneyMoving(languageTag)
        val argsList: ArrayList<Any> = arrayListOf()

        if (
            (currencyVal > 0)
            or (cashAccountVal > 0)
            or (startTimePeriodLongSP > 0)
            or (endTimePeriodLongSP > 0)
            or (incomeSpendingStringSP.isNotEmpty())
        ) {
            queryString =
                addSelectedTimePeriod(
                    startTimePeriodLongSP,
                    endTimePeriodLongSP,
                    queryString,
                    argsList
                )
            queryString =
                addNotEndedTimePeriod(
                    startTimePeriodLongSP,
                    endTimePeriodLongSP,
                    queryString,
                    argsList
                )
            queryString = addCurrency(currencyVal, queryString, argsList)
            queryString = addIsIncomeCategory(incomeSpendingStringSP, queryString)
            queryString = addIsSpendingCategory(incomeSpendingStringSP, queryString)
            queryString = addCashAccount(cashAccountVal, queryString, argsList)
        }

        Log.i("TAG", queryString)

        val args: Array<Any> = argsList.toArray()
        return SimpleSQLiteQuery(queryString, args)

    }

    private fun addNotEndedTimePeriod(
        startTimePeriodLongSP: Long,
        endTimePeriodLongSP: Long,
        queryString: String,
        argsList: ArrayList<Any>
    ): String {
        var queryString1 = queryString
        if ((startTimePeriodLongSP > 0) xor (endTimePeriodLongSP > 0)) {
            queryString1 = addStartTimePeriod(startTimePeriodLongSP, queryString1, argsList)
            queryString1 = addEndTimePeriod(endTimePeriodLongSP, queryString1, argsList)
        }
        return queryString1
    }

    private fun addSortingByTimeStampDesc(queryString: String): String {
        var queryString1 = queryString
        queryString1 += " ORDER BY time_stamp DESC "
        return queryString1
    }

    private fun addCashAccount(
        cashAccountVal: Int,
        queryString: String,
        argsList: ArrayList<Any>
    ): String {
        var queryString1 = queryString
        if (cashAccountVal > 0) {
            queryString1 += addAnd()
            queryString1 += " cash_account = :cash_account "
            argsList.add(cashAccountVal)
        }
        return queryString1
    }

    private fun addCategory(
        categoryVal: Int,
        queryString: String,
        argsList: ArrayList<Any>
    ): String {
        var queryString1 = queryString
        if (categoryVal > 0) {
            queryString1 += addAnd()
            queryString1 += " category = :category "
            argsList.add(categoryVal)
        }
        return queryString1
    }

    private fun addIsSpendingCategory(
        incomeSpendingSP: String,
        queryString: String
    ): String {
        var queryString1 = queryString
        if (incomeSpendingSP == argsSpending) {
            queryString1 += addAnd()
            queryString1 += " money_moving_table.payment_type_id = 1 "
        }
        return queryString1
    }

    private fun addIsIncomeCategory(
        incomeSpendingSP: String,
        queryString: String
    ): String {
        var queryString1 = queryString
        if (incomeSpendingSP == argsIncome) {
            queryString1 += addAnd()
            queryString1 += " money_moving_table.payment_type_id = 0 "
        }
        return queryString1
    }

    private fun addCurrency(
        currencyVal: Int,
        queryString: String,
        argsList: ArrayList<Any>
    ): String {
        var queryString1 = queryString
        if (currencyVal > 0) {
            queryString1 += addAnd()
            queryString1 += " currency = :currency "
            argsList.add(currencyVal)
        }
        return queryString1
    }

    private fun addEndTimePeriod(
        endTimePeriodLongSP: Long,
        queryString: String,
        argsList: ArrayList<Any>
    ): String {
        var queryString1 = queryString
        if (endTimePeriodLongSP > 0) {
            queryString1 += addAnd()
            queryString1 += "time_stamp <= :time_stamp"
            argsList.add(endTimePeriodLongSP)
        }
        return queryString1
    }

    private fun addStartTimePeriod(
        startTimePeriodLongSP: Long,
        queryString: String,
        argsList: ArrayList<Any>
    ): String {
        var queryString1 = queryString
        if (startTimePeriodLongSP > 0) {
            queryString1 += addAnd()
            queryString1 += "time_stamp >= :time_stamp"
            argsList.add(startTimePeriodLongSP)
        }
        return queryString1
    }

    private fun addSelectedTimePeriod(
        startTimePeriodLongSP: Long,
        endTimePeriodLongSP: Long,
        queryString: String,
        argsList: ArrayList<Any>
    ): String {
        var queryString1 = queryString
        if ((startTimePeriodLongSP > 0) and (endTimePeriodLongSP > 0)) {
            queryString1 += addAnd()
            queryString1 += "time_stamp BETWEEN :startTime AND :endTime"
            argsList.add(startTimePeriodLongSP)
            argsList.add(endTimePeriodLongSP)
        }
        return queryString1
    }

    private fun mainQueryFullMoneyMoving(languageTag: String = Constants.APP_LANGUAGE_ENGLISH): String {
        val cashAccountName = localizedColumn("cash_account_name", "cash_account_name_ru", "cash_account_name_pl", "cash_account_name_de", "cash_account_name_be", "cash_account_name_be_latn", languageTag)
        val categoryName = localizedColumn("category_name", "category_name_ru", "category_name_pl", "category_name_de", "category_name_be", "category_name_be_latn", languageTag)
        val parentCategoryName = localizedColumn("parent_category_name", "parent_category_name_ru", "parent_category_name_pl", "parent_category_name_de", "parent_category_name_be", "parent_category_name_be_latn", languageTag)
        return "SELECT money_moving_table.id,time_stamp, " +
                "$cashAccountName AS cash_account_name_value, " +
                "currency_name AS currency_name_value," +
                "currency_name_short AS currency_short_name_value," +
                "iso_4217 AS currency_iso_value," +
                "$categoryName AS category_name_value, " +
                "icon_category AS category_icon_value, " +
                "category_table.icon_key AS category_icon_key_value, " +
                "$parentCategoryName AS parent_category_name_value, " +
                "name_icon_parent_category AS parent_category_icon_value, " +
                "parent_categories_table.icon_key AS parent_category_icon_key_value, " +
                "amount, money_moving_table.payment_type_id = 0 AS is_income, " +
                "money_moving_table.payment_type_id, payment_type_name, " +
                "transfer_group_id, transfer_direction, description " +
                "FROM money_moving_table " +
                "INNER JOIN cash_account_table ON cash_account == cashAccountId " +
                "INNER JOIN currency_table ON currency == currencyId " +
                "INNER JOIN payment_type_table ON money_moving_table.payment_type_id == payment_type_table.id " +
                "LEFT JOIN category_table ON category == categoriesId " +
                "LEFT JOIN parent_categories_table ON category_table.parent_category_id == parent_categories_table.id " +
                "WHERE 1 = 1"
    }

    private fun addMainQueryMoneyMoving(): String {
        return "SELECT id,time_stamp, cash_account, currency, category, payment_type_id, amount, description, transfer_group_id, transfer_direction " +
                "FROM money_moving_table"
    }

    private fun addAnd(): String {
        return " AND "
    }

    private fun localizedColumn(
        baseColumn: String,
        ruColumn: String,
        plColumn: String,
        deColumn: String,
        beColumn: String,
        beLatnColumn: String,
        languageTag: String
    ): String {
        return when (languageTag) {
            Constants.APP_LANGUAGE_RUSSIAN -> "COALESCE($ruColumn, $baseColumn)"
            Constants.APP_LANGUAGE_POLISH -> "COALESCE($plColumn, $baseColumn)"
            Constants.APP_LANGUAGE_GERMAN -> "COALESCE($deColumn, $baseColumn)"
            Constants.APP_LANGUAGE_BELARUSIAN -> "COALESCE($beColumn, $baseColumn)"
            Constants.APP_LANGUAGE_BELARUSIAN_LATIN -> "COALESCE($beLatnColumn, $baseColumn)"
            else -> baseColumn
        }
    }

//    private fun addWhere(): String {
//        return " WHERE "
//    }

}
