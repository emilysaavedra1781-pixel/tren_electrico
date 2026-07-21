package com.example.trenpagodigital.domain.model

data class PreferenciaPago(
    val id: String,
    val monto: Double,
    val estado: EstadoPago
)
