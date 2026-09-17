package com.chico.myhomebookkeeping

import com.chico.myhomebookkeeping.db.full.FullMoneyMoving
import com.chico.myhomebookkeeping.obj.PaymentTypeIds
import com.chico.myhomebookkeeping.ui.paymentPackage.moneyMoving.MoneyMovingCountMoney
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyMovingCountMoneyTest {

    @Test
    fun currencyTotalsIncludeTransfersByDirection() {
        val movements = listOf(
            movement("PLN", PaymentTypeIds.INCOME, 100.0),
            movement("PLN", PaymentTypeIds.SPENDING, 20.0),
            movement(
                "PLN",
                PaymentTypeIds.TRANSFER,
                30.0,
                PaymentTypeIds.TRANSFER_DIRECTION_FROM
            ),
            movement(
                "BYN",
                PaymentTypeIds.TRANSFER,
                50.0,
                PaymentTypeIds.TRANSFER_DIRECTION_TO
            ),
            movement("BYN", PaymentTypeIds.SPENDING, 10.0)
        )

        val totals = MoneyMovingCountMoney(movements)
            .getBalancesByCurrency()
            .associateBy { it.currencyPrefix }

        assertEquals(
            MoneyMovingCountMoney.CurrencyBalance("PLN", "100.0", "-50.0", "50.0"),
            totals["PLN"]
        )
        assertEquals(
            MoneyMovingCountMoney.CurrencyBalance("BYN", "50.0", "-10.0", "40.0"),
            totals["BYN"]
        )
    }

    private fun movement(
        currency: String,
        paymentType: Int,
        amount: Double,
        transferDirection: Int? = null
    ) = FullMoneyMoving(
        id = 1L,
        timeStamp = 1L,
        amount = amount,
        cashAccountNameValue = "Account",
        currencyNameValue = currency,
        currencyShortNameValue = currency,
        currencyIsoValue = currency,
        categoryNameValue = null,
        categoryIdValue = null,
        categoryIconValue = null,
        categoryIconKeyValue = null,
        parentCategoryNameValue = null,
        parentCategoryIconValue = null,
        parentCategoryIconKeyValue = null,
        isIncome = paymentType == PaymentTypeIds.INCOME,
        paymentTypeId = paymentType,
        paymentTypeName = "",
        transferGroupId = null,
        transferDirection = transferDirection,
        description = null
    )
}
