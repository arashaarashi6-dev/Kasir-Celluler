package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseInitializer
import com.example.data.local.entity.UserEntity
import com.example.data.repository.KasirRepository
import com.example.util.SecurityUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val currentUser: UserEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val repository = KasirRepository(database)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            DatabaseInitializer(database).seedIfNeeded()
            // Auto login default admin for convenience in demo
            val adminUser = repository.getUserByUsername("admin")
            _uiState.value = AuthUiState(currentUser = adminUser, isLoading = false)
        }
    }

    fun login(username: String, pin: String, onSuccess: () -> Unit) {
        val cleanUsername = SecurityUtils.sanitizeInput(username)
        val cleanPin = pin.trim()

        if (cleanUsername.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Username tidak boleh kosong!")
            return
        }
        if (!SecurityUtils.validatePin(cleanPin)) {
            _uiState.value = _uiState.value.copy(errorMessage = "PIN harus berupa 4-6 digit angka!")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val user = repository.getUserByUsername(cleanUsername)
            if (user != null && SecurityUtils.verifyPin(cleanPin, user.passwordPin)) {
                _uiState.value = AuthUiState(currentUser = user, isLoading = false)
                repository.logActivity(
                    username = user.username,
                    role = user.role,
                    action = "LOGIN",
                    details = "Pengguna ${user.name} ber-role ${user.role} berhasil masuk sistem.",
                    status = "SUCCESS"
                )
                onSuccess()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Username atau PIN salah! Silakan coba lagi."
                )
                repository.logActivity(
                    username = cleanUsername,
                    role = "Guest",
                    action = "LOGIN_FAILED",
                    details = "Percobaan masuk gagal untuk username '$cleanUsername'.",
                    status = "DENIED"
                )
            }
        }
    }

    fun switchRole(role: String) {
        viewModelScope.launch {
            val username = if (role == "Admin") "admin" else "kasir"
            val user = repository.getUserByUsername(username)
            if (user != null) {
                _uiState.value = _uiState.value.copy(currentUser = user)
                repository.logActivity(
                    username = user.username,
                    role = user.role,
                    action = "ROLE_SWITCH",
                    details = "Beralih peran ke ${user.role} (${user.name})."
                )
            }
        }
    }

    fun logout() {
        val currentUser = _uiState.value.currentUser
        if (currentUser != null) {
            viewModelScope.launch {
                repository.logActivity(
                    username = currentUser.username,
                    role = currentUser.role,
                    action = "LOGOUT",
                    details = "Pengguna ${currentUser.name} telah keluar dari sistem."
                )
            }
        }
        _uiState.value = AuthUiState(currentUser = null)
    }
}
