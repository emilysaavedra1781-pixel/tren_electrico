package com.example.trenpagodigital.data.remote

import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Simulador de la API oficial de la Línea 1 del Metro de Lima (RF21).
 * En un escenario real, esto se conectaría a los servidores de la Línea 1.
 */
object Linea1Simulator {

    suspend fun validarTarjeta(numero: String): Boolean {
        delay(1000) // Simular latencia de red
        // Por simplicidad, aceptamos cualquier número de 10 dígitos que empiece por '1'
        return numero.length == 10 && numero.startsWith("1")
    }

    suspend fun obtenerSaldoReal(numero: String): Double {
        delay(800)
        // Generar un saldo aleatorio entre 0 y 50 para simular la consulta
        return Random.nextDouble(0.0, 50.0)
    }

    suspend fun procesarRecarga(numero: String, monto: Double): Boolean {
        delay(1500)
        // Simular éxito del 95% de las veces
        return Random.nextInt(100) < 95
    }

    suspend fun obtenerViajesSimulados(numero: String): List<Map<String, String>> {
        delay(500)
        return listOf(
            mapOf("estacion" to "Grau", "fecha" to "2024-03-20 08:30", "monto" to "1.50"),
            mapOf("estacion" to "Angamos", "fecha" to "2024-03-20 18:15", "monto" to "1.50"),
            mapOf("estacion" to "Villa El Salvador", "fecha" to "2024-03-21 07:45", "monto" to "1.50")
        )
    }
}
