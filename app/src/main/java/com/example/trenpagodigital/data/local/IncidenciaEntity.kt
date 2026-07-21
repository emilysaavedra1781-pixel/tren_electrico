package com.example.trenpagodigital.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.trenpagodigital.domain.model.Incidencia

@Entity(tableName = "incidencias")
data class IncidenciaEntity(
    @PrimaryKey(autoGenerate = true) val localId: Int = 0,
    val id: String?,
    val usuarioId: String,
    val categoria: String,
    val descripcion: String,
    val estado: String,
    val fecha: String,
    val sincronizado: Boolean
)

fun Incidencia.toEntity() = IncidenciaEntity(
    id = id,
    usuarioId = usuarioId,
    categoria = categoria,
    descripcion = descripcion,
    estado = estado,
    fecha = fecha,
    sincronizado = sincronizado
)

fun IncidenciaEntity.toDomain() = Incidencia(
    id = id,
    usuarioId = usuarioId,
    categoria = categoria,
    descripcion = descripcion,
    estado = estado,
    fecha = fecha,
    sincronizado = sincronizado
)
