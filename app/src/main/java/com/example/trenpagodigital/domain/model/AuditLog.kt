package com.example.trenpagodigital.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class AuditLog(
    val id: String? = null,
    @SerialName("usuario_id")
    val usuarioId: String?,
    val accion: String,
    val resultado: String,
    val fecha: String,
    val detalles: String? = null
)
