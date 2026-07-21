package com.example.trenpagodigital.domain.repository

import com.example.trenpagodigital.domain.model.Tarjeta
import com.example.trenpagodigital.domain.model.Transaccion

interface TarjetaRepository {
    suspend fun getTarjetas(usuarioId: String): Result<List<Tarjeta>>
    suspend fun vincularTarjeta(tarjeta: Tarjeta): Result<Tarjeta>
    suspend fun desvincularTarjeta(tarjetaId: String): Result<Unit>
    suspend fun getSaldo(tarjetaId: String): Result<Double>
    suspend fun getTarjeta(tarjetaId: String): Result<Tarjeta>
    suspend fun actualizarSaldo(tarjetaId: String, nuevoSaldo: Double): Result<Unit>
    suspend fun registrarTransaccion(transaccion: Transaccion): Result<Unit>
    suspend fun getHistorial(tarjetaId: String): Result<List<Transaccion>>
    suspend fun verificarIdempotencia(transaccionId: String): Boolean
    suspend fun countTarjetas(usuarioId: String): Result<Int>
    suspend fun existeTarjeta(numero: String): Boolean
}
