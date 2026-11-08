package com.chico.myhomebookkeeping.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "payment_event_table",
    primaryKeys = ["payment_id", "event_id"],
    foreignKeys = [
        ForeignKey(entity = MoneyMovement::class, parentColumns = ["id"], childColumns = ["payment_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Event::class, parentColumns = ["event_id"], childColumns = ["event_id"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("payment_id"), Index("event_id")]
)
data class PaymentEvent(
    @ColumnInfo(name = "payment_id") val paymentId: Long,
    @ColumnInfo(name = "event_id") val eventId: Long
)
