package com.money.management.app.presentation.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.money.management.app.domain.model.FinancialReport
import com.money.management.app.domain.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

sealed class ReportState {
    object Loading : ReportState()
    data class Success(val report: FinancialReport) : ReportState()
    data class Error(val message: String) : ReportState()
    object Idle : ReportState()
}

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repository: ReportRepository
) : ViewModel() {

    private val _reportState = MutableStateFlow<ReportState>(ReportState.Idle)
    val reportState: StateFlow<ReportState> = _reportState.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    // Default: current month
    private val now = LocalDate.now()
    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private val _startDate = MutableStateFlow(now.withDayOfMonth(1).format(fmt))
    val startDate: StateFlow<String> = _startDate.asStateFlow()

    private val _endDate = MutableStateFlow(now.format(fmt))
    val endDate: StateFlow<String> = _endDate.asStateFlow()

    init { loadReport() }

    fun setStartDate(date: String) { _startDate.value = date }
    fun setEndDate(date: String) { _endDate.value = date }

    fun loadReport() {
        viewModelScope.launch {
            _reportState.value = ReportState.Loading
            repository.getFinancialReport(startDate = "${_startDate.value}T00:00:00Z", endDate = "${_endDate.value}T23:59:59Z")
                .onSuccess { report -> _reportState.value = ReportState.Success(report) }
                .onFailure { e -> _reportState.value = ReportState.Error(e.message ?: "Gagal memuat laporan") }
        }
    }

    fun exportPdf(onResult: (ByteArray?) -> Unit) {
        viewModelScope.launch {
            _isExporting.value = true
            repository.exportReportPdf(startDate = "${_startDate.value}T00:00:00Z", endDate = "${_endDate.value}T23:59:59Z")
                .onSuccess { bytes -> onResult(bytes) }
                .onFailure { onResult(null) }
            _isExporting.value = false
        }
    }

    fun exportExcel(onResult: (ByteArray?) -> Unit) {
        viewModelScope.launch {
            _isExporting.value = true
            repository.exportReportExcel(startDate = "${_startDate.value}T00:00:00Z", endDate = "${_endDate.value}T23:59:59Z")
                .onSuccess { bytes -> onResult(bytes) }
                .onFailure { onResult(null) }
            _isExporting.value = false
        }
    }
}
