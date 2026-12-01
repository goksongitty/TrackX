package com.goksongitty.trackx.ui.expense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZoneId
import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    uiState: ExpenseUiState,
    onAddExpense: (Expense) -> Unit,
    onUpdateExpense: (Expense) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onRefreshPeriod: () -> Unit,
    onClearMessages: () -> Unit,
    onAddCategory: (Category) -> Unit = {},
    onUpdateCategory: (Category) -> Unit = {},
    onArchiveCategory: (Long) -> Unit = {},
    onDeleteCategory: (Long) -> Unit = {},
    onSaveBudget: (Budget) -> Unit = {},
    onDeleteBudget: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showForm by remember { mutableStateOf(false) }
    var expenseToEdit by remember { mutableStateOf<Expense?>(null) }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    var showCategories by remember { mutableStateOf(false) }
    var showBudgets by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            val zoneId = ZoneId.systemDefault()
            val nextMonthStart = LocalDate.now(zoneId)
                .plusMonths(1)
                .withDayOfMonth(1)
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()
            delay((nextMonthStart - now).coerceAtLeast(1L))
            onRefreshPeriod()
        }
    }
    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val message = uiState.errorMessage ?: uiState.successMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onClearMessages()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("TrackX") },
                actions = {
                    TextButton(onClick = { showBudgets = true }) { Text("Budgets") }
                    TextButton(onClick = { showCategories = true }) { Text("Categories") }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    expenseToEdit = null
                    showForm = true
                },
            ) {
                Text("+")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                BudgetOverviewCard(uiState = uiState)
            }
            if (uiState.expenses.isEmpty() && !uiState.isLoading) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("No expenses yet")
                        Text("Tap + to add your first expense")
                    }
                }
            } else {
                items(uiState.expenses, key = { it.id }) { expense ->
                    ExpenseCard(
                        expense = expense,
                        categoryName = uiState.categories
                            .firstOrNull { it.id == expense.categoryId }
                            ?.name
                            ?: "Uncategorised",
                        onEdit = {
                            expenseToEdit = expense
                            showForm = true
                        },
                        onDelete = {
                            expenseToDelete = expense
                        },
                    )
                }
            }
        }
    }

    if (showForm) {
        ExpenseFormDialog(
            expense = expenseToEdit,
            categories = uiState.categories,
            onDismiss = { showForm = false },
            onSave = { expense ->
                if (expense.id == 0L) {
                    onAddExpense(expense)
                } else {
                    onUpdateExpense(expense)
                }
                showForm = false
            },
        )
    }

    if (expenseToDelete != null) {
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            title = { Text("Delete expense") },
            text = { Text("This expense will be permanently removed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteExpense(expenseToDelete!!.id)
                        expenseToDelete = null
                    },
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showCategories) {
        CategoryDialog(
            categories = uiState.categories,
            onDismiss = { showCategories = false },
            onAdd = onAddCategory,
            onUpdate = onUpdateCategory,
            onArchive = onArchiveCategory,
            onDelete = onDeleteCategory,
        )
    }

    if (showBudgets) {
        BudgetDialog(
            periodStart = uiState.periodStart,
            categories = uiState.categories,
            existingBudgets = uiState.budgets,
            onDismiss = { showBudgets = false },
            onSave = { budget ->
                onSaveBudget(budget)
                showBudgets = false
            },
        )
    }
}

@Composable
private fun BudgetOverviewCard(uiState: ExpenseUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Monthly budgets", fontWeight = FontWeight.Bold)
            val overall = uiState.overallBudgetSummary
            if (overall?.limitMinor != null) {
                Text(
                    "Overall: spent ${ExpenseFormat.formatAmountMinor(overall.spentMinor)} / " +
                        "limit ${ExpenseFormat.formatAmountMinor(overall.limitMinor)}"
                )
                Text(
                    "Remaining ${ExpenseFormat.formatAmountMinor(overall.remainingMinor ?: 0)}"
                )
                LinearProgressIndicator(
                    progress = { (overall.progressPercent ?: 0).coerceIn(0, 100) / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text("Overall budget not configured")
            }
            uiState.categoryBudgetSummaries.forEach { summary ->
                val categoryName = uiState.categories
                    .firstOrNull { it.id == summary.budget?.categoryId }
                    ?.name
                    ?: "Category"
                val limit = summary.limitMinor
                if (limit != null) {
                    Text(
                        "$categoryName: spent ${ExpenseFormat.formatAmountMinor(summary.spentMinor)} / " +
                            "limit ${ExpenseFormat.formatAmountMinor(limit)}"
                    )
                    Text(
                        "Remaining ${ExpenseFormat.formatAmountMinor(summary.remainingMinor ?: 0)}"
                    )
                    LinearProgressIndicator(
                        progress = { (summary.progressPercent ?: 0).coerceIn(0, 100) / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseCard(
    expense: Expense,
    categoryName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.merchantName?.takeIf { it.isNotBlank() }
                        ?: categoryName,
                    fontWeight = FontWeight.Bold,
                )
                Text(categoryName)
                Text(ExpenseFormat.formatDate(expense.occurredAt))
                if (!expense.note.isNullOrBlank()) {
                    Text(expense.note!!)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${expense.currencyCode} ${ExpenseFormat.formatAmountMinor(expense.amountMinor)}",
                    fontWeight = FontWeight.Bold,
                )
                Row {
                    TextButton(onClick = onEdit) { Text("Edit") }
                    TextButton(onClick = onDelete) { Text("Delete") }
                }
            }
        }
    }
}
