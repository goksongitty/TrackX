package com.goksongitty.trackx.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.goksongitty.trackx.data.local.TrackXDatabase
import com.goksongitty.trackx.data.repository.BudgetRepositoryImpl
import com.goksongitty.trackx.data.repository.CategoryRepositoryImpl
import com.goksongitty.trackx.data.repository.ExpenseRepositoryImpl
import com.goksongitty.trackx.ui.dashboard.DashboardViewModel
import com.goksongitty.trackx.ui.expenses.ExpenseListViewModel
import com.goksongitty.trackx.ui.manage.ManageViewModel

class AppContainer(context: Context) {
    val database: TrackXDatabase = TrackXDatabase.getInstance(context)
    val expenseRepository = ExpenseRepositoryImpl(database.expenseDao(), database.categoryDao())
    val categoryRepository = CategoryRepositoryImpl(database.categoryDao())
    val budgetRepository = BudgetRepositoryImpl(database.budgetDao(), database.categoryDao())

    fun viewModelFactory(): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
                modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                    DashboardViewModel(expenseRepository, categoryRepository, budgetRepository) as T
                modelClass.isAssignableFrom(ExpenseListViewModel::class.java) ->
                    ExpenseListViewModel(expenseRepository, categoryRepository) as T
                modelClass.isAssignableFrom(ManageViewModel::class.java) ->
                    ManageViewModel(categoryRepository, budgetRepository) as T
                else -> throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
}
