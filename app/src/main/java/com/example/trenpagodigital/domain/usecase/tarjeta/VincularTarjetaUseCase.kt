package com.example.trenpagodigital.domain.usecase.tarjeta

import com.example.trenpagodigital.data.remote.Linea1Simulator
import com.example.trenpagodigital.domain.model.Tarjeta
import com.example.trenpagodigital.domain.repository.TarjetaRepository

class VincularTarjetaUseCase(private val repository: TarjetaRepository) {
    
    private val MAX_TARJETAS = 3

    suspend operator fun invoke(numero: String, alias: String, usuarioId: String): Result<Tarjeta> {
        if (numero.length != 10) return Result.failure(Exception("El número de tarjeta debe tener 10 dígitos"))
        
        // RF27: Límite máximo de tarjetas
        val count = repository.countTarjetas(usuarioId).getOrDefault(0)
        if (count >= MAX_TARJETAS) {
            return Result.failure(Exception("Has alcanzado el límite máximo de $MAX_TARJETAS tarjetas"))
        }

        // RF38: Validar tarjeta duplicada
        if (repository.existeTarjeta(numero)) {
            return Result.failure(Exception("Esta tarjeta ya se encuentra vinculada a una cuenta"))
        }

        // RF05: Validar con simulador de Línea 1
        if (!Linea1Simulator.validarTarjeta(numero)) {
            return Result.failure(Exception("La tarjeta no es válida o no existe en el sistema de la Línea 1"))
        }
        
        val tarjeta = Tarjeta(
            numero = numero,
            alias = alias,
            usuarioId = usuarioId,
            saldo = Linea1Simulator.obtenerSaldoReal(numero) // Sincroniza saldo inicial real
        )
        return repository.vincularTarjeta(tarjeta)
    }
}
