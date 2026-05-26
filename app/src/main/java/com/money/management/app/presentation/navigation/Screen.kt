package com.money.management.app.presentation.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Salary : Screen("salary")
    object Expense : Screen("expense")
    object Budget : Screen("budget")
    object SavingGoals : Screen("saving_goals")
    object Reports : Screen("reports")
    object Settings : Screen("settings")
}
