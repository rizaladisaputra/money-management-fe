package com.money.management.app.domain.model

data class User(
    val id: String,
    val email: String,
    val fullName: String,
    val currency: String,
    val phone: String? = null
)

data class Category(
    val id: String,
    val name: String,
    val type: String,
    val icon: String?,
    val color: String?
)

data class Salary(
    val id: String,
    val amount: Double,
    val type: String,
    val source: String,
    val receivedDate: String
)

data class Transaction(
    val id: String,
    val categoryId: String,
    val type: String,
    val amount: Double,
    val description: String,
    val date: String,
    val referenceId: String?,
    val category: Category?
)

data class Budget(
    val id: String,
    val categoryId: String,
    val amount: Double,
    val startDate: String,
    val endDate: String,
    val category: Category?
)

data class BudgetProgress(
    val budget: Budget,
    val spentAmount: Double,
    val percentage: Double,
    val exceededLimit: Boolean
)

data class SavingGoal(
    val id: String,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val deadline: String
)

data class SavingSimulation(
    val savingGoal: SavingGoal,
    val monthsRemaining: Double,
    val requiredMonthlySavings: Double,
    val requiredWeeklySavings: Double
)

data class CategoryExpense(
    val categoryId: String,
    val categoryName: String,
    val color: String,
    val amount: Double,
    val percentage: Double
)

data class DashboardSummary(
    val totalBalance: Double,
    val monthIncome: Double,
    val monthExpense: Double,
    val remainingCash: Double,
    val recentTransactions: List<Transaction>,
    val categoryBreakdown: List<CategoryExpense>
)

data class CashflowPoint(
    val date: String,
    val totalIncome: Double,
    val totalExpense: Double
)

data class MonthlyReport(
    val id: String,
    val userId: String,
    val month: Int,
    val year: Int,
    val totalIncome: Double,
    val totalExpense: Double,
    val totalSavings: Double,
    val netSavings: Double
)

data class CategorySummary(
    val categoryId: String,
    val categoryName: String,
    val categoryColor: String?,
    val total: Double,
    val transactionCount: Int
)

data class FinancialReport(
    val totalIncome: Double,
    val totalExpense: Double,
    val netCashflow: Double,
    val savingsRate: Double,
    val expenseByCategory: List<CategorySummary>,
    val cashflowPoints: List<CashflowPoint>
)
