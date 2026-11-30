package com.goksongitty.trackx.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.goksongitty.trackx.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(budget: BudgetEntity): Long

    @Update
    suspend fun update(budget: BudgetEntity)

    @Query("SELECT * FROM budgets ORDER BY periodStart DESC, categoryId ASC")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE id = :budgetId")
    suspend fun getById(budgetId: Long): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE periodStart = :periodStart AND categoryId IS NULL")
    suspend fun getOverallBudget(periodStart: Long): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE periodStart = :periodStart AND categoryId = :categoryId")
    suspend fun getCategoryBudget(periodStart: Long, categoryId: Long): BudgetEntity?

    @Query("DELETE FROM budgets WHERE id = :budgetId")
    suspend fun deleteById(budgetId: Long)
}
