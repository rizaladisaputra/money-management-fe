package com.money.management.app.presentation.salary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.money.management.app.domain.model.Salary
import com.money.management.app.domain.repository.SalaryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SalaryFormState(
    val amount: String = "",
    val type: String = "FIXED",
    val source: String = "",
    val receivedDate: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

sealed class SalaryListState {
    object Loading : SalaryListState()
    data class Success(
        val salaries: List<Salary>,
        val currentMonthPrediction: Double = 0.0,
        val nextMonthPrediction: Double = 0.0
    ) : SalaryListState()
    data class Error(val message: String) : SalaryListState()
}

@HiltViewModel
class SalaryViewModel @Inject constructor(
    private val repository: SalaryRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<SalaryListState>(SalaryListState.Loading)
    val listState: StateFlow<SalaryListState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(SalaryFormState())
    val formState: StateFlow<SalaryFormState> = _formState.asStateFlow()

    init {
        loadSalaries()
    }

    fun loadSalaries() {
        viewModelScope.launch {
            _listState.value = SalaryListState.Loading

            val salariesResult = repository.getSalaries()
            val predictionResult = repository.predictSalary()

            salariesResult.onSuccess { salaries ->
                val (current, next) = predictionResult.getOrDefault(Pair(0.0, 0.0))
                _listState.value = SalaryListState.Success(
                    salaries = salaries,
                    currentMonthPrediction = current,
                    nextMonthPrediction = next
                )
            }.onFailure { e ->
                _listState.value = SalaryListState.Error(e.message ?: "Gagal memuat data gaji")
            }
        }
    }

    fun updateForm(amount: String? = null, type: String? = null, source: String? = null, receivedDate: String? = null) {
        _formState.value = _formState.value.copy(
            amount = amount ?: _formState.value.amount,
            type = type ?: _formState.value.type,
            source = source ?: _formState.value.source,
            receivedDate = receivedDate ?: _formState.value.receivedDate,
            error = null
        )
    }

    fun saveSalary() {
        val form = _formState.value
        val amount = form.amount.toDoubleOrNull()

        if (amount == null || amount <= 0) {
            _formState.value = form.copy(error = "Jumlah gaji tidak valid")
            return
        }
        if (form.source.isBlank()) {
            _formState.value = form.copy(error = "Sumber gaji harus diisi")
            return
        }
        if (form.receivedDate.isBlank()) {
            _formState.value = form.copy(error = "Tanggal penerimaan harus diisi")
            return
        }

        viewModelScope.launch {
            _formState.value = form.copy(isLoading = true, error = null)
            repository.createSalary(
                amount = amount,
                type = form.type,
                source = form.source,
                receivedDate = "${form.receivedDate}T00:00:00Z"
            ).onSuccess {
                _formState.value = SalaryFormState(isSuccess = true)
                loadSalaries()
            }.onFailure { e ->
                _formState.value = form.copy(isLoading = false, error = e.message ?: "Gagal menyimpan gaji")
            }
        }
    }

    fun deleteSalary(id: String) {
        viewModelScope.launch {
            repository.deleteSalary(id)
            loadSalaries()
        }
    }

    fun resetForm() {
        _formState.value = SalaryFormState()
    }
}
