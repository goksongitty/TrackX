package com.goksongitty.trackx.ui.manage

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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.ui.expense.BudgetDialog
import com.goksongitty.trackx.ui.expense.ExpenseFormat

@Composable
fun ManageScreen(
    uiState: ManageUiState,
    onAddCategory: (Category) -> Unit,
    onUpdateCategory: (Category) -> Unit,
    onArchiveCategory: (Long) -> Unit,
    onUnarchiveCategory: (Long) -> Unit,
    onDeleteCategory: (Long) -> Unit,
    onSaveBudget: (Budget) -> Unit,
    onDeleteBudget: (Long) -> Unit,
) {
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
                    Text("Monthly Budgets", fontWeight = FontWeight.Bold)
                    val overall = uiState.budgets.firstOrNull {
                        it.periodStart == uiState.periodStart && it.categoryId == null
                    }
                    Text(
                        "Overall: " +
                            if (overall == null) "Not configured"
                            else "INR ${ExpenseFormat.formatAmountMinor(overall.limitMinor)}"
                    )
                    if (overall != null) {
                        TextButton(onClick = { onDeleteBudget(overall.id) }) { Text("Delete overall") }
                    }
                    uiState.budgets.filter {
                        it.periodStart == uiState.periodStart && it.categoryId != null
                    }.forEach { budget ->
                        val name = uiState.categories.firstOrNull { it.id == budget.categoryId }?.name
                            ?: "Category"
                        Text("$name: INR ${ExpenseFormat.formatAmountMinor(budget.limitMinor)}")
                        TextButton(onClick = { onDeleteBudget(budget.id) }) { Text("Delete") }
                    }
                    FilledTonalButton(onClick = { showBudgetDialog = true }) { Text("Edit budgets") }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Categories", fontWeight = FontWeight.Bold)
                    FilledTonalButton(onClick = { showCategoryDialog = true }) { Text("Manage") }
                }
            }
        }
        items(uiState.categories, key = { it.id }) { category ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(6.dp)) {
                    Text(category.name, fontWeight = FontWeight.Medium)
                    Text(if (category.isArchived) "Archived" else "Active")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (category.isArchived) {
                            TextButton(onClick = { onUnarchiveCategory(category.id) }) { Text("Unarchive") }
                        } else {
                            TextButton(onClick = { onArchiveCategory(category.id) }) { Text("Archive") }
                        }
                        TextButton(onClick = { categoryToDelete = category }) { Text("Delete") }
                    }
                }
            }
        }
    }

    if (showBudgetDialog) {
        BudgetDialog(
            periodStart = uiState.periodStart,
            categories = uiState.categories,
            existingBudgets = uiState.budgets,
            onDismiss = { showBudgetDialog = false },
            onSave = {
                onSaveBudget(it)
                showBudgetDialog = false
            },
        )
    }
    if (showCategoryDialog) {
        CategoryManagementDialog(
            categories = uiState.categories,
            onDismiss = { showCategoryDialog = false },
            onAdd = onAddCategory,
            onUpdate = onUpdateCategory,
            onArchive = onArchiveCategory,
            onUnarchive = onUnarchiveCategory,
        )
    }
    if (categoryToDelete != null) {
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Delete category") },
            text = { Text("Deletion is allowed only if no expenses reference this category.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteCategory(categoryToDelete!!.id)
                    categoryToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { categoryToDelete = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun CategoryManagementDialog(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onAdd: (Category) -> Unit,
    onUpdate: (Category) -> Unit,
    onArchive: (Long) -> Unit,
    onUnarchive: (Long) -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var editingName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage categories") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("New category") },
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(onClick = {
                    if (newName.isNotBlank()) {
                        onAdd(Category(name = newName, createdAt = System.currentTimeMillis()))
                        newName = ""
                    }
                }) { Text("Add") }
                categories.forEach { category ->
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        if (editingId == category.id) {
                            OutlinedTextField(
                                value = editingName,
                                onValueChange = { editingName = it },
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = {
                                onUpdate(category.copy(name = editingName))
                                editingId = null
                            }) { Text("Save") }
                        } else {
                            Text(category.name, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                editingId = category.id
                                editingName = category.name
                            }) { Text("Rename") }
                        }
                        TextButton(onClick = {
                            if (category.isArchived) onUnarchive(category.id)
                            else onArchive(category.id)
                        }) { Text(if (category.isArchived) "Unarchive" else "Archive") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
    )
}
