package com.money.management.app.domain.repository

import com.money.management.app.domain.model.*
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun register(email: String, fullName: String, password: String): Result<Unit>
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun logout(): Result<Unit>
    fun isUserLoggedIn(): Flow<Boolean>
    fun getAccessToken(): Flow<String?>
}

interface UserRepository {
    suspend fun getProfile(): Result<User>
    suspend fun updateProfile(fullName: String, phone: String, currency: String): Result<User>
    suspend fun changePassword(oldPassword: String, newPassword: String): Result<Unit>
}

interface SalaryRepository {
    suspend fun getSalaries(): Result<List<Salary>>
    suspend fun createSalary(amount: Double, type: String, source: String, receivedDate: String): Result<Salary>
    suspend fun updateSalary(id: String, amount: Double, type: String, source: String, receivedDate: String): Result<Salary>
    suspend fun deleteSalary(id: String): Result<Unit>
    suspend fun predictSalary(): Result<Pair<Double, Double>>
}

interface TransactionRepository {
    suspend fun getTransactions(
        page: Int,
        pageSize: Int,
        type: String? = null,
        categoryId: String? = null,
        startDate: String? = null,
        endDate: String? = null
    ): Result<List<Transaction>>

    suspend fun createIncome(categoryId: String, amount: Double, source: String, description: String, date: String): Result<Transaction>
    suspend fun updateIncome(id: String, categoryId: String, amount: Double, source: String, description: String, date: String): Result<Transaction>
    suspend fun deleteIncome(id: String): Result<Unit>

    suspend fun createExpense(categoryId: String, amount: Double, recipient: String, description: String, date: String, receiptUrl: String? = null): Result<Transaction>
    suspend fun updateExpense(id: String, categoryId: String, amount: Double, recipient: String, description: String, date: String, receiptUrl: String? = null): Result<Transaction>
    suspend fun deleteExpense(id: String): Result<Unit>

    // Room local offline cache
    fun getCachedTransactions(): Flow<List<Transaction>>
    suspend fun syncTransactionsCache(): Result<Unit>
}

interface BudgetRepository {
    suspend fun getBudgets(): Result<List<BudgetProgress>>
    suspend fun createBudget(categoryId: String, amount: Double, startDate: String, endDate: String): Result<Budget>
}

interface SavingGoalRepository {
    suspend fun getSavingGoals(): Result<List<SavingGoal>>
    suspend fun createSavingGoal(name: String, targetAmount: Double, deadline: String): Result<SavingGoal>
    suspend fun addSavings(id: String, amount: Double): Result<SavingGoal>
    suspend fun simulateSavingGoal(id: String): Result<SavingSimulation>
}

interface ReportRepository {
    suspend fun getDashboardSummary(): Result<DashboardSummary>
    suspend fun getCashflow(startDate: String, endDate: String): Result<List<CashflowPoint>>
    suspend fun getMonthlyReport(month: Int, year: Int): Result<MonthlyReport>
    suspend fun getYearlyReport(year: Int): Result<List<MonthlyReport>>
    suspend fun getFinancialReport(startDate: String, endDate: String): Result<FinancialReport>
    suspend fun exportReportPdf(startDate: String, endDate: String): Result<ByteArray>
    suspend fun exportReportExcel(startDate: String, endDate: String): Result<ByteArray>
}
