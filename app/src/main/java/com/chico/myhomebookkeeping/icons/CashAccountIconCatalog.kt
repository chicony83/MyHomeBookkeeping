package com.chico.myhomebookkeeping.icons

import com.chico.myhomebookkeeping.R
import com.chico.myhomebookkeeping.enums.icon.names.CashAccountIconNames

object CashAccountIconCatalog {
    fun drawable(iconName: CashAccountIconNames): Int {
        return when (iconName) {
            CashAccountIconNames.Card -> R.drawable.cash_account_card
            CashAccountIconNames.Cash -> R.drawable.cash_account_cash
            CashAccountIconNames.CardOff -> R.drawable.cash_account_credit_card_off
        }
    }
}
