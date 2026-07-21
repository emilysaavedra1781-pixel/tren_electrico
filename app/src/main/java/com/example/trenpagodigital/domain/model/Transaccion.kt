package com.example.trenpagodigital.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Transaccion(
    val id: String? = null,
    @SerialName("tarjeta_id")
    val tarjetaId: String,
    val monto: Double,
    val fecha: String,
    val estado: String,
    @SerialName("metodo_pago")
    val metodoPago: String
)
