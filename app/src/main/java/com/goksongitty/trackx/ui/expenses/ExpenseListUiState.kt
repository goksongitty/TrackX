package com.goksongitty.trackx.ui.expenses

import com.goksongitty.trackx.domain.DateFilterPreset
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense

data class ExpenseListUiState(
    val expenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val dateFilter: DateFilterPreset = DateFilterPreset.ALL,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)
