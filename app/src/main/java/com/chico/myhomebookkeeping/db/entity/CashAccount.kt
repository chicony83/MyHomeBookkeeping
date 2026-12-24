package com.chico.myhomebookkeeping.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cash_account_table")
data class CashAccount(
    @ColumnInfo(name = "cash_account_name")
    val accountName: String,
    @ColumnInfo(name = "cash_account_number")
    val bankAccountNumber: String,
    @ColumnInfo(name = "icon_cash_account")
    val icon: Int?,
    @ColumnInfo(name = "is_cash_account_default")
    val isCashAccountDefault: Boolean?,
    @ColumnInfo(name = "cash_account_name_ru")
    val accountNameRu: String? = null,
    @ColumnInfo(name = "cash_account_name_pl")
    val accountNamePl: String? = null,
    @ColumnInfo(name = "cash_account_name_de")
    val accountNameDe: String? = null,
    @ColumnInfo(name = "cash_account_name_be")
    val accountNameBe: String? = null,
    @ColumnInfo(name = "cash_account_name_be_latn")
    val accountNameBeLatn: String? = null,
    @ColumnInfo(name = "icon_key")
    val iconKey: String? = null
) {
    @PrimaryKey(autoGenerate = true)
    var cashAccountId: Int? = null
}
