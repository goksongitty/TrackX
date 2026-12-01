package com.goksongitty.trackx.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goksongitty.trackx.data.repository.CategoryRepository
import com.goksongitty.trackx.data.repository.ExpenseRepository
import com.goksongitty.trackx.data.repository.RepositoryResult
import com.goksongitty.trackx.domain.AnalyticsCalculator
import com.goksongitty.trackx.domain.DateFilterPreset
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId

class ExpenseListViewModel(
    private val expenseRepository: ExpenseRepository,
    categoryRepository: CategoryRepository,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpenseListUiState())
    val uiState: StateFlow<ExpenseListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(expenseRepository.observeExpenses(), categoryRepository.observeCategories()) {
                    expenses, categories -> expenses to categories
            }.collect { (expenses, categories) ->
                _uiState.update { it.copy(expenses = expenses, categories = categories, isLoading = false) }
                applyFilters()
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun setCategory(categoryId: Long?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        applyFilters()
    }

    fun setDateFilter(preset: DateFilterPreset) {
        _uiState.update { it.copy(dateFilter = preset) }
        applyFilters()
    }

    fun ensureDefaultCategories() {
        viewModelScope.launch {
            val current = _uiState.value.categories
            if (current.isNotEmpty()) return@launch
            val now = System.currentTimeMillis()
            listOf("Food", "Transport", "Shopping", "Bills", "Other").forEach { name ->
                categoryRepositoryForDefaults?.addCategory(Category(name = name, createdAt = now))
            }
        }
    }

    private var categoryRepositoryForDefaults: CategoryRepository? = null

    init {
        categoryRepositoryForDefaults = categoryRepository
    }

    fun addExpense(expense: Expense) = saveExpense(expense, false)
    fun updateExpense(expense: Expense) = saveExpense(expense, true)

    private fun saveExpense(expense: Expense, isUpdate: Boolean) {
        viewModelScope.launch {
            clearMessages()
            val result = if (isUpdate) {
                expenseRepository.updateExpense(expense)
            } else {
                expenseRepository.addExpense(expense)
            }
            when (result) {
                is RepositoryResult.Success -> _uiState.update {
                    it.copy(successMessage = if (isUpdate) "Expense updated." else "Expense added.")
                }
                is RepositoryResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun deleteExpense(expenseId: Long) {
        viewModelScope.launch {
            clearMessages()
            when (val result = expenseRepository.deleteExpense(expenseId)) {
                is RepositoryResult.Success -> _uiState.update { it.copy(successMessage = "Expense deleted.") }
                is RepositoryResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun applyFilters() {
        val state = _uiState.value
        val filtered = AnalyticsCalculator.filterExpenses(
            state.expenses,
            state.searchQuery,
            state.selectedCategoryId,
            state.dateFilter,
            System.currentTimeMillis(),
            zoneId,
        )
        _uiState.update { it.copy(filteredExpenses = filtered) }
    }
}
