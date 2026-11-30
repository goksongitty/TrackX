package com.goksongitty.trackx.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.goksongitty.trackx.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("""
        SELECT COALESCE(SUM(amountMinor), 0)
        FROM expenses
        WHERE occurredAt >= :periodStart AND occurredAt < :periodEnd
    """)
    suspend fun getOverallSpentMinor(periodStart: Long, periodEnd: Long): Long

    @Query("""
        SELECT COALESCE(SUM(amountMinor), 0)
        FROM expenses
        WHERE categoryId = :categoryId
          AND occurredAt >= :periodStart AND occurredAt < :periodEnd
    """)
    suspend fun getCategorySpentMinor(categoryId: Long, periodStart: Long, periodEnd: Long): Long

    @Query("""
        SELECT categoryId AS categoryId, SUM(amountMinor) AS totalMinor
        FROM expenses
        WHERE occurredAt >= :periodStart AND occurredAt < :periodEnd
        GROUP BY categoryId
    """)
    suspend fun getCategoryTotals(periodStart: Long, periodEnd: Long): List<CategoryExpenseTotal>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses ORDER BY occurredAt DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :expenseId")
    suspend fun getById(expenseId: Long): ExpenseEntity?

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteById(expenseId: Long)
}
