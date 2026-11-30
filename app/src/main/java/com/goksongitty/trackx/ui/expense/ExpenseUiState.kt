package com.goksongitty.trackx.ui.expense

import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.BudgetSummary

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val categories: List<Category> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    val periodStart: Long = 0,
    val overallBudgetSummary: BudgetSummary? = null,
    val categoryBudgetSummaries: List<BudgetSummary> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)
