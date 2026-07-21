package com.example.trenpagodigital.domain.usecase.tarjeta

import com.example.trenpagodigital.domain.model.Transaccion
import com.example.trenpagodigital.domain.repository.TarjetaRepository

class GetHistorialUseCase(private val repository: TarjetaRepository) {
    suspend operator fun invoke(tarjetaId: String): Result<List<Transaccion>> {
        return repository.getHistorial(tarjetaId)
    }
}
