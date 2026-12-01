package com.goksongitty.trackx.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.goksongitty.trackx.ui.expense.ExpenseFormat

@Composable
fun DashboardScreen(uiState: DashboardUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
                    Text("This Month", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "INR ${ExpenseFormat.formatAmountMinor(uiState.monthMinor)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Column {
                            Text("Today")
                            Text("INR ${ExpenseFormat.formatAmountMinor(uiState.todayMinor)}")
                        }
                        Column {
                            Text("This Week")
                            Text("INR ${ExpenseFormat.formatAmountMinor(uiState.weekMinor)}")
                        }
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(4.dp)) {
                    Text("Month-over-Month", style = MaterialTheme.typography.titleMedium)
                    val comparison = uiState.monthComparison
                    if (comparison == null) {
                        Text("No comparison available")
                    } else {
                        val change = comparison.changeMinor
                        val direction = if (change >= 0) "higher" else "lower"
                        Text(
                            "INR ${ExpenseFormat.formatAmountMinor(kotlin.math.abs(change))} $direction",
                        )
                        val percent = comparison.changePercent
                        if (percent != null) Text("${"%.1f".format(kotlin.math.abs(percent))}% change")
                        else Text("Previous month spending was zero")
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
                    Text("Overall Budget", style = MaterialTheme.typography.titleMedium)
                    val summary = uiState.overallBudgetSummary
                    if (summary?.limitMinor == null) {
                        Text("Not configured")
                    } else {
                        Text("Spent ${ExpenseFormat.formatAmountMinor(summary.spentMinor)}")
                        Text("Limit ${ExpenseFormat.formatAmountMinor(summary.limitMinor)}")
                        Text("Remaining ${ExpenseFormat.formatAmountMinor(summary.remainingMinor ?: 0)}")
                        BudgetProgress(summary.progressPercent ?: 0)
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(10.dp)) {
                    Text("Category Budgets", style = MaterialTheme.typography.titleMedium)
                    if (uiState.categoryBudgetSummaries.isEmpty()) {
                        Text("No category budgets configured")
                    } else {
                        uiState.categoryBudgetSummaries.forEach { summary ->
                            val categoryName = uiState.categories
                                .firstOrNull { it.id == summary.budget?.categoryId }
                                ?.name ?: "Category"
                            Text(categoryName, fontWeight = FontWeight.Medium)
                            Text("Spent ${ExpenseFormat.formatAmountMinor(summary.spentMinor)} / ${ExpenseFormat.formatAmountMinor(summary.limitMinor ?: 0)}")
                            Text("Remaining ${ExpenseFormat.formatAmountMinor(summary.remainingMinor ?: 0)}")
                            BudgetProgress(summary.progressPercent ?: 0)
                        }
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
                    Text("Category Breakdown", style = MaterialTheme.typography.titleMedium)
                    if (uiState.categorySpends.isEmpty()) Text("No spending this month")
                }
            }
        }
        items(uiState.categorySpends, key = { it.categoryId }) { spend ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(4.dp)) {
                    Text(spend.categoryName, fontWeight = FontWeight.Medium)
                    Text("INR ${ExpenseFormat.formatAmountMinor(spend.amountMinor)}")
                    Text("${"%.1f".format(spend.percentage)}%")
                    LinearProgressIndicator(
                        progress = { (spend.percentage / 100.0).coerceIn(0.0, 1.0).toFloat() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetProgress(percent: Int) {
    val color = when {
        percent > 100 -> MaterialTheme.colorScheme.error
        percent >= 80 -> Color(0xFFE6A700)
        else -> MaterialTheme.colorScheme.primary
    }
    LinearProgressIndicator(
        progress = { percent.coerceIn(0, 100) / 100f },
        modifier = Modifier.fillMaxWidth(),
        color = color,
    )
}
