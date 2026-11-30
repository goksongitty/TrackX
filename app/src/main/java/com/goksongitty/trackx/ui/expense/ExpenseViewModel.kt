package com.goksongitty.trackx.ui.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goksongitty.trackx.data.repository.CategoryRepository
import com.goksongitty.trackx.data.repository.ExpenseRepository
import com.goksongitty.trackx.data.repository.RepositoryResult
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExpenseViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            expenseRepository.observeExpenses().collect { expenses ->
                _uiState.update {
                    it.copy(expenses = expenses, isLoading = false)
                }
            }
        }
        viewModelScope.launch {
            categoryRepository.observeCategories().collect { categories ->
                _uiState.update {
                    it.copy(categories = categories)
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

    fun ensureDefaultCategories() {
        viewModelScope.launch {
            if (_uiState.value.categories.isNotEmpty()) return@launch
            val now = System.currentTimeMillis()
            listOf("Food", "Transport", "Shopping", "Bills", "Other").forEach { name ->
                categoryRepository.addCategory(
                    Category(name = name, createdAt = now)
                )
            }
        }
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
