package com.example.trenpagodigital.data.repository

import com.example.trenpagodigital.BuildConfig
import com.example.trenpagodigital.domain.model.AuditLog
import com.example.trenpagodigital.domain.repository.AuditRepository
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SupabaseAuditRepository : AuditRepository {
    private val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Postgrest)
    }

    override suspend fun logEvent(log: AuditLog): Unit {
        withContext(Dispatchers.IO) {
            try {
                client.postgrest["audit_logs"].insert(log)
            } catch (e: Exception) {
                android.util.Log.e("AuditLog", "Failed to log event: ${e.message}")
            }
        }
    }
}
