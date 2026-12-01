package com.goksongitty.trackx.ui.dashboard

import com.goksongitty.trackx.data.repository.BudgetRepository
import com.goksongitty.trackx.data.repository.CategoryRepository
import com.goksongitty.trackx.data.repository.ExpenseRepository
import com.goksongitty.trackx.data.repository.RepositoryResult
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.domain.model.ExpenseSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setMain() { Dispatchers.setMain(dispatcher) }
    @After fun reset() { Dispatchers.resetMain() }

    @Test
    fun uiStateUpdatesForExpensesAndBudget() = runTest(dispatcher) {
        val now = System.currentTimeMillis()
        val category = Category(id = 1, name = "Food", createdAt = now)
        val expense = Expense(amountMinor = 1250, currencyCode = "INR", occurredAt = now, categoryId = 1, sourceType = ExpenseSource.MANUAL, createdAt = now, updatedAt = now)
        val viewModel = DashboardViewModel(
            FakeExpenseRepository(expense),
            FakeCategoryRepository(category),
            FakeBudgetRepository(),
            ZoneId.systemDefault(),
        )
        dispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.first()
        assertEquals(1250L, state.monthMinor)
        assertEquals("Food", state.categorySpends.single().categoryName)
    }

    private class FakeExpenseRepository(expense: Expense) : ExpenseRepository {
        private val flow = MutableStateFlow(listOf(expense))
        override fun observeExpenses(): Flow<List<Expense>> = flow
        override suspend fun addExpense(expense: Expense): RepositoryResult<Expense> = RepositoryResult.Success(expense)
        override suspend fun updateExpense(expense: Expense): RepositoryResult<Expense> = RepositoryResult.Success(expense)
        override suspend fun deleteExpense(expenseId: Long): RepositoryResult<Unit> = RepositoryResult.Success(Unit)
    }
    private class FakeCategoryRepository(category: Category) : CategoryRepository {
        private val flow = MutableStateFlow(listOf(category))
        override fun observeCategories(): Flow<List<Category>> = flow
        override suspend fun addCategory(category: Category): RepositoryResult<Category> = RepositoryResult.Success(category)
        override suspend fun updateCategory(category: Category): RepositoryResult<Category> = RepositoryResult.Success(category)
        override suspend fun archiveCategory(categoryId: Long): RepositoryResult<Unit> = RepositoryResult.Success(Unit)
        override suspend fun deleteCategory(categoryId: Long): RepositoryResult<Unit> = RepositoryResult.Success(Unit)
    }
    private class FakeBudgetRepository : BudgetRepository {
        override fun observeBudgets(): Flow<List<Budget>> = MutableStateFlow(emptyList())
        override suspend fun getOverallBudget(periodStart: Long): Budget? = null
        override suspend fun getCategoryBudget(periodStart: Long, categoryId: Long): Budget? = null
        override suspend fun saveBudget(budget: Budget): RepositoryResult<Budget> = RepositoryResult.Success(budget)
        override suspend fun deleteBudget(budgetId: Long): RepositoryResult<Unit> = RepositoryResult.Success(Unit)
    }
}
