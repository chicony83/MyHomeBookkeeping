package com.chico.myhomebookkeeping.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_draft_table")
data class PaymentDraft(
    @ColumnInfo(name = "time_stamp") val timeStamp: Long? = null,
    @ColumnInfo(name = "cash_account") val cashAccount: Int? = null,
    @ColumnInfo(name = "currency") val currency: Int? = null,
    @ColumnInfo(name = "category") val category: Int? = null,
    @ColumnInfo(name = "payment_type_id") val paymentTypeId: Int? = null,
    @ColumnInfo(name = "amount") val amount: Double? = null,
    @ColumnInfo(name = "description") val description: String? = null,
    @ColumnInfo(name = "transfer_group_id") val transferGroupId: Long? = null,
    @ColumnInfo(name = "transfer_direction") val transferDirection: Int? = null,
) {
    @PrimaryKey(autoGenerate = true)
    var id: Long? = null
}
