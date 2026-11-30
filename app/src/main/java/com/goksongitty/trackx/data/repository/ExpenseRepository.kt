package com.goksongitty.trackx.data.repository

import com.goksongitty.trackx.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeExpenses(): Flow<List<Expense>>

    suspend fun addExpense(expense: Expense): RepositoryResult<Expense>

    suspend fun updateExpense(expense: Expense): RepositoryResult<Expense>

    suspend fun deleteExpense(expenseId: Long): RepositoryResult<Unit>
}
