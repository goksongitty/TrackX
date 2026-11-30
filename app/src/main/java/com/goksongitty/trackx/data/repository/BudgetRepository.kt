package com.goksongitty.trackx.data.repository

import com.goksongitty.trackx.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun observeBudgets(): Flow<List<Budget>>

    suspend fun getOverallBudget(periodStart: Long): Budget?

    suspend fun getCategoryBudget(periodStart: Long, categoryId: Long): Budget?

    suspend fun saveBudget(budget: Budget): RepositoryResult<Budget>

    suspend fun deleteBudget(budgetId: Long): RepositoryResult<Unit>
}
