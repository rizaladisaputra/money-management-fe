package com.money.management.app.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.money.management.app.domain.model.Category
import com.money.management.app.domain.model.CategoryExpense
import com.money.management.app.domain.model.DashboardSummary
import com.money.management.app.domain.model.Transaction
import com.money.management.app.domain.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

//sealed class DashboardUiState {
//    object Loading : DashboardUiState()
//    data class Success(val summary: DashboardSummary) : DashboardUiState()
//    data class Error(val message: String) : DashboardUiState()
//}
//
//@HiltViewModel
//class DashboardUiViewModel @Inject constructor(
//    private val reportRepository: ReportRepository
//) : ViewModel() {
//
//    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
//    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
//
//    init {
//        loadDashboardData()
//    }
//
//    fun loadDashboardData() {
//        viewModelScope.launch {
//            _uiState.value = DashboardUiState.Loading
//            reportRepository.getDashboardSummary()
//                .onSuccess { summary ->
//                    _uiState.value = DashboardUiState.Success(summary)
//                }
//                .onFailure { exception ->
//                    _uiState.value = DashboardUiState.Error(exception.message ?: "Gagal memuat data dashboard")
//                }
//        }
//    }
//}

sealed class DashboardUiState {
    object Loading : DashboardUiState()

    data class Success(
        val summary: DashboardSummary
    ) : DashboardUiState()

    data class Error(
        val message: String
    ) : DashboardUiState()
}

@HiltViewModel
class DashboardUiViewModel @Inject constructor() : ViewModel() {

    private val dummyTransactions = listOf(
        Transaction(
            id = "1",
            categoryId = "1",
            type = "EXPENSE",
            amount = 150000.0,
            description = "Makan Siang",
            date = "2026-05-26",
            referenceId = null,
            category = Category(
                id = "1",
                name = "Makanan",
                type = "EXPENSE",
                icon = null,
                color = "#FF0000"
            )
        ),
        Transaction(
            id = "2",
            categoryId = "2",
            type = "INCOME",
            amount = 5000000.0,
            description = "Gaji Bulanan",
            date = "2026-05-25",
            referenceId = null,
            category = Category(
                id = "2",
                name = "Gaji",
                type = "INCOME",
                icon = null,
                color = "#00FF00"
            )
        )
    )

    private val _uiState = MutableStateFlow<DashboardUiState>(
        DashboardUiState.Success(
            DashboardSummary(
                totalBalance = 12000000.0,
                monthIncome = 7000000.0,
                monthExpense = 2500000.0,
                remainingCash = 4500000.0,
                recentTransactions = dummyTransactions,
                categoryBreakdown = listOf(
                    CategoryExpense(
                        categoryId = "1",
                        categoryName = "Makanan",
                        color = "#FF0000",
                        amount = 1500000.0,
                        percentage = 35.0
                    )
                )
            )
        )
    )

    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadDashboardData() {
        // sementara kosong dulu
    }
}
