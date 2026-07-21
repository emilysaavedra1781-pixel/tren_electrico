package com.example.trenpagodigital.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Usuario(
    val id: String = "",
    val nombre: String,
    val apellido: String,
    val dni: String,
    val correo: String,
    val telefono: String? = null,
    @SerialName("fecha_eliminacion_programada")
    val fechaEliminacionProgramada: String? = null
)
