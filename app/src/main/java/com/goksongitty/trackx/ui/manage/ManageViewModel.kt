package com.goksongitty.trackx.ui.manage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goksongitty.trackx.data.repository.BudgetRepository
import com.goksongitty.trackx.data.repository.CategoryRepository
import com.goksongitty.trackx.data.repository.RepositoryResult
import com.goksongitty.trackx.domain.BudgetCalculator
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.Category
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId

class ManageViewModel(
    private val categoryRepository: CategoryRepository,
    private val budgetRepository: BudgetRepository,
    appRefreshEvents: Flow<Unit> = emptyFlow(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        ManageUiState(periodStart = BudgetCalculator.monthStart(System.currentTimeMillis()))
    )
    val uiState: StateFlow<ManageUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(categoryRepository.observeCategories(), budgetRepository.observeBudgets()) {
                    categories, budgets -> categories to budgets
            }.collect { (categories, budgets) ->
                _uiState.update {
                    it.copy(
                        periodStart = BudgetCalculator.monthStart(System.currentTimeMillis()),
                        categories = categories,
                        budgets = budgets,
                        isLoading = false,
                    )
                }
            }
        }
        viewModelScope.launch {
            appRefreshEvents.collect { refreshPeriod() }
        }
    }

    private fun refreshPeriod() {
        val current = BudgetCalculator.monthStart(System.currentTimeMillis(), ZoneId.systemDefault())
        _uiState.update { if (it.periodStart == current) it else it.copy(periodStart = current) }
    }

    fun addCategory(category: Category) {
        viewModelScope.launch {
            runCategoryAction(categoryRepository.addCategory(category), "Category added.")
        }
    }
    fun updateCategory(category: Category) {
        viewModelScope.launch {
            runCategoryAction(categoryRepository.updateCategory(category), "Category updated.")
        }
    }
    fun archiveCategory(categoryId: Long) {
        viewModelScope.launch {
            runCategoryAction(categoryRepository.archiveCategory(categoryId), "Category archived.")
        }
    }
    fun unarchiveCategory(categoryId: Long) {
        viewModelScope.launch {
            val category = _uiState.value.categories.firstOrNull { it.id == categoryId } ?: return@launch
            runCategoryAction(categoryRepository.updateCategory(category.copy(isArchived = false)), "Category restored.")
        }
    }
    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch {
            runCategoryAction(categoryRepository.deleteCategory(categoryId), "Category deleted.")
        }
    }

    private fun runCategoryAction(result: RepositoryResult<*>, success: String) {
        clearMessages()
        when (result) {
            is RepositoryResult.Success -> _uiState.update { it.copy(successMessage = success) }
            is RepositoryResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
        }
    }

    fun saveBudget(budget: Budget) {
        viewModelScope.launch {
            clearMessages()
            when (val result = budgetRepository.saveBudget(budget)) {
                is RepositoryResult.Success -> _uiState.update { it.copy(successMessage = "Budget saved.") }
                is RepositoryResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun deleteBudget(budgetId: Long) {
        viewModelScope.launch {
            clearMessages()
            when (val result = budgetRepository.deleteBudget(budgetId)) {
                is RepositoryResult.Success -> _uiState.update { it.copy(successMessage = "Budget deleted.") }
                is RepositoryResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
