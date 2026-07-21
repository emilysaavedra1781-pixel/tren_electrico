package com.example.trenpagodigital.domain.repository

import com.example.trenpagodigital.domain.model.Incidencia

interface IncidenciaRepository {
    suspend fun reportarIncidencia(incidencia: Incidencia): Result<Unit>
    suspend fun getMisIncidencias(usuarioId: String): Result<List<Incidencia>>
    suspend fun sincronizarPendientes(): Unit
}
