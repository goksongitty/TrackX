package com.goksongitty.trackx.ui.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.goksongitty.trackx.domain.DateFilterPreset
import com.goksongitty.trackx.domain.model.Expense
import com.goksongitty.trackx.ui.expense.ExpenseFormat
import com.goksongitty.trackx.ui.expense.ExpenseFormDialog

@Composable
fun ExpenseListScreen(
    uiState: ExpenseListUiState,
    onSearchQuery: (String) -> Unit,
    onCategoryFilter: (Long?) -> Unit,
    onDateFilter: (DateFilterPreset) -> Unit,
    onAddExpense: (Expense) -> Unit,
    onUpdateExpense: (Expense) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onEnsureDefaultCategories: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showForm by remember { mutableStateOf(false) }
    var expenseToEdit by remember { mutableStateOf<Expense?>(null) }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }

    LaunchedEffect(Unit) { onEnsureDefaultCategories() }

    Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQuery,
            label = { Text("Search merchant or notes") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                DateFilter.forEach { preset ->
                    FilterChip(
                        selected = uiState.dateFilter == preset.value,
                        onClick = { onDateFilter(preset.value) },
                        label = { Text(preset.label) },
                    )
                }
            }
            item {
                FilterChip(
                    selected = uiState.selectedCategoryId == null,
                    onClick = { onCategoryFilter(null) },
                    label = { Text("All categories") },
                )
            }
            items(uiState.categories.filter { !it.isArchived }, key = { it.id }) { category ->
                FilterChip(
                    selected = uiState.selectedCategoryId == category.id,
                    onClick = { onCategoryFilter(category.id) },
                    label = { Text(category.name) },
                )
            }
        }

        if (uiState.filteredExpenses.isEmpty() && !uiState.isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("No matching expenses")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.filteredExpenses, key = { it.id }) { expense ->
                    ExpenseListCard(
                        expense = expense,
                        categoryName = uiState.categories.firstOrNull { it.id == expense.categoryId }?.name
                            ?: "Uncategorised",
                        onEdit = {
                            expenseToEdit = expense
                            showForm = true
                        },
                        onDelete = { expenseToDelete = expense },
                    )
                }
            }
        }
    }

    androidx.compose.material3.FloatingActionButton(
        onClick = {
            expenseToEdit = null
            showForm = true
        },
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(16.dp),
    ) { Icon(Icons.Filled.Add, contentDescription = "Add expense") }

    if (showForm) {
        ExpenseFormDialog(
            expense = expenseToEdit,
            categories = uiState.categories,
            onDismiss = { showForm = false },
            onSave = { expense ->
                if (expense.id == 0L) onAddExpense(expense) else onUpdateExpense(expense)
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
                TextButton(onClick = {
                    onDeleteExpense(expenseToDelete!!.id)
                    expenseToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { expenseToDelete = null }) { Text("Cancel") } },
        )
    }
}

}

private data class DateChip(val label: String, val value: DateFilterPreset)
private val DateFilter = listOf(
    DateChip("All", DateFilterPreset.ALL),
    DateChip("Today", DateFilterPreset.TODAY),
    DateChip("This Week", DateFilterPreset.THIS_WEEK),
    DateChip("This Month", DateFilterPreset.THIS_MONTH),
)

@Composable
private fun ExpenseListCard(
    expense: Expense,
    categoryName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(expense.merchantName?.takeIf { it.isNotBlank() } ?: categoryName, fontWeight = FontWeight.Bold)
                Text(categoryName)
                Text(ExpenseFormat.formatDate(expense.occurredAt))
                expense.note?.takeIf { it.isNotBlank() }?.let { Text(it) }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${expense.currencyCode} ${ExpenseFormat.formatAmountMinor(expense.amountMinor)}", fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit expense") }
                    IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete expense") }
                }
            }
        }
    }
}
