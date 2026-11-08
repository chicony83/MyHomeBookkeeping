package com.chico.myhomebookkeeping.db.simpleQuery

import androidx.sqlite.db.SimpleSQLiteQuery
import com.chico.myhomebookkeeping.helpers.Message
import com.chico.myhomebookkeeping.obj.Constants

object ReportsCreateSimpleQuery {
    private fun mainQueryFullMoneyMoving(languageTag: String): String {
        val cashAccountName = localizedColumn("cash_account_name", "cash_account_name_ru", "cash_account_name_pl", "cash_account_name_de", "cash_account_name_be", "cash_account_name_be_latn", languageTag)
        val categoryName = localizedColumn("category_name", "category_name_ru", "category_name_pl", "category_name_de", "category_name_be", "category_name_be_latn", languageTag)
        val parentCategoryName = localizedColumn("parent_category_name", "parent_category_name_ru", "parent_category_name_pl", "parent_category_name_de", "parent_category_name_be", "parent_category_name_be_latn", languageTag)
        return "SELECT money_moving_table.id,time_stamp, " +
                "$cashAccountName AS cash_account_name_value, " +
                "currency_name AS currency_name_value," +
                "currency_name_short AS currency_short_name_value," +
                "iso_4217 AS currency_iso_value," +
                "$categoryName AS category_name_value, " +
                "category AS category_id_value, " +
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
                "INNER JOIN category_table ON category == categoriesId " +
                "LEFT JOIN parent_categories_table ON category_table.parent_category_id == parent_categories_table.id"
    }

    private fun checkTimePeriod(
        startTimePeriodLong: Long,
        endTimePeriodLong: Long,
        query: String,
        argsList: ArrayList<Any>
    ): String {
        var query1 = query
        if ((startTimePeriodLong > 0) and (endTimePeriodLong > 0)) {
            query1 += " AND time_stamp BETWEEN :startTime AND :endTime "
            argsList.add(startTimePeriodLong)
            argsList.add(endTimePeriodLong)
        }
        if ((startTimePeriodLong > 0) xor (endTimePeriodLong > 0)) {
            if (startTimePeriodLong > 0) {
                query1 += " AND time_stamp >= :startTime "
                argsList.add(startTimePeriodLong)
            }
            if (endTimePeriodLong > 0) {
                query1 += " AND time_stamp <= :endTime"
                argsList.add(endTimePeriodLong)
            }
        }
        return query1
    }

    private fun addCategory(id: Int): String {
        return " category = $id "
    }

    private fun addCategory(): String {
        return " category = :category "

    }

    private fun addAnd(): String {
        return " AND "
    }

    fun createSampleQueryForReports(
        startTimePeriodLong: Long,
        endTimePeriodLong: Long,
        setItemsOfCategories: Set<Int>,
        numbersOfAllCategories: Int,
        languageTag: String = Constants.APP_LANGUAGE_ENGLISH,
        eventId: Long = -1
    ): SimpleSQLiteQuery {
        var query = mainQueryFullMoneyMoving(languageTag)
        val argsList: ArrayList<Any> = arrayListOf()
        // Reports are now one category/period view; legacy type filtering is intentionally gone.
        query += " WHERE 1 = 1"
        val listSelectedCategories = setItemsOfCategories.toList()
        val countCategories = listSelectedCategories.size

        if (setItemsOfCategories.size != numbersOfAllCategories) {
            if (countCategories == 0) {
                query += addAnd()
                query += " category = :emptyCategory "
                argsList.add(Constants.MINUS_ONE_VAL_INT)
            }
            if (countCategories == 1) {
                query += addAnd()
                query += addCategory()
                for (i in listSelectedCategories.indices) {
                    argsList.add(listSelectedCategories[i])
                }
            }
            if (countCategories > 1) {
                var counter = 0
                query += addAnd()
                query += " ( "
                for (i in listSelectedCategories.indices) {
                    counter++
                    if (counter > 1) {
                        query += addOr()
                    }
                    query += addCategory(listSelectedCategories[i])
                }
                query += " ) "
            }
        }

        query = checkTimePeriod(startTimePeriodLong, endTimePeriodLong, query, argsList)
        if (eventId > 0) {
            query += " AND EXISTS (SELECT 1 FROM payment_event_table pe WHERE pe.payment_id = money_moving_table.id AND pe.event_id = ?)"
            argsList.add(eventId)
        }

        Message.log(" ARGS ${argsList.joinToString()}")
        Message.log(query)

        val args: Array<Any> = argsList.toArray()
        return SimpleSQLiteQuery(query, args)
    }

    private fun addOr(): String {
        return " OR "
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

}
