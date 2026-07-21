package com.example.trenpagodigital.presentation.recarga

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trenpagodigital.domain.model.EstadoPago
import com.example.trenpagodigital.domain.model.Tarjeta
import com.example.trenpagodigital.domain.repository.TarjetaRepository
import com.example.trenpagodigital.domain.usecase.recarga.ProcesarRecargaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecargaUiState(
    val tarjeta: Tarjeta? = null,
    val montoSeleccionado: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val estadoPago: EstadoPago = EstadoPago.PENDIENTE,
    val recargaExitosa: Boolean = false,
    val transaccion: com.example.trenpagodigital.domain.model.Transaccion? = null
)

class RecargaViewModel(
    private val tarjetaId: String,
    private val tarjetaRepository: TarjetaRepository,
    private val procesarRecargaUseCase: ProcesarRecargaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecargaUiState())
    val uiState: StateFlow<RecargaUiState> = _uiState.asStateFlow()

    init {
        cargarTarjeta()
    }

    private fun cargarTarjeta() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            tarjetaRepository.getTarjeta(tarjetaId).fold(
                onSuccess = { t ->
                    _uiState.update { it.copy(isLoading = false, tarjeta = t) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun seleccionarMonto(monto: Double) {
        _uiState.update { it.copy(montoSeleccionado = monto, error = null) }
    }

    fun confirmarRecarga() {
        val current = _uiState.value
        val tarjeta = current.tarjeta ?: return
        if (current.montoSeleccionado <= 0) {
            _uiState.update { it.copy(error = "Seleccione un monto válido") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, estadoPago = EstadoPago.PROCESANDO) }
            
            procesarRecargaUseCase(tarjeta, current.montoSeleccionado).fold(
                onSuccess = { transaccion ->
                    _uiState.update { it.copy(
                        isLoading = false, 
                        estadoPago = EstadoPago.APROBADO,
                        recargaExitosa = true,
                        transaccion = transaccion
                    ) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(
                        isLoading = false, 
                        estadoPago = EstadoPago.RECHAZADO,
                        error = e.message ?: "Error al procesar la recarga" 
                    ) }
                }
            )
        }
    }
    
    fun resetError() {
        _uiState.update { it.copy(error = null, estadoPago = EstadoPago.PENDIENTE) }
    }
}
