package com.example.trenpagodigital.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Tarjeta(
    val id: String? = null,
    val numero: String,
    val alias: String,
    val saldo: Double = 0.0,
    @SerialName("usuario_id")
    val usuarioId: String
)
