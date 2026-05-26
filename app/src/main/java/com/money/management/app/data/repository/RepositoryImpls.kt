package com.money.management.app.data.repository

import com.money.management.app.data.local.db.dao.TransactionDao
import com.money.management.app.data.local.db.entity.TransactionEntity
import com.money.management.app.data.local.preference.SessionManager
import com.money.management.app.data.remote.*
import com.money.management.app.domain.model.*
import com.money.management.app.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Mappers DTO -> Domain
fun UserDto.toDomain() = User(id, email, full_name, currency, phone)
fun CategoryDto.toDomain() = Category(id, name, type, icon, color)
fun SalaryDto.toDomain() = Salary(id, amount, type, source, received_date)
fun TransactionDto.toDomain() = Transaction(id, category_id, type, amount, description, date, reference_id, category?.toDomain())
fun BudgetDto.toDomain() = Budget(id, category_id, amount, start_date, end_date, category?.toDomain())
fun BudgetProgressDto.toDomain() = BudgetProgress(budget.toDomain(), spent_amount, percentage, exceeded_limit)
fun SavingGoalDto.toDomain() = SavingGoal(id, name, target_amount, current_amount, deadline)
fun SavingSimulationDto.toDomain() = SavingSimulation(saving_goal.toDomain(), months_remaining, required_monthly_savings, required_weekly_savings)
fun CategoryExpenseDto.toDomain() = CategoryExpense(category_id, category_name, color, amount, percentage)
fun DashboardSummaryDto.toDomain() = DashboardSummary(total_balance, month_income, month_expense, remaining_cash, recent_transactions.map { it.toDomain() }, category_breakdown.map { it.toDomain() })
fun CashflowPointDto.toDomain() = CashflowPoint(date, total_income, total_expense)
fun MonthlyReportDto.toDomain() = MonthlyReport(id, user_id, month, year, total_income, total_expense, total_savings, net_savings)

// Mapper Room Entity -> Domain
fun TransactionEntity.toDomain() = Transaction(
    id = id,
    categoryId = categoryId,
    type = type,
    amount = amount,
    description = description,
    date = date,
    referenceId = referenceId,
    category = Category(categoryId, categoryName, type, icon = "category", color = categoryColor)
)

// Mapper DTO -> Room Entity
fun TransactionDto.toEntity() = TransactionEntity(
    id = id,
    userId = user_id,
    categoryId = category_id,
    categoryName = category?.name ?: "Lainnya",
    categoryColor = category?.color ?: "#9E9E9E",
    type = type,
    amount = amount,
    description = description,
    date = date,
    referenceId = reference_id,
    createdAt = created_at
)

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: MoneyApiService,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun register(email: String, fullName: String, password: String): Result<Unit> {
        return try {
            val response = api.register(RegisterRequest(email, fullName, password))
            if (response.success && response.data != null) {
                sessionManager.saveSession(
                    accessToken = response.data.access_token,
                    refreshToken = response.data.refresh_token,
                    name = fullName,
                    email = email
                )
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.success && response.data != null) {
                // Fetch profile to get name
                sessionManager.saveSession(
                    accessToken = response.data.access_token,
                    refreshToken = response.data.refresh_token,
                    name = "", // will fetch profile later
                    email = email
                )
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            api.logout()
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            sessionManager.clearSession() // offline recovery: clear cache anyway
            Result.success(Unit)
        }
    }

    override fun isUserLoggedIn(): Flow<Boolean> = sessionManager.isUserLoggedIn
    override fun getAccessToken(): Flow<String?> = sessionManager.accessToken
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val api: MoneyApiService,
    private val sessionManager: SessionManager
) : UserRepository {

    override suspend fun getProfile(): Result<User> {
        return try {
            val response = api.getProfile()
            if (response.success && response.data != null) {
                sessionManager.updateCurrency(response.data.currency)
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(fullName: String, phone: String, currency: String): Result<User> {
        return try {
            val response = api.updateProfile(UpdateProfileRequest(fullName, phone, currency))
            if (response.success && response.data != null) {
                sessionManager.updateCurrency(response.data.currency)
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun changePassword(oldPassword: String, newPassword: String): Result<Unit> {
        return try {
            val response = api.changePassword(ChangePasswordRequest(oldPassword, newPassword))
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Singleton
class SalaryRepositoryImpl @Inject constructor(
    private val api: MoneyApiService
) : SalaryRepository {

    override suspend fun getSalaries(): Result<List<Salary>> {
        return try {
            val response = api.getSalaries()
            if (response.success && response.data != null) {
                Result.success(response.data.map { it.toDomain() })
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createSalary(amount: Double, type: String, source: String, receivedDate: String): Result<Salary> {
        return try {
            val response = api.createSalary(SalaryRequest(amount, type, source, receivedDate))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateSalary(id: String, amount: Double, type: String, source: String, receivedDate: String): Result<Salary> {
        return try {
            val response = api.updateSalary(id, SalaryRequest(amount, type, source, receivedDate))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteSalary(id: String): Result<Unit> {
        return try {
            val response = api.deleteSalary(id)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun predictSalary(): Result<Pair<Double, Double>> {
        return try {
            val response = api.predictSalary()
            if (response.success && response.data != null) {
                Result.success(Pair(response.data.current_month_estimated, response.data.next_month_estimated))
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val api: MoneyApiService,
    private val dao: TransactionDao
) : TransactionRepository {

    override suspend fun getTransactions(
        page: Int,
        pageSize: Int,
        type: String?,
        categoryId: String?,
        startDate: String?,
        endDate: String?
    ): Result<List<Transaction>> {
        return try {
            val response = api.getTransactions(page, pageSize, type, categoryId, startDate, endDate)
            if (response.success && response.data != null) {
                Result.success(response.data.items.map { it.toDomain() })
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createIncome(categoryId: String, amount: Double, source: String, description: String, date: String): Result<Transaction> {
        return try {
            val response = api.createIncome(IncomeRequest(categoryId, amount, source, description, date))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateIncome(id: String, categoryId: String, amount: Double, source: String, description: String, date: String): Result<Transaction> {
        return try {
            val response = api.updateIncome(id, IncomeRequest(categoryId, amount, source, description, date))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteIncome(id: String): Result<Unit> {
        return try {
            val response = api.deleteIncome(id)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createExpense(categoryId: String, amount: Double, recipient: String, description: String, date: String, receiptUrl: String?): Result<Transaction> {
        return try {
            val response = api.createExpense(ExpenseRequest(categoryId, amount, recipient, description, date, receiptUrl))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateExpense(id: String, categoryId: String, amount: Double, recipient: String, description: String, date: String, receiptUrl: String?): Result<Transaction> {
        return try {
            val response = api.updateExpense(id, ExpenseRequest(categoryId, amount, recipient, description, date, receiptUrl))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteExpense(id: String): Result<Unit> {
        return try {
            val response = api.deleteExpense(id)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Room operations
    override fun getCachedTransactions(): Flow<List<Transaction>> {
        return dao.getTransactionsCache().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun syncTransactionsCache(): Result<Unit> {
        return try {
            val response = api.getTransactions(page = 1, pageSize = 50)
            if (response.success && response.data != null) {
                dao.clearTransactionsCache()
                val entities = response.data.items.map { it.toEntity() }
                dao.insertTransactions(entities)
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val api: MoneyApiService
) : BudgetRepository {

    override suspend fun getBudgets(): Result<List<BudgetProgress>> {
        return try {
            val response = api.getBudgets()
            if (response.success && response.data != null) {
                Result.success(response.data.map { it.toDomain() })
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createBudget(categoryId: String, amount: Double, startDate: String, endDate: String): Result<Budget> {
        return try {
            val response = api.createBudget(BudgetRequest(categoryId, amount, startDate, endDate))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Singleton
class SavingGoalRepositoryImpl @Inject constructor(
    private val api: MoneyApiService
) : SavingGoalRepository {

    override suspend fun getSavingGoals(): Result<List<SavingGoal>> {
        return try {
            val response = api.getSavingGoals()
            if (response.success && response.data != null) {
                Result.success(response.data.map { it.toDomain() })
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createSavingGoal(name: String, targetAmount: Double, deadline: String): Result<SavingGoal> {
        return try {
            val response = api.createSavingGoal(SavingGoalRequest(name, targetAmount, deadline))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addSavings(id: String, amount: Double): Result<SavingGoal> {
        return try {
            val response = api.addSavings(id, AddSavingsRequest(amount))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun simulateSavingGoal(id: String): Result<SavingSimulation> {
        return try {
            val response = api.simulateSavingGoal(id)
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val api: MoneyApiService
) : ReportRepository {

    override suspend fun getDashboardSummary(): Result<DashboardSummary> {
        return try {
            val response = api.getDashboardSummary()
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCashflow(startDate: String, endDate: String): Result<List<CashflowPoint>> {
        return try {
            val response = api.getCashflow(startDate, endDate)
            if (response.success && response.data != null) {
                Result.success(response.data.map { it.toDomain() })
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMonthlyReport(month: Int, year: Int): Result<MonthlyReport> {
        return try {
            val response = api.getMonthlyReport(month, year)
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getYearlyReport(year: Int): Result<List<MonthlyReport>> {
        return try {
            val response = api.getYearlyReport(year)
            if (response.success && response.data != null) {
                Result.success(response.data.map { it.toDomain() })
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFinancialReport(startDate: String, endDate: String): Result<FinancialReport> {
        return try {
            val cashflowResponse = api.getCashflow(startDate, endDate)
            val dashboardResponse = api.getDashboardSummary()
            if (cashflowResponse.success && dashboardResponse.success) {
                val dashboard = dashboardResponse.data
                val cashflowPoints = cashflowResponse.data?.map { it.toDomain() } ?: emptyList()
                val totalIncome = cashflowPoints.sumOf { it.totalIncome }
                val totalExpense = cashflowPoints.sumOf { it.totalExpense }
                val categorySummaries = dashboard?.category_breakdown?.map { cat ->
                    CategorySummary(
                        categoryId = cat.category_id,
                        categoryName = cat.category_name,
                        categoryColor = cat.color,
                        total = cat.amount,
                        transactionCount = 0 // populated from transactions if needed
                    )
                } ?: emptyList()
                Result.success(
                    FinancialReport(
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        netCashflow = totalIncome - totalExpense,
                        savingsRate = if (totalIncome > 0) ((totalIncome - totalExpense) / totalIncome) * 100 else 0.0,
                        expenseByCategory = categorySummaries,
                        cashflowPoints = cashflowPoints
                    )
                )
            } else {
                Result.failure(Exception("Gagal memuat laporan keuangan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun exportReportPdf(startDate: String, endDate: String): Result<ByteArray> {
        return try {
            val response = api.exportReportPdf(startDate, endDate)
            Result.success(response.bytes())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun exportReportExcel(startDate: String, endDate: String): Result<ByteArray> {
        return try {
            val response = api.exportReportExcel(startDate, endDate)
            Result.success(response.bytes())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
