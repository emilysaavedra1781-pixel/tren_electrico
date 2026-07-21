package com.example.trenpagodigital.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotificationPreferences(private val context: Context) {
    private val RECARGA_EXITOSA = booleanPreferencesKey("notif_recarga")
    private val SALDO_BAJO = booleanPreferencesKey("notif_saldo_bajo")
    private val UMBRAL_SALDO = doublePreferencesKey("umbral_saldo")

    val recargaNotif: Flow<Boolean> = context.dataStore.data.map { it[RECARGA_EXITOSA] ?: true }
    val saldoBajoNotif: Flow<Boolean> = context.dataStore.data.map { it[SALDO_BAJO] ?: true }
    val umbralSaldo: Flow<Double> = context.dataStore.data.map { it[UMBRAL_SALDO] ?: 10.0 }

    suspend fun savePreferences(recarga: Boolean, saldoBajo: Boolean, umbral: Double) {
        context.dataStore.edit { prefs ->
            prefs[RECARGA_EXITOSA] = recarga
            prefs[SALDO_BAJO] = saldoBajo
            prefs[UMBRAL_SALDO] = umbral
        }
    }
}
