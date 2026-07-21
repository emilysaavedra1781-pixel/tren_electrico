package com.example.trenpagodigital.domain.repository

import com.example.trenpagodigital.domain.model.EstadoPago
import com.example.trenpagodigital.domain.model.PreferenciaPago

interface PagoRepository {
    suspend fun crearPreferencia(monto: Double): Result<PreferenciaPago>
    suspend fun procesarPago(preferenciaId: String): Result<EstadoPago>
}
