package com.chico.myhomebookkeeping.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Update
import androidx.room.Query
import com.chico.myhomebookkeeping.db.entity.Event
import com.chico.myhomebookkeeping.db.entity.PaymentEvent

@Dao
interface EventDao {
    @Query("SELECT * FROM event_table ORDER BY name COLLATE NOCASE") suspend fun getAll(): List<Event>
    @Query("SELECT * FROM event_table WHERE auto_assign = 1 AND (start_time IS NULL OR start_time <= :timestamp) AND (end_time IS NULL OR end_time >= :timestamp)") suspend fun getAutoAssigned(timestamp: Long): List<Event>
    @Insert suspend fun insert(event: Event): Long
    @Update suspend fun update(event: Event): Int
    @Query("DELETE FROM event_table WHERE event_id = :eventId") suspend fun delete(eventId: Long)
    @Query("DELETE FROM payment_event_table WHERE event_id = :eventId") suspend fun removeEventLinks(eventId: Long)
    @Query("DELETE FROM payment_event_table WHERE payment_id = :paymentId") suspend fun removePaymentLinks(paymentId: Long)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun addPaymentEvents(events: List<PaymentEvent>)
    @Query("SELECT event_id FROM payment_event_table WHERE payment_id = :paymentId") suspend fun getEventIdsForPayment(paymentId: Long): List<Long>
}
