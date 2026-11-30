package com.goksongitty.trackx.ui.expense

import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)
