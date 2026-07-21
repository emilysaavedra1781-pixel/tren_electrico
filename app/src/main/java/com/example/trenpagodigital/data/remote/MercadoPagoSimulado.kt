package com.example.trenpagodigital.data.remote

import com.example.trenpagodigital.domain.model.EstadoPago
import com.example.trenpagodigital.domain.model.PreferenciaPago
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.random.Random

/**
 * Simulación de la API de MercadoPago (RF08, RF09, RF10).
 * Proporciona retardos y resultados aleatorios para emular una pasarela real.
 */
object MercadoPagoSimulado {

    suspend fun generarPreferencia(monto: Double): PreferenciaPago {
        delay(500) // Simular latencia de red al crear preferencia
        return PreferenciaPago(
            id = "pref_${UUID.randomUUID().toString().take(8)}",
            monto = monto,
            estado = EstadoPago.PENDIENTE
        )
    }

    suspend fun ejecutarCheckout(preferenciaId: String): EstadoPago {
        // RF09: Simular redirección y procesamiento del checkout
        delay(2500) 
        
        // RF10: Resolución del pago (90% aprobado, 10% rechazado)
        // También podemos simular error si el monto termina en .99 (por ejemplo)
        return if (Random.nextInt(100) < 90) {
            EstadoPago.APROBADO
        } else {
            EstadoPago.RECHAZADO
        }
    }
}
