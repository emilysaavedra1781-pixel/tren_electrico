package com.example.trenpagodigital.data.repository

import com.example.trenpagodigital.BuildConfig
import com.example.trenpagodigital.data.local.IncidenciaDao
import com.example.trenpagodigital.data.local.toDomain
import com.example.trenpagodigital.data.local.toEntity
import com.example.trenpagodigital.domain.model.Incidencia
import com.example.trenpagodigital.domain.repository.IncidenciaRepository
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SupabaseIncidenciaRepository(
    private val dao: IncidenciaDao
) : IncidenciaRepository {

    private val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Postgrest)
    }

    override suspend fun reportarIncidencia(incidencia: Incidencia): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Siempre guardar localmente primero (RF30)
            dao.insert(incidencia.toEntity())
            
            // Intentar subir a Supabase
            val response = client.postgrest["incidencias"].insert(incidencia)
            // Si tiene éxito, marcar como sincronizado (en un flujo real extraeríamos el id)
            Result.success(Unit)
        } catch (e: Exception) {
            // Si falla (offline), queda guardado localmente como sincronizado = false
            Result.success(Unit) // Retornamos éxito porque se guardó local
        }
    }

    override suspend fun getMisIncidencias(usuarioId: String): Result<List<Incidencia>> = withContext(Dispatchers.IO) {
        try {
            val remote = client.postgrest["incidencias"]
                .select {
                    filter { eq("usuarioId", usuarioId) }
                }
                .decodeList<Incidencia>()
            Result.success(remote)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sincronizarPendientes(): Unit = withContext(Dispatchers.IO) {
        val pendientes = dao.getPendientes()
        pendientes.forEach { entity ->
            try {
                client.postgrest["incidencias"].insert(entity.toDomain())
                dao.markAsSynced(entity.localId, "SYNCED")
            } catch (e: Exception) {
                // Sigue pendiente
            }
        }
    }
}
