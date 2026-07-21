package com.example.trenpagodigital.domain.usecase.auth

import com.example.trenpagodigital.domain.repository.AuthRepository

class RecoverPasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(correo: String): Result<Unit> {
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            return Result.failure(Exception("Formato de correo inválido"))
        }
        return repository.recoverPassword(correo)
    }
}
