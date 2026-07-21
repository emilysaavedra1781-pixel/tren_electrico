package com.example.trenpagodigital.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trenpagodigital.data.local.NotificationPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val recargaNotif: Boolean = true,
    val saldoBajoNotif: Boolean = true,
    val umbralSaldo: Double = 10.0,
    val hasChanges: Boolean = false
)

class SettingsViewModel(
    private val prefs: NotificationPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(
                recargaNotif = prefs.recargaNotif.first(),
                saldoBajoNotif = prefs.saldoBajoNotif.first(),
                umbralSaldo = prefs.umbralSaldo.first()
            ) }
        }
    }

    fun onRecargaNotifChange(enabled: Boolean) {
        _uiState.update { it.copy(recargaNotif = enabled, hasChanges = true) }
    }

    fun onSaldoBajoNotifChange(enabled: Boolean) {
        _uiState.update { it.copy(saldoBajoNotif = enabled, hasChanges = true) }
    }

    fun onUmbralChange(umbral: Double) {
        _uiState.update { it.copy(umbralSaldo = umbral, hasChanges = true) }
    }

    fun save() {
        viewModelScope.launch {
            val s = _uiState.value
            prefs.savePreferences(s.recargaNotif, s.saldoBajoNotif, s.umbralSaldo)
            _uiState.update { it.copy(hasChanges = false) }
        }
    }
}
