package com.chico.myhomebookkeeping.ui.reports

import com.chico.myhomebookkeeping.db.full.FullMoneyMoving
import com.chico.myhomebookkeeping.db.entity.CashAccount
import com.chico.myhomebookkeeping.db.entity.Categories
import com.chico.myhomebookkeeping.db.entity.Currencies
import com.chico.myhomebookkeeping.db.entity.ParentCategories
import com.chico.myhomebookkeeping.ui.reports.selectCategories.ReportsCategoriesItem
import com.chico.myhomebookkeeping.data.reports.ReportsCashAccountItem
import com.chico.myhomebookkeeping.data.reports.ReportsCurrenciesItem
import com.chico.myhomebookkeeping.helpers.displayName
import com.chico.myhomebookkeeping.obj.Constants
import com.chico.myhomebookkeeping.ui.reports.main.ReportCategoryItem
import kotlin.math.roundToInt

object ConvToList {

    fun cashAccountsListToReportsItemsList(
        cashAccountsList: List<CashAccount>,
        languageTag: String = Constants.APP_LANGUAGE_ENGLISH
    ): MutableList<ReportsCashAccountItem> {
        val list: MutableList<ReportsCashAccountItem> = mutableListOf()
        for (i in cashAccountsList.indices) {
            list.add(ReportsCashAccountItem(i, cashAccountsList[i].displayName(languageTag), false))
        }
        return list
    }

    fun currenciesListToReportsItemsList(
        currenciesList: List<Currencies>
    ): MutableList<ReportsCurrenciesItem> {
        val list: MutableList<ReportsCurrenciesItem> = mutableListOf()
        for (i in currenciesList.indices) {
            list.add(ReportsCurrenciesItem(i, currenciesList[i].currencyName, false))
        }
        return list
    }

    fun moneyMovementListToMap(list: List<FullMoneyMoving>): Map<String, Double> {
        return list
            .filter { it.categoryNameValue != null }
            .sortedBy { it.categoryNameValue }
            .groupBy { it.categoryNameValue.orEmpty() }
            .mapValues { it.value.sumOf { it.amount } }
    }

    fun moneyMovementListToReportCategoryItems(
        list: List<FullMoneyMoving>,
        noParentCategoryName: String
    ): List<ReportCategoryItem> {
        val groupedByParentAndFlow = list
            .filter { it.categoryIdValue != null && it.categoryNameValue != null }
            .groupBy {
                ReportParentFlowKey(
                    parentName = it.parentCategoryNameValue,
                    isIncome = it.isIncome
                )
            }

        val totalAmount = groupedByParentAndFlow.values.sumOf { categoryItems ->
            categoryItems.sumOf { it.amount }
        }

        if (totalAmount <= 0.0) return emptyList()

        return groupedByParentAndFlow.map { (key, categoryItems) ->
            val amount = categoryItems.sumOf { it.amount }
            val percentage = amount / totalAmount * 100
            val firstItem = categoryItems.first()
            ReportCategoryItem(
                categoryId = stableReportGroupId(key),
                displayName = key.parentName ?: noParentCategoryName,
                iconKey = firstItem.parentCategoryIconKeyValue
                    ?: firstItem.categoryIconKeyValue,
                isIncome = key.isIncome,
                amount = amount,
                percentage = percentage,
                color = reportFlowColor(key.isIncome, percentage)
            )
        }.sortedByDescending { it.amount }
    }

    private fun stableReportGroupId(key: ReportParentFlowKey): Int {
        return 31 * (key.parentName?.hashCode() ?: WITHOUT_PARENT_REPORT_CATEGORY_ID) +
            key.isIncome.hashCode()
    }

    private fun reportFlowColor(isIncome: Boolean, percentage: Double): Int {
        val lightColor = if (isIncome) INCOME_LIGHT_COLOR else EXPENSE_LIGHT_COLOR
        val darkColor = if (isIncome) INCOME_DARK_COLOR else EXPENSE_DARK_COLOR
        val strength = (percentage / FULL_SATURATION_PERCENT)
            .coerceIn(MIN_COLOR_STRENGTH, 1.0)
        return interpolateColor(lightColor, darkColor, strength)
    }

    private fun interpolateColor(from: Int, to: Int, fraction: Double): Int {
        fun channel(color: Int, shift: Int): Int = color shr shift and 0xFF
        fun mix(shift: Int): Int = (
            channel(from, shift) +
                (channel(to, shift) - channel(from, shift)) * fraction
            ).roundToInt()
        return (0xFF shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
    }

    fun categoriesListToSelectedCategoriesSet(categoriesList: List<Categories>): Set<Int> {
        return categoriesList.map { it.categoriesId ?: 0 }.toSet()
    }

    fun categoriesListToCategoriesItemsList(
        categoriesList: List<Categories>,
        languageTag: String = Constants.APP_LANGUAGE_ENGLISH
    ):
            List<ReportsCategoriesItem> {
        return categoriesList.map {
//            Message.log("line categories list id = ${it.categoriesId}")
            val categoryId = it.categoriesId ?: 0
            ReportsCategoriesItem(
                id = categoryId,
                name = it.displayName(languageTag),
                iconKey = it.iconKey,
                categoryIds = setOf(categoryId),
                incomeCategoryIds = if (it.isIncome) setOf(categoryId) else emptySet(),
                spendingCategoryIds = if (it.isIncome) emptySet() else setOf(categoryId),
                isChecked = false
            )

        }
    }

    fun parentCategoriesListToReportsItemsList(
        parentCategoriesList: List<ParentCategories>,
        categoriesList: List<Categories>,
        languageTag: String = Constants.APP_LANGUAGE_ENGLISH,
        noParentCategoryName: String
    ): List<ReportsCategoriesItem> {
        val categoriesByParent = categoriesList.groupBy { it.parentCategoryId }

        val parentItems = parentCategoriesList.map { parentCategory ->
            val childCategories = categoriesByParent[parentCategory.id].orEmpty()
            ReportsCategoriesItem(
                id = parentCategory.id ?: 0,
                name = parentCategory.displayName(languageTag),
                iconKey = parentCategory.iconKey,
                categoryIds = childCategories.categoryIds(),
                incomeCategoryIds = childCategories.incomeCategoryIds(),
                spendingCategoryIds = childCategories.spendingCategoryIds(),
                isChecked = false
            )
        }

        val categoriesWithoutParent = categoriesByParent[null].orEmpty()
        val withoutParentItem = categoriesWithoutParent
            .takeIf { it.isNotEmpty() }
            ?.let { childCategories ->
                ReportsCategoriesItem(
                    id = WITHOUT_PARENT_REPORT_CATEGORY_ID,
                    name = noParentCategoryName,
                    iconKey = null,
                    categoryIds = childCategories.categoryIds(),
                    incomeCategoryIds = childCategories.incomeCategoryIds(),
                    spendingCategoryIds = childCategories.spendingCategoryIds(),
                    isChecked = false
                )
            }

        return if (withoutParentItem == null) parentItems else parentItems + withoutParentItem
    }

    private fun List<Categories>.categoryIds(): Set<Int> =
        mapNotNull { it.categoriesId }.toSet()

    private fun List<Categories>.incomeCategoryIds(): Set<Int> =
        filter { it.isIncome }.mapNotNull { it.categoriesId }.toSet()

    private fun List<Categories>.spendingCategoryIds(): Set<Int> =
        filter { !it.isIncome }.mapNotNull { it.categoriesId }.toSet()

    private const val WITHOUT_PARENT_REPORT_CATEGORY_ID = Int.MIN_VALUE
    private const val FULL_SATURATION_PERCENT = 25.0
    private const val MIN_COLOR_STRENGTH = 0.12
    private val INCOME_LIGHT_COLOR = 0xFF8CEB94.toInt()
    private val INCOME_DARK_COLOR = 0xFF087523.toInt()
    private val EXPENSE_LIGHT_COLOR = 0xFFFFA0A0.toInt()
    private val EXPENSE_DARK_COLOR = 0xFFB11226.toInt()

    private data class ReportParentFlowKey(
        val parentName: String?,
        val isIncome: Boolean
    )
}
