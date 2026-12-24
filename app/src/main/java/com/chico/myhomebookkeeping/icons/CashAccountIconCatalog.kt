package com.chico.myhomebookkeeping.icons

import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.enums.icon.names.CashAccountIconNames

object CashAccountIconCatalog {
    const val DEFAULT_KEY = "account_balance_wallet"

    val keys = listOf(
        "account_balance",
        "account_balance_wallet",
        "credit_card",
        "add_card",
        "credit_card_clock",
        "payments",
        "paid",
        "attach_money",
        "euro",
        "savings",
        "currency_exchange",
        "account_circle",
        "id_card"
    )

    fun key(iconName: CashAccountIconNames): String {
        return when (iconName) {
            CashAccountIconNames.Card,
            CashAccountIconNames.CardOff -> "credit_card"
            CashAccountIconNames.Cash -> "payments"
        }
    }

    fun keyForLegacyDrawable(icon: Int?): String? {
        return when (icon) {
            R.drawable.cash_account_card,
            R.drawable.cash_account_credit_card_off -> "credit_card"
            R.drawable.cash_account_cash -> "payments"
            else -> null
        }
    }

    fun drawable(iconName: CashAccountIconNames): Int {
        return when (iconName) {
            CashAccountIconNames.Card -> R.drawable.cash_account_card
            CashAccountIconNames.Cash -> R.drawable.cash_account_cash
            CashAccountIconNames.CardOff -> R.drawable.cash_account_credit_card_off
        }
    }
}
