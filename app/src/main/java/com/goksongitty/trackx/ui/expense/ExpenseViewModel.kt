package com.goksongitty.trackx.ui.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goksongitty.trackx.data.repository.CategoryRepository
import com.goksongitty.trackx.data.repository.BudgetRepository
import com.goksongitty.trackx.data.repository.ExpenseRepository
import com.goksongitty.trackx.data.repository.RepositoryResult
import com.goksongitty.trackx.domain.BudgetCalculator
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId

class ExpenseViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val budgetRepository: BudgetRepository? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    init {
        refreshPeriod()
        viewModelScope.launch {
            if (categoryRepository.observeCategories().first().isNotEmpty()) return@launch
            val now = System.currentTimeMillis()
            listOf("Food", "Transport", "Shopping", "Bills", "Other").forEach { name ->
                when (val result = categoryRepository.addCategory(Category(name = name, createdAt = now))) {
                    is RepositoryResult.Success -> Unit
                    is RepositoryResult.Error -> {
                        _uiState.update { it.copy(errorMessage = result.message) }
                        return@launch
                    }
                }
            }
        }
        viewModelScope.launch {
            expenseRepository.observeExpenses().collect { expenses ->
                _uiState.update {
                    it.copy(expenses = expenses, isLoading = false)
                }
                recalculateBudgetSummaries()
            }
        }
        viewModelScope.launch {
            categoryRepository.observeCategories().collect { categories ->
                _uiState.update {
                    it.copy(categories = categories)
                }
                recalculateBudgetSummaries()
            }
        }
        if (budgetRepository != null) {
            viewModelScope.launch {
                budgetRepository.observeBudgets().collect { budgets ->
                    _uiState.update { it.copy(budgets = budgets) }
                    recalculateBudgetSummaries()
                }
            }
        }
    }

    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            clearMessage()
            when (val result = expenseRepository.addExpense(expense)) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(successMessage = "Expense added.")
                    }
                }
                is RepositoryResult.Error -> {
                    _uiState.update {
                        it.copy(errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            clearMessage()
            when (val result = expenseRepository.updateExpense(expense)) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(successMessage = "Expense updated.")
                    }
                }
                is RepositoryResult.Error -> {
                    _uiState.update {
                        it.copy(errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun deleteExpense(expenseId: Long) {
        viewModelScope.launch {
            clearMessage()
            when (val result = expenseRepository.deleteExpense(expenseId)) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(successMessage = "Expense deleted.")
                    }
                }
                is RepositoryResult.Error -> {
                    _uiState.update {
                        it.copy(errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun addCategory(category: Category) {
        viewModelScope.launch {
            clearMessage()
            when (val result = categoryRepository.addCategory(category)) {
                is RepositoryResult.Success -> {
                    _uiState.update {
                        it.copy(successMessage = "Category added.")
                    }
                }
                is RepositoryResult.Error -> {
                    _uiState.update {
                        it.copy(errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            clearMessage()
            when (val result = categoryRepository.updateCategory(category)) {
                is RepositoryResult.Success -> _uiState.update {
                    it.copy(successMessage = "Category renamed.")
                }
                is RepositoryResult.Error -> _uiState.update {
                    it.copy(errorMessage = result.message)
                }
            }
        }
    }

    fun archiveCategory(categoryId: Long) {
        viewModelScope.launch {
            clearMessage()
            when (val result = categoryRepository.archiveCategory(categoryId)) {
                is RepositoryResult.Success -> _uiState.update {
                    it.copy(successMessage = "Category archived.")
                }
                is RepositoryResult.Error -> _uiState.update {
                    it.copy(errorMessage = result.message)
                }
            }
        }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch {
            clearMessage()
            when (val result = categoryRepository.deleteCategory(categoryId)) {
                is RepositoryResult.Success -> _uiState.update {
                    it.copy(successMessage = "Category deleted.")
                }
                is RepositoryResult.Error -> _uiState.update {
                    it.copy(errorMessage = result.message)
                }
            }
        }
    }

    fun saveBudget(budget: Budget) {
        val repository = budgetRepository
        if (repository == null) {
            _uiState.update { it.copy(errorMessage = "Budgets are unavailable.") }
            return
        }
        viewModelScope.launch {
            clearMessage()
            when (val result = repository.saveBudget(budget)) {
                is RepositoryResult.Success -> _uiState.update {
                    it.copy(successMessage = "Budget saved.")
                }
                is RepositoryResult.Error -> _uiState.update {
                    it.copy(errorMessage = result.message)
                }
            }
        }
    }

    fun deleteBudget(budgetId: Long) {
        val repository = budgetRepository ?: return
        viewModelScope.launch {
            clearMessage()
            when (val result = repository.deleteBudget(budgetId)) {
                is RepositoryResult.Success -> _uiState.update {
                    it.copy(successMessage = "Budget deleted.")
                }
                is RepositoryResult.Error -> _uiState.update {
                    it.copy(errorMessage = result.message)
                }
            }
        }
    }

    private fun recalculateBudgetSummaries() {
        val state = _uiState.value
        if (state.periodStart == 0L) return
        val overall = state.budgets.firstOrNull {
            it.periodStart == state.periodStart && it.categoryId == null
        }
        val overallSpent = BudgetCalculator.calculateSpent(
            state.expenses,
            state.periodStart,
            categoryId = null,
        )
        val categorySummaries = state.categories
            .filter { !it.isArchived }
            .mapNotNull { category ->
                val budget = state.budgets.firstOrNull {
                    it.periodStart == state.periodStart && it.categoryId == category.id
                } ?: return@mapNotNull null
                val spent = BudgetCalculator.calculateSpent(
                    state.expenses,
                    state.periodStart,
                    category.id,
                )
                BudgetCalculator.calculate(budget, spent)
            }
        _uiState.update {
            it.copy(
                overallBudgetSummary = BudgetCalculator.calculate(overall, overallSpent),
                categoryBudgetSummaries = categorySummaries,
            )
        }
    }

    fun refreshPeriod(
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ) {
        val periodStart = BudgetCalculator.monthStart(nowMillis, zoneId)
        if (_uiState.value.periodStart == periodStart) return
        _uiState.update { it.copy(periodStart = periodStart) }
        recalculateBudgetSummaries()
    }

    fun clearMessages() {
        clearMessage()
    }

    private fun clearMessage() {
        _uiState.update {
            it.copy(errorMessage = null, successMessage = null)
        }
    }
}
