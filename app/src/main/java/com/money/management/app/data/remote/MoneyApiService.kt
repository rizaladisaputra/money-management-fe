package com.money.management.app.data.remote

import okhttp3.ResponseBody
import retrofit2.http.*

// Core DTOs
data class BaseResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?,
    val errors: Any?
)

data class RegisterRequest(
    val email: String,
    val fullName: String, // Maps to full_name
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class TokenDto(
    val access_token: String,
    val refresh_token: String
)

data class UserDto(
    val id: String,
    val email: String,
    val full_name: String,
    val currency: String,
    val phone: String? = null,
    val created_at: String
)

data class UpdateProfileRequest(
    val full_name: String,
    val phone: String,
    val currency: String
)

data class ChangePasswordRequest(
    val old_password: String,
    val new_password: String
)

data class SalaryDto(
    val id: String,
    val user_id: String,
    val amount: Double,
    val type: String,
    val source: String,
    val received_date: String,
    val created_at: String
)

data class SalaryRequest(
    val amount: Double,
    val type: String,
    val source: String,
    val received_date: String
)

data class SalaryPredictionDto(
    val current_month_estimated: Double,
    val next_month_estimated: Double
)

data class TransactionDto(
    val id: String,
    val user_id: String,
    val category_id: String,
    val type: String,
    val amount: Double,
    val description: String,
    val date: String,
    val reference_id: String?,
    val created_at: String,
    val category: CategoryDto?
)

data class CategoryDto(
    val id: String,
    val name: String,
    val type: String,
    val icon: String?,
    val color: String?
)

data class TransactionHistoryResponse(
    val items: List<TransactionDto>,
    val total: Long,
    val page: Int,
    val page_size: Int
)

data class IncomeRequest(
    val category_id: String,
    val amount: Double,
    val source: String,
    val description: String,
    val date: String
)

data class ExpenseRequest(
    val category_id: String,
    val amount: Double,
    val recipient: String,
    val description: String,
    val date: String,
    val receipt_url: String?
)

data class BudgetDto(
    val id: String,
    val user_id: String,
    val category_id: String,
    val amount: Double,
    val start_date: String,
    val end_date: String,
    val category: CategoryDto?
)

data class BudgetProgressDto(
    val budget: BudgetDto,
    val spent_amount: Double,
    val percentage: Double,
    val exceeded_limit: Boolean
)

data class BudgetRequest(
    val category_id: String,
    val amount: Double,
    val start_date: String,
    val end_date: String
)

data class SavingGoalDto(
    val id: String,
    val user_id: String,
    val name: String,
    val target_amount: Double,
    val current_amount: Double,
    val deadline: String,
    val created_at: String
)

data class SavingGoalRequest(
    val name: String,
    val target_amount: Double,
    val deadline: String
)

data class AddSavingsRequest(
    val amount: Double
)

data class SavingSimulationDto(
    val saving_goal: SavingGoalDto,
    val months_remaining: Double,
    val required_monthly_savings: Double,
    val required_weekly_savings: Double
)

data class CategoryExpenseDto(
    val category_id: String,
    val category_name: String,
    val color: String,
    val amount: Double,
    val percentage: Double
)

data class DashboardSummaryDto(
    val total_balance: Double,
    val month_income: Double,
    val month_expense: Double,
    val remaining_cash: Double,
    val recent_transactions: List<TransactionDto>,
    val category_breakdown: List<CategoryExpenseDto>
)

data class CashflowPointDto(
    val date: String,
    val total_income: Double,
    val total_expense: Double
)

data class MonthlyReportDto(
    val id: String,
    val user_id: String,
    val month: Int,
    val year: Int,
    val total_income: Double,
    val total_expense: Double,
    val total_savings: Double,
    val net_savings: Double
)

interface MoneyApiService {

    // AUTH
    @POST("register")
    suspend fun register(@Body req: RegisterRequest): BaseResponse<TokenDto>

    @POST("login")
    suspend fun login(@Body req: LoginRequest): BaseResponse<TokenDto>

    @POST("logout")
    suspend fun logout(): BaseResponse<Unit>

    // USER
    @GET("profile")
    suspend fun getProfile(): BaseResponse<UserDto>

    @PUT("profile")
    suspend fun updateProfile(@Body req: UpdateProfileRequest): BaseResponse<UserDto>

    @PUT("change-password")
    suspend fun changePassword(@Body req: ChangePasswordRequest): BaseResponse<Unit>

    // SALARY
    @GET("salary")
    suspend fun getSalaries(): BaseResponse<List<SalaryDto>>

    @POST("salary")
    suspend fun createSalary(@Body req: SalaryRequest): BaseResponse<SalaryDto>

    @GET("salary/{id}")
    suspend fun getSalaryByID(@Path("id") id: String): BaseResponse<SalaryDto>

    @PUT("salary/{id}")
    suspend fun updateSalary(@Path("id") id: String, @Body req: SalaryRequest): BaseResponse<SalaryDto>

    @DELETE("salary/{id}")
    suspend fun deleteSalary(@Path("id") id: String): BaseResponse<Unit>

    @GET("salary/predict")
    suspend fun predictSalary(): BaseResponse<SalaryPredictionDto>

    // INCOME
    @POST("income")
    suspend fun createIncome(@Body req: IncomeRequest): BaseResponse<TransactionDto>

    @PUT("income/{id}")
    suspend fun updateIncome(@Path("id") id: String, @Body req: IncomeRequest): BaseResponse<TransactionDto>

    @DELETE("income/{id}")
    suspend fun deleteIncome(@Path("id") id: String): BaseResponse<Unit>

    // EXPENSE
    @GET("expenses")
    suspend fun getExpenses(
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int,
        @Query("category_id") categoryID: String? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): BaseResponse<TransactionHistoryResponse>

    @POST("expenses")
    suspend fun createExpense(@Body req: ExpenseRequest): BaseResponse<TransactionDto>

    @PUT("expenses/{id}")
    suspend fun updateExpense(@Path("id") id: String, @Body req: ExpenseRequest): BaseResponse<TransactionDto>

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: String): BaseResponse<Unit>

    // UNIFIED TRANSACTIONS
    @GET("transactions")
    suspend fun getTransactions(
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int,
        @Query("type") type: String? = null,
        @Query("category_id") categoryID: String? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): BaseResponse<TransactionHistoryResponse>

    // BUDGETS
    @GET("budgets")
    suspend fun getBudgets(): BaseResponse<List<BudgetProgressDto>>

    @POST("budgets")
    suspend fun createBudget(@Body req: BudgetRequest): BaseResponse<BudgetDto>

    // SAVING GOALS
    @GET("saving-goals")
    suspend fun getSavingGoals(): BaseResponse<List<SavingGoalDto>>

    @POST("saving-goals")
    suspend fun createSavingGoal(@Body req: SavingGoalRequest): BaseResponse<SavingGoalDto>

    @POST("saving-goals/{id}/add")
    suspend fun addSavings(@Path("id") id: String, @Body req: AddSavingsRequest): BaseResponse<SavingGoalDto>

    @GET("saving-goals/{id}/simulate")
    suspend fun simulateSavingGoal(@Path("id") id: String): BaseResponse<SavingSimulationDto>

    // REPORTS
    @GET("reports/dashboard")
    suspend fun getDashboardSummary(): BaseResponse<DashboardSummaryDto>

    @GET("reports/cashflow")
    suspend fun getCashflow(
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String
    ): BaseResponse<List<CashflowPointDto>>

    @GET("reports/monthly")
    suspend fun getMonthlyReport(
        @Query("month") month: Int,
        @Query("year") year: Int
    ): BaseResponse<MonthlyReportDto>

    @GET("reports/yearly")
    suspend fun getYearlyReport(
        @Query("year") year: Int
    ): BaseResponse<List<MonthlyReportDto>>

    // EXPORT
    @GET("reports/export/pdf")
    @Streaming
    suspend fun exportReportPdf(
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String
    ): ResponseBody

    @GET("reports/export/excel")
    @Streaming
    suspend fun exportReportExcel(
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String
    ): ResponseBody
}
