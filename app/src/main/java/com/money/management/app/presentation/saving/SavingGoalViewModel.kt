package com.money.management.app.presentation.saving

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.money.management.app.domain.model.SavingGoal
import com.money.management.app.domain.model.SavingSimulation
import com.money.management.app.domain.repository.SavingGoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavingFormState(
    val name: String = "",
    val targetAmount: String = "",
    val deadline: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

data class AddSavingsState(
    val goalId: String = "",
    val amount: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

sealed class SavingListState {
    object Loading : SavingListState()
    data class Success(val goals: List<SavingGoal>) : SavingListState()
    data class Error(val message: String) : SavingListState()
}

@HiltViewModel
class SavingGoalViewModel @Inject constructor(
    private val repository: SavingGoalRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<SavingListState>(SavingListState.Loading)
    val listState: StateFlow<SavingListState> = _listState.asStateFlow()

    private val _formState = MutableStateFlow(SavingFormState())
    val formState: StateFlow<SavingFormState> = _formState.asStateFlow()

    private val _addSavingsState = MutableStateFlow(AddSavingsState())
    val addSavingsState: StateFlow<AddSavingsState> = _addSavingsState.asStateFlow()

    private val _simulation = MutableStateFlow<SavingSimulation?>(null)
    val simulation: StateFlow<SavingSimulation?> = _simulation.asStateFlow()

    init { loadGoals() }

    fun loadGoals() {
        viewModelScope.launch {
            _listState.value = SavingListState.Loading
            repository.getSavingGoals()
                .onSuccess { goals -> _listState.value = SavingListState.Success(goals) }
                .onFailure { e -> _listState.value = SavingListState.Error(e.message ?: "Gagal memuat target tabungan") }
        }
    }

    fun updateForm(name: String? = null, targetAmount: String? = null, deadline: String? = null) {
        _formState.value = _formState.value.copy(
            name = name ?: _formState.value.name,
            targetAmount = targetAmount ?: _formState.value.targetAmount,
            deadline = deadline ?: _formState.value.deadline,
            error = null
        )
    }

    fun saveGoal() {
        val form = _formState.value
        val target = form.targetAmount.toDoubleOrNull()
        if (form.name.isBlank()) { _formState.value = form.copy(error = "Nama target harus diisi"); return }
        if (target == null || target <= 0) { _formState.value = form.copy(error = "Jumlah target tidak valid"); return }
        if (form.deadline.isBlank()) { _formState.value = form.copy(error = "Deadline harus diisi"); return }

        viewModelScope.launch {
            _formState.value = form.copy(isLoading = true, error = null)
            repository.createSavingGoal(
                name = form.name,
                targetAmount = target,
                deadline = "${form.deadline}T00:00:00Z"
            ).onSuccess {
                _formState.value = SavingFormState(isSuccess = true)
                loadGoals()
            }.onFailure { e ->
                _formState.value = form.copy(isLoading = false, error = e.message ?: "Gagal menyimpan target")
            }
        }
    }

    fun prepareAddSavings(goalId: String) {
        _addSavingsState.value = AddSavingsState(goalId = goalId)
    }

    fun updateAddSavingsAmount(amount: String) {
        _addSavingsState.value = _addSavingsState.value.copy(amount = amount, error = null)
    }

    fun submitAddSavings() {
        val state = _addSavingsState.value
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) { _addSavingsState.value = state.copy(error = "Jumlah tidak valid"); return }

        viewModelScope.launch {
            _addSavingsState.value = state.copy(isLoading = true)
            repository.addSavings(state.goalId, amount)
                .onSuccess {
                    _addSavingsState.value = AddSavingsState(isSuccess = true)
                    loadGoals()
                }
                .onFailure { e -> _addSavingsState.value = state.copy(isLoading = false, error = e.message) }
        }
    }

    fun loadSimulation(goalId: String) {
        viewModelScope.launch {
            repository.simulateSavingGoal(goalId).onSuccess { sim -> _simulation.value = sim }
        }
    }

    fun resetForm() { _formState.value = SavingFormState() }
    fun resetAddSavings() { _addSavingsState.value = AddSavingsState() }
}
