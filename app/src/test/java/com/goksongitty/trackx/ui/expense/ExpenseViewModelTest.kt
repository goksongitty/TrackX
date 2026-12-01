package com.goksongitty.trackx.ui.expense

import com.goksongitty.trackx.data.repository.CategoryRepository
import com.goksongitty.trackx.data.repository.ExpenseRepository
import com.goksongitty.trackx.data.repository.RepositoryResult
import com.goksongitty.trackx.domain.BudgetCalculator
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
import java.time.Instant
import java.time.ZoneOffset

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

    @Test
    fun initializesDefaultCategoriesOnlyWhenDatabaseIsEmpty() = runTest(dispatcher) {
        val emptyRepository = FakeCategoryRepository(initialCategories = emptyList())
        ExpenseViewModel(FakeExpenseRepository(), emptyRepository)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(5, emptyRepository.addedCategories)
        assertEquals(
            listOf("Food", "Transport", "Shopping", "Bills", "Other"),
            emptyRepository.observeCategories().first().map { it.name },
        )

        val existingRepository = FakeCategoryRepository()
        ExpenseViewModel(FakeExpenseRepository(), existingRepository)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, existingRepository.addedCategories)
    }

    @Test
    fun refreshPeriodUpdatesWhenMonthChanges() = runTest(dispatcher) {
        val viewModel = ExpenseViewModel(FakeExpenseRepository(), FakeCategoryRepository())
        viewModel.refreshPeriod(
            Instant.parse("2024-01-31T23:59:00Z").toEpochMilli(),
            ZoneOffset.UTC,
        )
        assertEquals(
            BudgetCalculator.monthStart(
                Instant.parse("2024-01-15T12:00:00Z").toEpochMilli(),
                ZoneOffset.UTC,
            ),
            viewModel.uiState.first().periodStart,
        )

        viewModel.refreshPeriod(Instant.parse("2024-02-01T00:00:00Z").toEpochMilli(), ZoneOffset.UTC)
        assertEquals(
            BudgetCalculator.monthStart(
                Instant.parse("2024-02-15T12:00:00Z").toEpochMilli(),
                ZoneOffset.UTC,
            ),
            viewModel.uiState.first().periodStart,
        )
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

    private class FakeCategoryRepository(
        initialCategories: List<Category> =
            listOf(Category(id = 1, name = "Food", createdAt = 1_735_689_600_000)),
    ) : CategoryRepository {
        private val categories = MutableStateFlow(initialCategories)
        var addedCategories = 0
            private set

        override fun observeCategories(): Flow<List<Category>> = categories

        override suspend fun addCategory(category: Category): RepositoryResult<Category> {
            val saved = category.copy(id = (categories.value.size + 1).toLong())
            categories.value = categories.value + saved
            addedCategories++
            return RepositoryResult.Success(saved)
        }

        override suspend fun updateCategory(category: Category): RepositoryResult<Category> =
            RepositoryResult.Success(category)

        override suspend fun archiveCategory(categoryId: Long): RepositoryResult<Unit> =
            RepositoryResult.Success(Unit)

        override suspend fun deleteCategory(categoryId: Long): RepositoryResult<Unit> =
            RepositoryResult.Success(Unit)
    }
}
