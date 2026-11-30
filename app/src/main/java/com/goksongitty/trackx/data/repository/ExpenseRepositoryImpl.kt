package com.goksongitty.trackx.data.repository

import com.goksongitty.trackx.data.local.dao.CategoryDao
import com.goksongitty.trackx.data.local.dao.ExpenseDao
import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.domain.validation.ExpenseValidator
import com.goksongitty.trackx.domain.validation.ValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpenseRepositoryImpl(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao,
) : ExpenseRepository {
    override fun observeExpenses(): Flow<List<Expense>> =
        expenseDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun addExpense(expense: Expense): RepositoryResult<Expense> {
        val validation = ExpenseValidator.validate(expense)
        if (validation is ValidationResult.Error) {
            return RepositoryResult.Error(validation.message)
        }
        if (categoryDao.getById(expense.categoryId) == null) {
            return RepositoryResult.Error("The selected category does not exist.")
        }
        return try {
            val entity = expense.copy(id = 0).toEntity()
            val id = expenseDao.insert(entity)
            RepositoryResult.Success(expense.copy(id = id))
        } catch (_: Exception) {
            RepositoryResult.Error("Could not save the expense.")
        }
    }

    override suspend fun updateExpense(expense: Expense): RepositoryResult<Expense> {
        val validation = ExpenseValidator.validate(expense)
        if (validation is ValidationResult.Error) {
            return RepositoryResult.Error(validation.message)
        }
        if (expense.id <= 0) {
            return RepositoryResult.Error("Cannot update an expense that has not been saved.")
        }
        if (expenseDao.getById(expense.id) == null) {
            return RepositoryResult.Error("The expense no longer exists.")
        }
        if (categoryDao.getById(expense.categoryId) == null) {
            return RepositoryResult.Error("The selected category does not exist.")
        }
        return try {
            expenseDao.update(expense.toEntity())
            RepositoryResult.Success(expense)
        } catch (_: Exception) {
            RepositoryResult.Error("Could not update the expense.")
        }
    }

    override suspend fun deleteExpense(expenseId: Long): RepositoryResult<Unit> {
        if (expenseId <= 0) {
            return RepositoryResult.Error("Cannot delete an invalid expense.")
        }
        if (expenseDao.getById(expenseId) == null) {
            return RepositoryResult.Error("The expense no longer exists.")
        }
        return try {
            expenseDao.deleteById(expenseId)
            RepositoryResult.Success(Unit)
        } catch (_: Exception) {
            RepositoryResult.Error("Could not delete the expense.")
        }
    }
}
