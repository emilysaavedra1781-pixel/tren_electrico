package com.example.trenpagodigital.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trenpagodigital.data.local.LoginPreferences
import com.example.trenpagodigital.domain.model.Usuario
import com.example.trenpagodigital.domain.usecase.auth.LoginUseCase
import com.example.trenpagodigital.domain.usecase.auth.RecoverPasswordUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loginExitoso: Boolean = false,
    val usuario: Usuario? = null,
    val isLocked: Boolean = false,
    val lockRemainingSeconds: Long = 0L
)

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val recoverPasswordUseCase: RecoverPasswordUseCase,
    private val loginPreferences: LoginPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        checkLockStatus()
    }

    private fun checkLockStatus() {
        viewModelScope.launch {
            combine(loginPreferences.failedAttempts, loginPreferences.lockTimestamp) { attempts, timestamp ->
                if (attempts >= 5) {
                    val diff = System.currentTimeMillis() - timestamp
                    val remaining = 60000L - diff // 1 minuto de bloqueo para pruebas
                    if (remaining > 0) {
                        _uiState.update { it.copy(isLocked = true, lockRemainingSeconds = remaining / 1000) }
                    } else {
                        loginPreferences.resetFailedAttempts()
                        _uiState.update { it.copy(isLocked = false) }
                    }
                }
            }.collect()
        }
    }

    fun onCorreoChange(correo: String) {
        _uiState.update { it.copy(correo = correo, error = null) }
    }

    fun onContrasenaChange(contrasena: String) {
        _uiState.update { it.copy(contrasena = contrasena, error = null) }
    }

    fun login() {
        val current = _uiState.value
        if (current.isLocked) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            val result = loginUseCase(current.correo, current.contrasena)
            
            result.fold(
                onSuccess = { user ->
                    loginPreferences.resetFailedAttempts()
                    _uiState.update { it.copy(
                        isLoading = false,
                        loginExitoso = true,
                        usuario = user
                    ) }
                },
                onFailure = { e ->
                    loginPreferences.incrementFailedAttempts()
                    _uiState.update { it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al iniciar sesión"
                    ) }
                }
            )
        }
    }

    fun recoverPassword() {
        val email = _uiState.value.correo
        if (email.isBlank()) {
            _uiState.update { it.copy(error = "Ingrese su correo para recuperar la contraseña") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            recoverPasswordUseCase(email).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, error = "Se ha enviado un correo de recuperación") }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = LoginUiState()
    }
}
