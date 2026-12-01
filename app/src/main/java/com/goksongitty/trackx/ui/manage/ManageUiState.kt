package com.goksongitty.trackx.ui.manage

import com.goksongitty.trackx.domain.model.Budget
import com.goksongitty.trackx.domain.model.Category

data class ManageUiState(
    val categories: List<Category> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    val periodStart: Long = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)
