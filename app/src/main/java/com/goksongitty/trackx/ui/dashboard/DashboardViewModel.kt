package com.goksongitty.trackx.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goksongitty.trackx.data.repository.BudgetRepository
import com.goksongitty.trackx.data.repository.CategoryRepository
import com.goksongitty.trackx.data.repository.ExpenseRepository
import com.goksongitty.trackx.domain.AnalyticsCalculator
import com.goksongitty.trackx.domain.BudgetCalculator
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.domain.model.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId

class DashboardViewModel(
    expenseRepository: ExpenseRepository,
    categoryRepository: CategoryRepository,
    budgetRepository: BudgetRepository,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
    appRefreshEvents: Flow<Unit> = emptyFlow(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    private var latestExpenses: List<Expense> = emptyList()
    private var latestCategories: List<Category> = emptyList()
    private var latestBudgets: List<Budget> = emptyList()

    init {
        viewModelScope.launch {
            combine(
                expenseRepository.observeExpenses(),
                categoryRepository.observeCategories(),
                budgetRepository.observeBudgets(),
            ) { expenses, categories, budgets -> Triple(expenses, categories, budgets) }
                .collect { (expenses, categories, budgets) ->
                    latestExpenses = expenses
                    latestCategories = categories
                    latestBudgets = budgets
                    update(expenses, categories, budgets)
                }
        }
        viewModelScope.launch {
            appRefreshEvents.collect {
                update(latestExpenses, latestCategories, latestBudgets)
            }
        }
    }

    private fun update(expenses: List<Expense>, categories: List<Category>, budgets: List<Budget>) {
        val now = System.currentTimeMillis()
        val today = AnalyticsCalculator.dailyRange(now, zoneId)
        val week = AnalyticsCalculator.weeklyRange(now, zoneId)
        val month = AnalyticsCalculator.monthlyRange(now, zoneId)
        val periodStart = BudgetCalculator.monthStart(now, zoneId)
        val overall = budgets.firstOrNull { it.periodStart == periodStart && it.categoryId == null }
        val overallSpent = AnalyticsCalculator.totalInRange(expenses, month.first, month.second)
        val categorySummaries = categories.filter { !it.isArchived }.mapNotNull { category ->
            val budget = budgets.firstOrNull {
                it.periodStart == periodStart && it.categoryId == category.id
            } ?: return@mapNotNull null
            val spent = BudgetCalculator.calculateSpent(expenses, periodStart, category.id, zoneId)
            BudgetCalculator.calculate(budget, spent)
        }
        _uiState.update {
            it.copy(
                todayMinor = AnalyticsCalculator.totalInRange(expenses, today.first, today.second),
                weekMinor = AnalyticsCalculator.totalInRange(expenses, week.first, week.second),
                monthMinor = overallSpent,
                monthComparison = AnalyticsCalculator.monthComparison(expenses, now, zoneId),
                overallBudgetSummary = BudgetCalculator.calculate(overall, overallSpent),
                categoryBudgetSummaries = categorySummaries,
                categorySpends = AnalyticsCalculator.categoryBreakdown(
                    expenses,
                    categories,
                    month.first,
                    month.second,
                ),
                categories = categories,
                isLoading = false,
            )
        }
    }
}
