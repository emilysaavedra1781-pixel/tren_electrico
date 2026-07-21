package com.example.trenpagodigital.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trenpagodigital.domain.model.Tarjeta
import com.example.trenpagodigital.domain.model.Usuario
import com.example.trenpagodigital.domain.repository.TarjetaRepository
import com.example.trenpagodigital.domain.usecase.auth.LogoutUseCase
import com.example.trenpagodigital.domain.usecase.tarjeta.GetTarjetasUseCase
import com.example.trenpagodigital.domain.usecase.tarjeta.VincularTarjetaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HomeUiState(
    val usuario: Usuario? = null,
    val tarjetas: List<Tarjeta> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val logoutExitoso: Boolean = false,
    val lastSync: String? = null // RF37
)

class HomeViewModel(
    private val getTarjetasUseCase: GetTarjetasUseCase,
    private val vincularTarjetaUseCase: VincularTarjetaUseCase,
    private val tarjetaRepository: TarjetaRepository,
    private val logoutUseCase: LogoutUseCase,
    private val initialUsuario: Usuario
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(usuario = initialUsuario))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        cargarTarjetas()
    }

    fun cargarTarjetas() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = getTarjetasUseCase(initialUsuario.id)
            result.fold(
                onSuccess = { lista ->
                    val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    _uiState.update { it.copy(
                        isLoading = false, 
                        tarjetas = lista, 
                        lastSync = timestamp 
                    ) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun desvincularTarjeta(tarjetaId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            tarjetaRepository.desvincularTarjeta(tarjetaId).fold(
                onSuccess = { cargarTarjetas() },
                onFailure = { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
            )
        }
    }

    fun vincularTarjeta(numero: String, alias: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = vincularTarjetaUseCase(numero, alias, initialUsuario.id)
            result.fold(
                onSuccess = {
                    cargarTarjetas()
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase().fold(
                onSuccess = {
                    _uiState.update { it.copy(logoutExitoso = true) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
            )
        }
    }
}
