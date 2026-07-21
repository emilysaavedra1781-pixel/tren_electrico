package com.example.trenpagodigital.presentation.ayuda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trenpagodigital.domain.model.Incidencia
import com.example.trenpagodigital.domain.repository.IncidenciaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AyudaUiState(
    val incidencias: List<Incidencia> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val sendSuccess: Boolean = false
)

class AyudaViewModel(
    private val repository: IncidenciaRepository,
    private val usuarioId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(AyudaUiState())
    val uiState: StateFlow<AyudaUiState> = _uiState.asStateFlow()

    init {
        cargarIncidencias()
        viewModelScope.launch {
            repository.sincronizarPendientes() // Intentar sincronizar al abrir
        }
    }

    fun cargarIncidencias() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getMisIncidencias(usuarioId).fold(
                onSuccess = { lista -> _uiState.update { it.copy(isLoading = false, incidencias = lista) } },
                onFailure = { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
            )
        }
    }

    fun reportarIncidencia(categoria: String, descripcion: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val incidencia = Incidencia(
                usuarioId = usuarioId,
                categoria = categoria,
                descripcion = descripcion,
                fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            )
            repository.reportarIncidencia(incidencia).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, sendSuccess = true) }
                    cargarIncidencias()
                },
                onFailure = { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
            )
        }
    }

    fun resetSuccess() {
        _uiState.update { it.copy(sendSuccess = false) }
    }
}
