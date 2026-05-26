package com.money.management.app.presentation.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.money.management.app.domain.model.Transaction
import com.money.management.app.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExpenseFormState(
    val categoryId: String = "",
    val amount: String = "",
    val recipient: String = "",
    val description: String = "",
    val date: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

sealed class ExpenseListState {
    object Loading : ExpenseListState()
    data class Success(val transactions: List<Transaction>, val totalExpense: Double) : ExpenseListState()
    data class Error(val message: String) : ExpenseListState()
}

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<ExpenseListState>(ExpenseListState.Loading)
    val listState: StateFlow<ExpenseListState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(ExpenseFormState())
    val formState: StateFlow<ExpenseFormState> = _formState.asStateFlow()

    // For filter state
    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    init {
        loadExpenses()
    }

    fun loadExpenses(categoryId: String? = null, startDate: String? = null, endDate: String? = null) {
        viewModelScope.launch {
            _listState.value = ExpenseListState.Loading
            repository.getTransactions(
                page = 1,
                pageSize = 50,
                type = "EXPENSE",
                categoryId = categoryId,
                startDate = startDate,
                endDate = endDate
            ).onSuccess { transactions ->
                val total = transactions.sumOf { it.amount }
                _listState.value = ExpenseListState.Success(transactions, total)
            }.onFailure { e ->
                _listState.value = ExpenseListState.Error(e.message ?: "Gagal memuat data pengeluaran")
            }
        }
    }

    fun updateForm(
        categoryId: String? = null,
        amount: String? = null,
        recipient: String? = null,
        description: String? = null,
        date: String? = null
    ) {
        _formState.value = _formState.value.copy(
            categoryId = categoryId ?: _formState.value.categoryId,
            amount = amount ?: _formState.value.amount,
            recipient = recipient ?: _formState.value.recipient,
            description = description ?: _formState.value.description,
            date = date ?: _formState.value.date,
            error = null
        )
    }

    fun saveExpense() {
        val form = _formState.value
        val amount = form.amount.toDoubleOrNull()

        if (amount == null || amount <= 0) {
            _formState.value = form.copy(error = "Jumlah pengeluaran tidak valid")
            return
        }
        if (form.categoryId.isBlank()) {
            _formState.value = form.copy(error = "Pilih kategori pengeluaran")
            return
        }
        if (form.date.isBlank()) {
            _formState.value = form.copy(error = "Tanggal harus diisi")
            return
        }

        viewModelScope.launch {
            _formState.value = form.copy(isLoading = true, error = null)
            repository.createExpense(
                categoryId = form.categoryId,
                amount = amount,
                recipient = form.recipient,
                description = form.description,
                date = "${form.date}T00:00:00Z"
            ).onSuccess {
                _formState.value = ExpenseFormState(isSuccess = true)
                loadExpenses()
            }.onFailure { e ->
                _formState.value = form.copy(isLoading = false, error = e.message ?: "Gagal menyimpan pengeluaran")
            }
        }
    }

    fun deleteExpense(id: String) {
        viewModelScope.launch {
            repository.deleteExpense(id)
            loadExpenses()
        }
    }

    fun resetForm() {
        _formState.value = ExpenseFormState()
    }
}
