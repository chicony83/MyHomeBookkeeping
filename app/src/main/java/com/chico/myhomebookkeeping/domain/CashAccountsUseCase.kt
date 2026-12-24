package com.chico.myhomebookkeeping.domain

import com.chico.myhomebookkeeping.db.dao.CashAccountDao
import com.chico.myhomebookkeeping.db.entity.CashAccount
import com.chico.myhomebookkeeping.ui.firstLaunch.FirstLaunchViewModel
import com.chico.myhomebookkeeping.utils.launchForResult

object CashAccountsUseCase {
    suspend fun addNewCashAccount(
        db: CashAccountDao,
        newCashAccount: CashAccount,
    ): Long {
        return db.addCashAccount(newCashAccount)
    }

    suspend fun getOneCashAccountById(
        db: CashAccountDao,
        id: Int
    ): CashAccount? {
        return launchForResult {
            db.getOneCashAccount(id)
        }
    }

    suspend fun changeCashAccountLine(
        db: CashAccountDao,
        id: Int,
        name: String,
        number: String,
        iconKey: String
    ): Int {
        return db.changeLine(id = id, name = name, number = number, iconKey = iconKey)
    }

    suspend fun getAllCashAccountsSortNameAsc(db: CashAccountDao): List<CashAccount> {
        return db.getAllCashAccountsSortNameAsc()
    }

    suspend fun getDefaultCashAccount(db: CashAccountDao): CashAccount? {
        return db.getDefaultCashAccount() ?: db.getFirstCashAccount()
    }

    suspend fun setDefaultCashAccount(db: CashAccountDao, id: Int): Int {
        return db.setDefaultCashAccount(id)
    }

    suspend fun getAllCashAccountsSortIdAsc(db:CashAccountDao):List<CashAccount>{
        return db.getAllCashAccountsSortIdAsc()
    }
}
