package com.example.trenpagodigital.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "login_prefs")

class LoginPreferences(private val context: Context) {
    private val FAILED_ATTEMPTS = intPreferencesKey("failed_attempts")
    private val LOCK_TIMESTAMP = longPreferencesKey("lock_timestamp")

    val failedAttempts: Flow<Int> = context.dataStore.data.map { it[FAILED_ATTEMPTS] ?: 0 }
    val lockTimestamp: Flow<Long> = context.dataStore.data.map { it[LOCK_TIMESTAMP] ?: 0L }

    suspend fun incrementFailedAttempts() {
        context.dataStore.edit { prefs ->
            val current = prefs[FAILED_ATTEMPTS] ?: 0
            prefs[FAILED_ATTEMPTS] = current + 1
            if (current + 1 >= 5) {
                prefs[LOCK_TIMESTAMP] = System.currentTimeMillis()
            }
        }
    }

    suspend fun resetFailedAttempts() {
        context.dataStore.edit { prefs ->
            prefs[FAILED_ATTEMPTS] = 0
            prefs[LOCK_TIMESTAMP] = 0L
        }
    }
}
