package com.example.trenpagodigital.domain.usecase.auth

import com.example.trenpagodigital.domain.repository.AuthRepository

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.logout()
    }
}
