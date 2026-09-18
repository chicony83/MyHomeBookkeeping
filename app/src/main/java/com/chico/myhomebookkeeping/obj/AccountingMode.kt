package com.chico.myhomebookkeeping.obj

import android.content.Context

enum class AccountingMode {
    SIMPLE,
    FULL;

    companion object {
        fun get(context: Context): AccountingMode {
            val savedValue = context.getSharedPreferences(
                Constants.SP_NAME,
                Context.MODE_PRIVATE
            ).getString(Constants.ACCOUNTING_MODE, null)

            return values().firstOrNull { it.name == savedValue } ?: FULL
        }
    }
}
