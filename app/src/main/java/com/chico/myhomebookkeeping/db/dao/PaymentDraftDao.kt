package com.chico.myhomebookkeeping.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.chico.myhomebookkeeping.db.entity.PaymentDraft

@Dao
interface PaymentDraftDao {
    @Query("SELECT * FROM payment_draft_table WHERE category = :categoryId ORDER BY id DESC LIMIT 1")
    suspend fun getDraftForCategory(categoryId: Int): PaymentDraft?

    @Query("SELECT DISTINCT category FROM payment_draft_table WHERE category IS NOT NULL")
    suspend fun getCategoryIdsWithDrafts(): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: PaymentDraft): Long

    @Query("DELETE FROM payment_draft_table WHERE id = :id")
    suspend fun deleteDraft(id: Long)

}
