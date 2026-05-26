package com.money.management.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.money.management.app.domain.model.User
import com.money.management.app.domain.repository.AuthRepository
import com.money.management.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileFormState(
    val fullName: String = "",
    val phone: String = "",
    val currency: String = "IDR",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

data class PasswordFormState(
    val oldPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

sealed class SettingsProfileState {
    object Loading : SettingsProfileState()
    data class Success(val user: User) : SettingsProfileState()
    data class Error(val message: String) : SettingsProfileState()
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _profileState = MutableStateFlow<SettingsProfileState>(SettingsProfileState.Loading)
    val profileState: StateFlow<SettingsProfileState> = _profileState.asStateFlow()

    private val _profileForm = MutableStateFlow(ProfileFormState())
    val profileForm: StateFlow<ProfileFormState> = _profileForm.asStateFlow()

    private val _passwordForm = MutableStateFlow(PasswordFormState())
    val passwordForm: StateFlow<PasswordFormState> = _passwordForm.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isLoggedOut = MutableStateFlow(false)
    val isLoggedOut: StateFlow<Boolean> = _isLoggedOut.asStateFlow()

    init { loadProfile() }

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.value = SettingsProfileState.Loading
            userRepository.getProfile()
                .onSuccess { user ->
                    _profileState.value = SettingsProfileState.Success(user)
                    _profileForm.value = ProfileFormState(
                        fullName = user.fullName,
                        phone = user.phone ?: "",
                        currency = user.currency
                    )
                }
                .onFailure { e -> _profileState.value = SettingsProfileState.Error(e.message ?: "Gagal memuat profil") }
        }
    }

    fun updateProfileForm(fullName: String? = null, phone: String? = null, currency: String? = null) {
        _profileForm.value = _profileForm.value.copy(
            fullName = fullName ?: _profileForm.value.fullName,
            phone = phone ?: _profileForm.value.phone,
            currency = currency ?: _profileForm.value.currency,
            error = null
        )
    }

    fun saveProfile() {
        val form = _profileForm.value
        if (form.fullName.isBlank()) { _profileForm.value = form.copy(error = "Nama harus diisi"); return }
        viewModelScope.launch {
            _profileForm.value = form.copy(isLoading = true)
            userRepository.updateProfile(form.fullName, form.phone, form.currency)
                .onSuccess { _profileForm.value = form.copy(isLoading = false, isSuccess = true, error = null) }
                .onFailure { e -> _profileForm.value = form.copy(isLoading = false, error = e.message ?: "Gagal memperbarui profil") }
        }
    }

    fun updatePasswordForm(old: String? = null, new: String? = null, confirm: String? = null) {
        _passwordForm.value = _passwordForm.value.copy(
            oldPassword = old ?: _passwordForm.value.oldPassword,
            newPassword = new ?: _passwordForm.value.newPassword,
            confirmPassword = confirm ?: _passwordForm.value.confirmPassword,
            error = null
        )
    }

    fun changePassword() {
        val form = _passwordForm.value
        if (form.oldPassword.isBlank() || form.newPassword.isBlank()) {
            _passwordForm.value = form.copy(error = "Semua kolom wajib diisi"); return
        }
        if (form.newPassword != form.confirmPassword) {
            _passwordForm.value = form.copy(error = "Password baru tidak cocok"); return
        }
        if (form.newPassword.length < 6) {
            _passwordForm.value = form.copy(error = "Password minimal 6 karakter"); return
        }
        viewModelScope.launch {
            _passwordForm.value = form.copy(isLoading = true)
            userRepository.changePassword(form.oldPassword, form.newPassword)
                .onSuccess { _passwordForm.value = PasswordFormState(isSuccess = true) }
                .onFailure { e -> _passwordForm.value = form.copy(isLoading = false, error = e.message ?: "Gagal mengubah password") }
        }
    }

    fun toggleDarkMode() { _isDarkMode.value = !_isDarkMode.value }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _isLoggedOut.value = true
        }
    }

    fun resetProfileSuccess() { _profileForm.value = _profileForm.value.copy(isSuccess = false) }
    fun resetPasswordSuccess() { _passwordForm.value = PasswordFormState() }
}
