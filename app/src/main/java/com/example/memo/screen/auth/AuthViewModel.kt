package com.example.memo.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.memo.MemoApplication
import com.example.memo.data.remote.ApiResult
import com.example.memo.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

data class RegisterUiState(
    val isLoading: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

/** null = sedang dicek, true = sesi masih berlaku, false = perlu login. */
typealias SessionState = Boolean?

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    private val _session = MutableStateFlow<SessionState>(null)
    val session: StateFlow<SessionState> = _session.asStateFlow()

    val sessionExpired = repository.sessionExpired

    /** REQ-AUTH-9 */
    fun checkSession() {
        viewModelScope.launch { _session.value = repository.hasValidSession() }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = LoginUiState(errorMessage = "Email dan password wajib diisi")
            return
        }
        _loginState.value = LoginUiState(isLoading = true)
        viewModelScope.launch {
            _loginState.value = when (val result = repository.login(email, password)) {
                is ApiResult.Success -> LoginUiState(isSuccess = true)
                // REQ-AUTH-5: pesan dari server tidak menyebutkan isian mana yang salah
                is ApiResult.Error -> LoginUiState(errorMessage = result.message)
            }
        }
    }

    fun clearLoginError() = _loginState.update { it.copy(errorMessage = null) }

    /** REQ-AUTH-1, REQ-AUTH-2: validasi di aplikasi lalu kirim ke server. */
    fun register(nama: String, email: String, password: String, konfirmasi: String) {
        val errors = validateRegister(nama, email, password, konfirmasi)
        if (errors.isNotEmpty()) {
            _registerState.value = RegisterUiState(fieldErrors = errors)
            return
        }
        _registerState.value = RegisterUiState(isLoading = true)
        viewModelScope.launch {
            _registerState.value = when (val result = repository.register(nama, email, password)) {
                is ApiResult.Success -> RegisterUiState(isSuccess = true)
                is ApiResult.Error -> RegisterUiState(
                    fieldErrors = result.fieldErrors,
                    errorMessage = if (result.fieldErrors.isEmpty()) result.message else null
                )
            }
        }
    }

    fun clearRegisterFieldError(field: String) =
        _registerState.update { it.copy(fieldErrors = it.fieldErrors - field, errorMessage = null) }

    fun resetRegisterState() {
        _registerState.value = RegisterUiState()
    }

    fun resetLoginState() {
        _loginState.value = LoginUiState()
    }

    /** REQ-AUTH-8 */
    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            _session.value = false
            onDone()
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

        fun validateRegister(nama: String, email: String, password: String, konfirmasi: String): Map<String, String> {
            val errors = mutableMapOf<String, String>()
            if (nama.isBlank()) errors["nama"] = "Nama tidak boleh kosong"
            else if (nama.trim().length > 100) errors["nama"] = "Nama maksimal 100 karakter"
            if (!EMAIL_REGEX.matches(email.trim())) errors["email"] = "Format email tidak valid"
            if (password.length < 8) errors["password"] = "Password minimal 8 karakter"
            if (konfirmasi != password) errors["konfirmasi"] = "Konfirmasi password tidak sama"
            return errors
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MemoApplication
                AuthViewModel(app.container.authRepository)
            }
        }
    }
}
