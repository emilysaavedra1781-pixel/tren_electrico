package com.example.trenpagodigital.domain.usecase.auth

import com.example.trenpagodigital.domain.model.Usuario
import com.example.trenpagodigital.domain.repository.AuthRepository

class UpdateProfileUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(usuario: Usuario): Result<Usuario> {
        if (usuario.nombre.isBlank() || usuario.apellido.isBlank()) {
            return Result.failure(Exception("Nombre y apellido son obligatorios"))
        }
        
        // Validación de correo (si cambió)
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(usuario.correo).matches()) {
            return Result.failure(Exception("Formato de correo inválido"))
        }

        return repository.updateProfile(usuario)
    }
}
