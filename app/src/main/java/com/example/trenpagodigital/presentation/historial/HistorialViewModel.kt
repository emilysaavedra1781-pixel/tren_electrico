package com.example.trenpagodigital.presentation.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trenpagodigital.domain.model.Transaccion
import com.example.trenpagodigital.domain.usecase.tarjeta.GetHistorialUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistorialUiState(
    val transacciones: List<Transaccion> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class HistorialViewModel(
    private val tarjetaId: String,
    private val getHistorialUseCase: GetHistorialUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState.asStateFlow()

    init {
        cargarHistorial()
    }

    fun cargarHistorial() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getHistorialUseCase(tarjetaId).fold(
                onSuccess = { lista ->
                    _uiState.update { it.copy(isLoading = false, transacciones = lista) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }
}
