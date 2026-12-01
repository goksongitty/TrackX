package com.goksongitty.trackx.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.goksongitty.trackx.data.local.TrackXDatabase
import com.goksongitty.trackx.data.repository.RepositoryResult
import com.goksongitty.trackx.data.repository.BudgetRepositoryImpl
import com.goksongitty.trackx.data.repository.CategoryRepositoryImpl
import com.goksongitty.trackx.data.repository.ExpenseRepositoryImpl
import com.goksongitty.trackx.domain.model.Category
import com.goksongitty.trackx.ui.dashboard.DashboardViewModel
import com.goksongitty.trackx.ui.expenses.ExpenseListViewModel
import com.goksongitty.trackx.ui.manage.ManageViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first

class AppContainer(context: Context) {
    val appRefreshEvents = MutableSharedFlow<Unit>(replay = 1, extraBufferCapacity = 1)
    val database: TrackXDatabase = TrackXDatabase.getInstance(context)
    val expenseRepository = ExpenseRepositoryImpl(database.expenseDao(), database.categoryDao())
    val categoryRepository = CategoryRepositoryImpl(database.categoryDao())
    val budgetRepository = BudgetRepositoryImpl(database.budgetDao(), database.categoryDao())

    suspend fun ensureDefaultCategories(): String? {
        if (categoryRepository.observeCategories().first().isNotEmpty()) return null
        val now = System.currentTimeMillis()
        listOf("Food", "Transport", "Shopping", "Bills", "Other").forEach { name ->
            when (val result = categoryRepository.addCategory(Category(name = name, createdAt = now))) {
                is RepositoryResult.Success -> Unit
                is RepositoryResult.Error -> return result.message
            }
        }
        return null
    }

    fun notifyAppRefresh() {
        appRefreshEvents.tryEmit(Unit)
    }

    fun viewModelFactory(): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
                modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                    DashboardViewModel(
                        expenseRepository,
                        categoryRepository,
                        budgetRepository,
                        appRefreshEvents = appRefreshEvents,
                    ) as T
                modelClass.isAssignableFrom(ExpenseListViewModel::class.java) ->
                    ExpenseListViewModel(
                        expenseRepository,
                        categoryRepository,
                        appRefreshEvents = appRefreshEvents,
                    ) as T
                modelClass.isAssignableFrom(ManageViewModel::class.java) ->
                    ManageViewModel(
                        categoryRepository,
                        budgetRepository,
                        appRefreshEvents = appRefreshEvents,
                    ) as T
                else -> throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
}
