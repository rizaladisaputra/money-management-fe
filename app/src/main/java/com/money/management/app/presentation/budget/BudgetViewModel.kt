package com.money.management.app.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.money.management.app.domain.model.BudgetProgress
import com.money.management.app.domain.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetFormState(
    val categoryId: String = "",
    val amount: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

sealed class BudgetListState {
    object Loading : BudgetListState()
    data class Success(val budgets: List<BudgetProgress>) : BudgetListState()
    data class Error(val message: String) : BudgetListState()
}

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val repository: BudgetRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<BudgetListState>(BudgetListState.Loading)
    val listState: StateFlow<BudgetListState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(BudgetFormState())
    val formState: StateFlow<BudgetFormState> = _formState.asStateFlow()

    init { loadBudgets() }

    fun loadBudgets() {
        viewModelScope.launch {
            _listState.value = BudgetListState.Loading
            repository.getBudgets()
                .onSuccess { budgets -> _listState.value = BudgetListState.Success(budgets) }
                .onFailure { e -> _listState.value = BudgetListState.Error(e.message ?: "Gagal memuat budget") }
        }
    }

    fun updateForm(categoryId: String? = null, amount: String? = null, startDate: String? = null, endDate: String? = null) {
        _formState.value = _formState.value.copy(
            categoryId = categoryId ?: _formState.value.categoryId,
            amount = amount ?: _formState.value.amount,
            startDate = startDate ?: _formState.value.startDate,
            endDate = endDate ?: _formState.value.endDate,
            error = null
        )
    }

    fun saveBudget() {
        val form = _formState.value
        val amount = form.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) { _formState.value = form.copy(error = "Jumlah budget tidak valid"); return }
        if (form.categoryId.isBlank()) { _formState.value = form.copy(error = "Pilih kategori"); return }
        if (form.startDate.isBlank() || form.endDate.isBlank()) { _formState.value = form.copy(error = "Periode budget harus diisi"); return }

        viewModelScope.launch {
            _formState.value = form.copy(isLoading = true, error = null)
            repository.createBudget(
                categoryId = form.categoryId,
                amount = amount,
                startDate = "${form.startDate}T00:00:00Z",
                endDate = "${form.endDate}T23:59:59Z"
            ).onSuccess {
                _formState.value = BudgetFormState(isSuccess = true)
                loadBudgets()
            }.onFailure { e ->
                _formState.value = form.copy(isLoading = false, error = e.message ?: "Gagal menyimpan budget")
            }
        }
    }

    fun resetForm() { _formState.value = BudgetFormState() }
}
