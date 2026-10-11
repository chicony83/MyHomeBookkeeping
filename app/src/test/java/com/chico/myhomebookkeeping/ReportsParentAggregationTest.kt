package com.chico.myhomebookkeeping

import com.chico.myhomebookkeeping.db.full.FullMoneyMoving
import com.chico.myhomebookkeeping.obj.PaymentTypeIds
import com.chico.myhomebookkeeping.ui.reports.ConvToList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportsParentAggregationTest {

    @Test
    fun movementsAreGroupedByParentAndFlowAgainstOneSharedTotal() {
        val items = ConvToList.moneyMovementListToReportCategoryItems(
            listOf(
                movement(1, "Salary", "Work", 700.0, isIncome = true),
                movement(2, "Bonus", "Work", 300.0, isIncome = true),
                movement(3, "Tools", "Work", 250.0, isIncome = false),
                movement(4, "Rent", "Home", 500.0, isIncome = false),
                movement(5, "Food", "Home", 250.0, isIncome = false)
            ),
            noParentCategoryName = "Without parent"
        )

        assertEquals(3, items.size)

        val workIncome = items.single { it.displayName == "Work" && it.isIncome }
        val workExpense = items.single { it.displayName == "Work" && !it.isIncome }
        val homeExpense = items.single { it.displayName == "Home" && !it.isIncome }

        assertEquals(1000.0, workIncome.amount, 0.001)
        assertEquals(50.0, workIncome.percentage, 0.001)
        assertEquals(250.0, workExpense.amount, 0.001)
        assertEquals(12.5, workExpense.percentage, 0.001)
        assertEquals(750.0, homeExpense.amount, 0.001)
        assertEquals(37.5, homeExpense.percentage, 0.001)
        assertTrue(workIncome.color != workExpense.color)
    }

    @Test
    fun categoriesWithoutParentAreGroupedSeparatelyForIncomeAndExpense() {
        val items = ConvToList.moneyMovementListToReportCategoryItems(
            listOf(
                movement(1, "Gift", null, 100.0, isIncome = true),
                movement(2, "Refund", null, 50.0, isIncome = true),
                movement(3, "Other", null, 25.0, isIncome = false)
            ),
            noParentCategoryName = "Without parent"
        )

        assertEquals(2, items.size)
        assertEquals(150.0, items.single { it.isIncome }.amount, 0.001)
        assertEquals(25.0, items.single { !it.isIncome }.amount, 0.001)
        assertTrue(items.all { it.displayName == "Without parent" })
        assertFalse(items.single { !it.isIncome }.isIncome)
    }

    private fun movement(
        categoryId: Int,
        categoryName: String,
        parentName: String?,
        amount: Double,
        isIncome: Boolean
    ) = FullMoneyMoving(
        id = categoryId.toLong(),
        timeStamp = 1L,
        amount = amount,
        cashAccountNameValue = "Account",
        currencyNameValue = "Zloty",
        currencyShortNameValue = "zł",
        currencyIsoValue = "PLN",
        categoryNameValue = categoryName,
        categoryIdValue = categoryId,
        categoryIconValue = null,
        categoryIconKeyValue = "category",
        parentCategoryNameValue = parentName,
        parentCategoryIconValue = null,
        parentCategoryIconKeyValue = parentName?.let { "parent" },
        isIncome = isIncome,
        paymentTypeId = if (isIncome) PaymentTypeIds.INCOME else PaymentTypeIds.SPENDING,
        paymentTypeName = "",
        transferGroupId = null,
        transferDirection = null,
        description = null
    )
}
