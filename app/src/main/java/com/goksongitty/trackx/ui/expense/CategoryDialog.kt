package com.goksongitty.trackx.ui.expense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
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
import com.goksongitty.trackx.domain.model.Category

@Composable
fun CategoryDialog(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onAdd: (Category) -> Unit,
    onUpdate: (Category) -> Unit,
    onArchive: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    var newName by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var editingName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage categories") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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

                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(categories, key = { it.id }) { category ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = if (editingId == category.id) editingName else category.name,
                                onValueChange = { editingName = it },
                                modifier = Modifier.weight(1f),
                                readOnly = editingId != category.id,
                            )
                            if (editingId == category.id) {
                                TextButton(onClick = {
                                    onUpdate(category.copy(name = editingName))
                                    editingId = null
                                }) { Text("Save") }
                            } else {
                                TextButton(onClick = {
                                    editingId = category.id
                                    editingName = category.name
                                }) { Text("Rename") }
                            }
                            if (!category.isArchived) {
                                TextButton(onClick = { onArchive(category.id) }) { Text("Archive") }
                            }
                            TextButton(onClick = { onDelete(category.id) }) { Text("Delete") }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        },
    )
}
