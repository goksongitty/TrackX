package com.goksongitty.trackx.ui.expense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.BudgetPeriodType
import com.goksongitty.trackx.domain.model.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetDialog(
    periodStart: Long,
    categories: List<Category>,
    existingBudgets: List<Budget>,
    onDismiss: () -> Unit,
    onSave: (Budget) -> Unit,
) {
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember {
        mutableStateOf<Category?>(null)
    }
    val existing = existingBudgets.firstOrNull {
        it.periodStart == periodStart && it.categoryId == selectedCategory?.id
    }
    var amount by remember(selectedCategory) {
        mutableStateOf(
            existingBudgets.firstOrNull {
                it.periodStart == periodStart && it.categoryId == selectedCategory?.id
            }?.let { ExpenseFormat.formatAmountMinor(it.limitMinor) }.orEmpty()
        )
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set monthly budget") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ExposedDropdownMenuBox(
                    expanded = categoryMenuExpanded,
                    onExpandedChange = { categoryMenuExpanded = it },
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "Overall monthly budget",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Budget type") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded)
                        },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Overall monthly budget") },
                            onClick = {
                                selectedCategory = null
                                categoryMenuExpanded = false
                            },
                        )
                        categories.filter { !it.isArchived }.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    selectedCategory = category
                                    categoryMenuExpanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Limit (INR)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMessage != null) {
                    Text(errorMessage!!)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val limitMinor = ExpenseFormat.parseAmountMinor(amount)
                if (limitMinor == null || limitMinor <= 0) {
                    errorMessage = "Enter a valid positive budget."
                } else {
                    val now = System.currentTimeMillis()
                    val existingBudget = existingBudgets.firstOrNull {
                        it.periodStart == periodStart && it.categoryId == selectedCategory?.id
                    }
                    onSave(
                        Budget(
                            id = existingBudget?.id ?: 0,
                            periodType = BudgetPeriodType.MONTHLY,
                            periodStart = periodStart,
                            limitMinor = limitMinor,
                            categoryId = selectedCategory?.id,
                            createdAt = existingBudget?.createdAt ?: now,
                            updatedAt = now,
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
