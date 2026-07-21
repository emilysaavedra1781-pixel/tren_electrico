package com.example.trenpagodigital.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Incidencia(
    val id: String? = null,
    @SerialName("usuario_id")
    val usuarioId: String,
    val categoria: String,
    val descripcion: String,
    val estado: String = "ABIERTA",
    val fecha: String,
    val sincronizado: Boolean = false
)
