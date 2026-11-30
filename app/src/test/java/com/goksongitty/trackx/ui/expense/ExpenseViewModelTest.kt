package com.goksongitty.trackx.ui.expense

import com.goksongitty.trackx.data.repository.CategoryRepository
import com.goksongitty.trackx.data.repository.ExpenseRepository
import com.goksongitty.trackx.data.repository.RepositoryResult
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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun addExpensePublishesSuccessMessageAndUpdatedFlow() = runTest(dispatcher) {
        val repository = FakeExpenseRepository()
        val viewModel = ExpenseViewModel(repository, FakeCategoryRepository())

        viewModel.addExpense(validExpense())
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("Expense added.", viewModel.uiState.first().successMessage)
        assertEquals(1, viewModel.uiState.first().expenses.size)
    }

    @Test
    fun repositoryErrorIsExposedAsUiError() = runTest(dispatcher) {
        val repository = FakeExpenseRepository(errorMessage = "Amount must be greater than zero.")
        val viewModel = ExpenseViewModel(repository, FakeCategoryRepository())

        viewModel.addExpense(validExpense().copy(amountMinor = 0))
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.first()
        assertEquals("Amount must be greater than zero.", state.errorMessage)
        assertNull(state.successMessage)
    }

    private fun validExpense() = Expense(
        amountMinor = 1250,
        currencyCode = "INR",
        occurredAt = 1_735_689_600_000,
        categoryId = 1,
        merchantName = "Canteen",
        note = "Lunch",
        sourceType = ExpenseSource.MANUAL,
        detectionId = null,
        createdAt = 1_735_689_600_000,
        updatedAt = 1_735_689_600_000,
    )

    private class FakeExpenseRepository(
        private val errorMessage: String? = null,
    ) : ExpenseRepository {
        private val expenses = MutableStateFlow<List<Expense>>(emptyList())

        override fun observeExpenses(): Flow<List<Expense>> = expenses

        override suspend fun addExpense(expense: Expense): RepositoryResult<Expense> {
            if (errorMessage != null) {
                return RepositoryResult.Error(errorMessage)
            }
            val saved = expense.copy(id = 1)
            expenses.value = listOf(saved)
            return RepositoryResult.Success(saved)
        }

        override suspend fun updateExpense(expense: Expense): RepositoryResult<Expense> =
            RepositoryResult.Success(expense)

        override suspend fun deleteExpense(expenseId: Long): RepositoryResult<Unit> =
            RepositoryResult.Success(Unit)
    }

    private class FakeCategoryRepository : CategoryRepository {
        private val categories = MutableStateFlow<List<Category>>(
            listOf(Category(id = 1, name = "Food", createdAt = 1_735_689_600_000))
        )

        override fun observeCategories(): Flow<List<Category>> = categories

        override suspend fun addCategory(category: Category): RepositoryResult<Category> =
            RepositoryResult.Success(category)

        override suspend fun updateCategory(category: Category): RepositoryResult<Category> =
            RepositoryResult.Success(category)

        override suspend fun archiveCategory(categoryId: Long): RepositoryResult<Unit> =
            RepositoryResult.Success(Unit)

        override suspend fun deleteCategory(categoryId: Long): RepositoryResult<Unit> =
            RepositoryResult.Success(Unit)
    }
}
