package com.example.trenpagodigital.data.repository

import com.example.trenpagodigital.data.remote.MercadoPagoSimulado
import com.example.trenpagodigital.domain.model.EstadoPago
import com.example.trenpagodigital.domain.model.PreferenciaPago
import com.example.trenpagodigital.domain.repository.PagoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SimuladoPagoRepositoryImpl : PagoRepository {

    override suspend fun crearPreferencia(monto: Double): Result<PreferenciaPago> = withContext(Dispatchers.IO) {
        try {
            val preferencia = MercadoPagoSimulado.generarPreferencia(monto)
            Result.success(preferencia)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun procesarPago(preferenciaId: String): Result<EstadoPago> = withContext(Dispatchers.IO) {
        try {
            val estado = MercadoPagoSimulado.ejecutarCheckout(preferenciaId)
            Result.success(estado)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
