package com.example.trenpagodigital.presentation.auth.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trenpagodigital.domain.model.Usuario
import com.example.trenpagodigital.domain.usecase.auth.RegisterUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class RegistroUiState {
    object Idle : RegistroUiState()
    object Loading : RegistroUiState()
    data class Success(val usuario: Usuario) : RegistroUiState()
    data class Error(val message: String) : RegistroUiState()
}

class RegistroViewModel(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegistroUiState>(RegistroUiState.Idle)
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun registrar(
        nombre: String,
        apellido: String,
        dni: String,
        correo: String,
        contrasena: String
    ) {
        viewModelScope.launch {
            _uiState.value = RegistroUiState.Loading
            val usuario = Usuario(
                nombre = nombre,
                apellido = apellido,
                dni = dni,
                correo = correo
            )
            
            val result = registerUseCase(usuario, contrasena)
            
            result.fold(
                onSuccess = {
                    _uiState.value = RegistroUiState.Success(it)
                },
                onFailure = {
                    _uiState.value = RegistroUiState.Error(it.message ?: "Error desconocido")
                }
            )
        }
    }
    
    fun resetState() {
        _uiState.value = RegistroUiState.Idle
    }
}
