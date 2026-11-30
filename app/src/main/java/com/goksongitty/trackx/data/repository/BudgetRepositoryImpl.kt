package com.goksongitty.trackx.data.repository

import com.goksongitty.trackx.data.local.dao.BudgetDao
import com.goksongitty.trackx.data.local.dao.CategoryDao
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.validation.BudgetValidator
import com.goksongitty.trackx.domain.validation.ValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetRepositoryImpl(
    private val budgetDao: BudgetDao,
    private val categoryDao: CategoryDao,
) : BudgetRepository {
    override fun observeBudgets(): Flow<List<Budget>> =
        budgetDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getOverallBudget(periodStart: Long): Budget? =
        budgetDao.getOverallBudget(periodStart)?.toDomain()

    override suspend fun getCategoryBudget(periodStart: Long, categoryId: Long): Budget? =
        budgetDao.getCategoryBudget(periodStart, categoryId)?.toDomain()

    override suspend fun saveBudget(budget: Budget): RepositoryResult<Budget> {
        val validation = BudgetValidator.validate(budget)
        if (validation is ValidationResult.Error) {
            return RepositoryResult.Error(validation.message)
        }
        if (budget.categoryId != null && categoryDao.getById(budget.categoryId) == null) {
            return RepositoryResult.Error("The selected category does not exist.")
        }
        return try {
            val existing = if (budget.categoryId == null) {
                budgetDao.getOverallBudget(budget.periodStart)
            } else {
                budgetDao.getCategoryBudget(budget.periodStart, budget.categoryId)
            }
            val saved = if (budget.id > 0) {
                budgetDao.update(budget.toEntity())
                budget
            } else if (existing != null) {
                val updated = budget.copy(id = existing.id, createdAt = existing.createdAt)
                budgetDao.update(updated.toEntity())
                updated
            } else {
                val savedBudget = budget.copy(id = 0)
                val id = budgetDao.insert(savedBudget.toEntity())
                savedBudget.copy(id = id)
            }
            RepositoryResult.Success(saved)
        } catch (_: Exception) {
            RepositoryResult.Error("Could not save the budget.")
        }
    }

    override suspend fun deleteBudget(budgetId: Long): RepositoryResult<Unit> {
        if (budgetId <= 0) return RepositoryResult.Error("Cannot delete an invalid budget.")
        if (budgetDao.getById(budgetId) == null) {
            return RepositoryResult.Error("The budget no longer exists.")
        }
        return try {
            budgetDao.deleteById(budgetId)
            RepositoryResult.Success(Unit)
        } catch (_: Exception) {
            RepositoryResult.Error("Could not delete the budget.")
        }
    }
}
