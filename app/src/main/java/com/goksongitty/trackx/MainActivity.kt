package com.goksongitty.trackx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.goksongitty.trackx.data.local.TrackXDatabase
import com.goksongitty.trackx.data.repository.CategoryRepositoryImpl
import com.goksongitty.trackx.data.repository.BudgetRepositoryImpl
import com.goksongitty.trackx.data.repository.ExpenseRepositoryImpl
import com.goksongitty.trackx.ui.theme.TrackXTheme
import com.goksongitty.trackx.ui.expense.ExpenseScreen
import com.goksongitty.trackx.ui.expense.ExpenseViewModel

class MainActivity : ComponentActivity() {
    private var expenseViewModel: ExpenseViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = TrackXDatabase.getInstance(applicationContext)
        val expenseRepository = ExpenseRepositoryImpl(
            database.expenseDao(),
            database.categoryDao(),
        )
        val categoryRepository = CategoryRepositoryImpl(database.categoryDao())
        val budgetRepository = BudgetRepositoryImpl(database.budgetDao(), database.categoryDao())

        setContent {
            TrackXTheme {
                val expenseViewModel: ExpenseViewModel = viewModel(
                    factory = ExpenseViewModelFactory(
                        expenseRepository,
                        categoryRepository,
                        budgetRepository,
                    )
                )
                this@MainActivity.expenseViewModel = expenseViewModel
                val uiState by expenseViewModel.uiState.collectAsState()
                ExpenseScreen(
                    uiState = uiState,
                    onAddExpense = expenseViewModel::addExpense,
                    onUpdateExpense = expenseViewModel::updateExpense,
                    onDeleteExpense = expenseViewModel::deleteExpense,
                    onRefreshPeriod = expenseViewModel::refreshPeriod,
                    onClearMessages = expenseViewModel::clearMessages,
                    onAddCategory = expenseViewModel::addCategory,
                    onUpdateCategory = expenseViewModel::updateCategory,
                    onArchiveCategory = expenseViewModel::archiveCategory,
                    onDeleteCategory = expenseViewModel::deleteCategory,
                    onSaveBudget = expenseViewModel::saveBudget,
                    onDeleteBudget = expenseViewModel::deleteBudget,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        expenseViewModel?.refreshPeriod()
    }
}

class ExpenseViewModelFactory(
    private val expenseRepository: ExpenseRepositoryImpl,
    private val categoryRepository: CategoryRepositoryImpl,
    private val budgetRepository: BudgetRepositoryImpl,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseViewModel(expenseRepository, categoryRepository, budgetRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}