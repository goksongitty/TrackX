package com.goksongitty.trackx.ui.expenses

import com.goksongitty.trackx.data.repository.CategoryRepository
import com.goksongitty.trackx.data.repository.ExpenseRepository
import com.goksongitty.trackx.data.repository.RepositoryResult
import com.goksongitty.trackx.domain.DateFilterPreset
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
class ExpenseListViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setMain() { Dispatchers.setMain(dispatcher) }
    @After fun reset() { Dispatchers.resetMain() }

    @Test
    fun searchCategoryAndDateFilteringAndCrud() = runTest(dispatcher) {
        val now = System.currentTimeMillis()
        val expense = Expense(id = 1, amountMinor = 100, currencyCode = "INR", occurredAt = now, categoryId = 1, merchantName = "Canteen", note = "Lunch", sourceType = ExpenseSource.MANUAL, createdAt = now, updatedAt = now)
        val expenseRepo = FakeExpenseRepository(expense)
        val vm = ExpenseListViewModel(expenseRepo, FakeCategoryRepository(), ZoneId.systemDefault())
        dispatcher.scheduler.advanceUntilIdle()
        vm.setSearchQuery("cante")
        vm.setCategory(1)
        vm.setDateFilter(DateFilterPreset.THIS_MONTH)
        assertEquals(1, vm.uiState.first().filteredExpenses.size)

        vm.addExpense(expense.copy(id = 0))
        vm.updateExpense(expense.copy(amountMinor = 200))
        vm.deleteExpense(expense.id)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("Expense deleted.", vm.uiState.first().successMessage)
    }

    private class FakeExpenseRepository(expense: Expense) : ExpenseRepository {
        private val flow = MutableStateFlow(listOf(expense))
        override fun observeExpenses(): Flow<List<Expense>> = flow
        override suspend fun addExpense(expense: Expense): RepositoryResult<Expense> {
            flow.value = flow.value + expense.copy(id = 2)
            return RepositoryResult.Success(expense)
        }
        override suspend fun updateExpense(expense: Expense): RepositoryResult<Expense> {
            flow.value = listOf(expense)
            return RepositoryResult.Success(expense)
        }
        override suspend fun deleteExpense(expenseId: Long): RepositoryResult<Unit> {
            flow.value = emptyList()
            return RepositoryResult.Success(Unit)
        }
    }
    private class FakeCategoryRepository : CategoryRepository {
        private val flow = MutableStateFlow(listOf(Category(id = 1, name = "Food", createdAt = 1)))
        override fun observeCategories(): Flow<List<Category>> = flow
        override suspend fun addCategory(category: Category): RepositoryResult<Category> = RepositoryResult.Success(category)
        override suspend fun updateCategory(category: Category): RepositoryResult<Category> = RepositoryResult.Success(category)
        override suspend fun archiveCategory(categoryId: Long): RepositoryResult<Unit> = RepositoryResult.Success(Unit)
        override suspend fun deleteCategory(categoryId: Long): RepositoryResult<Unit> = RepositoryResult.Success(Unit)
    }
}
