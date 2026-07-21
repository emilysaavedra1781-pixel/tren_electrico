package com.example.trenpagodigital.presentation.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trenpagodigital.domain.model.Usuario
import com.example.trenpagodigital.domain.usecase.auth.UpdateProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val usuario: Usuario? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class EditProfileViewModel(
    private val updateProfileUseCase: UpdateProfileUseCase,
    initialUsuario: Usuario
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState(usuario = initialUsuario))
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    fun onNombreChange(nombre: String) {
        _uiState.update { it.copy(usuario = it.usuario?.copy(nombre = nombre), error = null) }
    }

    fun onApellidoChange(apellido: String) {
        _uiState.update { it.copy(usuario = it.usuario?.copy(apellido = apellido), error = null) }
    }

    fun onTelefonoChange(telefono: String) {
        _uiState.update { it.copy(usuario = it.usuario?.copy(telefono = telefono), error = null) }
    }

    fun saveProfile() {
        val user = _uiState.value.usuario ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            updateProfileUseCase(user).fold(
                onSuccess = { updated ->
                    _uiState.update { it.copy(isLoading = false, isSuccess = true, usuario = updated) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }
}
