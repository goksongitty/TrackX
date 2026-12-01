package com.goksongitty.trackx.ui.dashboard

import com.goksongitty.trackx.domain.CategorySpend
import com.goksongitty.trackx.domain.MonthComparison
import com.goksongitty.trackx.domain.model.BudgetSummary
import com.goksongitty.trackx.domain.model.Category

data class DashboardUiState(
    val todayMinor: Long = 0,
    val weekMinor: Long = 0,
    val monthMinor: Long = 0,
    val monthComparison: MonthComparison? = null,
    val overallBudgetSummary: BudgetSummary? = null,
    val categoryBudgetSummaries: List<BudgetSummary> = emptyList(),
    val categorySpends: List<CategorySpend> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
)
