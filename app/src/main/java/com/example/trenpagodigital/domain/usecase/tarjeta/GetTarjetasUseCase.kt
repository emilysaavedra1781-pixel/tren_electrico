package com.example.trenpagodigital.domain.usecase.tarjeta

import com.example.trenpagodigital.domain.model.Tarjeta
import com.example.trenpagodigital.domain.repository.TarjetaRepository

class GetTarjetasUseCase(private val repository: TarjetaRepository) {
    suspend operator fun invoke(usuarioId: String): Result<List<Tarjeta>> {
        return repository.getTarjetas(usuarioId)
    }
}
