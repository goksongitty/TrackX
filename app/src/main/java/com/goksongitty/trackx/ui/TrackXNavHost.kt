package com.goksongitty.trackx.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.goksongitty.trackx.di.AppContainer
import com.goksongitty.trackx.ui.dashboard.DashboardScreen
import com.goksongitty.trackx.ui.dashboard.DashboardViewModel
import com.goksongitty.trackx.ui.expenses.ExpenseListScreen
import com.goksongitty.trackx.ui.expenses.ExpenseListViewModel
import com.goksongitty.trackx.ui.manage.ManageScreen
import com.goksongitty.trackx.ui.manage.ManageViewModel
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private object Routes {
    const val DASHBOARD = "dashboard"
    const val EXPENSES = "expenses"
    const val MANAGE = "manage"
}

@Composable
fun TrackXNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(appContainer) {
        appContainer.ensureDefaultCategories()?.let { snackbarHostState.showSnackbar(it) }
    }
    LaunchedEffect(appContainer) {
        while (true) {
            val zoneId = ZoneId.systemDefault()
            val now = System.currentTimeMillis()
            val nextMonthStart = LocalDate.now(zoneId)
                .plusMonths(1)
                .withDayOfMonth(1)
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()
            delay((nextMonthStart - now).coerceAtLeast(1L))
            appContainer.notifyAppRefresh()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == Routes.DASHBOARD,
                    onClick = { navController.navigate(Routes.DASHBOARD) { launchSingleTop = true } },
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                )
                NavigationBarItem(
                    selected = currentRoute == Routes.EXPENSES,
                    onClick = { navController.navigate(Routes.EXPENSES) { launchSingleTop = true } },
                    icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = "Expenses") },
                    label = { Text("Expenses") },
                )
                NavigationBarItem(
                    selected = currentRoute == Routes.MANAGE,
                    onClick = { navController.navigate(Routes.MANAGE) { launchSingleTop = true } },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "Manage") },
                    label = { Text("Manage") },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.DASHBOARD) {
                val vm: DashboardViewModel = viewModel(factory = appContainer.viewModelFactory())
                val state by vm.uiState.collectAsState()
                DashboardScreen(state)
            }
            composable(Routes.EXPENSES) {
                val vm: ExpenseListViewModel = viewModel(factory = appContainer.viewModelFactory())
                val state by vm.uiState.collectAsState()
                val message = state.errorMessage ?: state.successMessage
                LaunchedEffect(message) {
                    if (message != null) {
                        snackbarHostState.showSnackbar(message)
                        vm.clearMessages()
                    }
                }
                ExpenseListScreen(
                    uiState = state,
                    onSearchQuery = vm::setSearchQuery,
                    onCategoryFilter = vm::setCategory,
                    onDateFilter = vm::setDateFilter,
                    onAddExpense = vm::addExpense,
                    onUpdateExpense = vm::updateExpense,
                    onDeleteExpense = vm::deleteExpense,
                )
            }
            composable(Routes.MANAGE) {
                val vm: ManageViewModel = viewModel(factory = appContainer.viewModelFactory())
                val state by vm.uiState.collectAsState()
                val message = state.errorMessage ?: state.successMessage
                LaunchedEffect(message) {
                    if (message != null) {
                        snackbarHostState.showSnackbar(message)
                        vm.clearMessages()
                    }
                }
                ManageScreen(
                    uiState = state,
                    onAddCategory = vm::addCategory,
                    onUpdateCategory = vm::updateCategory,
                    onArchiveCategory = vm::archiveCategory,
                    onUnarchiveCategory = vm::unarchiveCategory,
                    onDeleteCategory = vm::deleteCategory,
                    onSaveBudget = vm::saveBudget,
                    onDeleteBudget = vm::deleteBudget,
                )
            }
        }
    }
}
