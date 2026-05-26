package com.money.management.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.money.management.app.presentation.auth.AuthViewModel
import com.money.management.app.presentation.auth.LoginScreen
import com.money.management.app.presentation.auth.RegisterScreen
import com.money.management.app.presentation.budget.BudgetScreen
import com.money.management.app.presentation.budget.BudgetViewModel
import com.money.management.app.presentation.dashboard.DashboardScreen
import com.money.management.app.presentation.dashboard.DashboardUiViewModel
import com.money.management.app.presentation.expense.ExpenseScreen
import com.money.management.app.presentation.expense.ExpenseViewModel
import com.money.management.app.presentation.report.ReportScreen
import com.money.management.app.presentation.report.ReportViewModel
import com.money.management.app.presentation.salary.SalaryScreen
import com.money.management.app.presentation.salary.SalaryViewModel
import com.money.management.app.presentation.saving.SavingGoalScreen
import com.money.management.app.presentation.saving.SavingGoalViewModel
import com.money.management.app.presentation.settings.SettingsScreen
import com.money.management.app.presentation.settings.SettingsViewModel

@Composable
fun SetupNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel()
) {
//    val isLoggedIn by authViewModel.isUserLoggedIn.collectAsState(initial = null)

    // Wait for session state resolution to prevent UI flickering
//    if (isLoggedIn == null) return

//    val startDestination = if (isLoggedIn == true) Screen.Dashboard.route else Screen.Login.route

    val startDestination = Screen.Dashboard.route
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // ─── Auth ────────────────────────────────────────────────────────────
        composable(route = Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(route = Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        // ─── Dashboard ───────────────────────────────────────────────────────
        composable(route = Screen.Dashboard.route) {
            val vm: DashboardUiViewModel = hiltViewModel()
            DashboardScreen(
                viewModel = vm,
                onNavigateToTransactions = { navController.navigate(Screen.Expense.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        // ─── Salary ──────────────────────────────────────────────────────────
        composable(route = Screen.Salary.route) {
            val vm: SalaryViewModel = hiltViewModel()
            SalaryScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ─── Expense ─────────────────────────────────────────────────────────
        composable(route = Screen.Expense.route) {
            val vm: ExpenseViewModel = hiltViewModel()
            ExpenseScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ─── Budget ──────────────────────────────────────────────────────────
        composable(route = Screen.Budget.route) {
            val vm: BudgetViewModel = hiltViewModel()
            BudgetScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ─── Saving Goals ────────────────────────────────────────────────────
        composable(route = Screen.SavingGoals.route) {
            val vm: SavingGoalViewModel = hiltViewModel()
            SavingGoalScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ─── Reports ─────────────────────────────────────────────────────────
        composable(route = Screen.Reports.route) {
            val vm: ReportViewModel = hiltViewModel()
            ReportScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ─── Settings ────────────────────────────────────────────────────────
        composable(route = Screen.Settings.route) {
            val vm: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                viewModel = vm,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
