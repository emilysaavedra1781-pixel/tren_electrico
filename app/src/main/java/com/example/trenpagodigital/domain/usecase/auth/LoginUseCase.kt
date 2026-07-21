package com.example.trenpagodigital.domain.usecase.auth

import com.example.trenpagodigital.domain.model.Usuario
import com.example.trenpagodigital.domain.repository.AuthRepository

class LoginUseCase(private val repository: AuthRepository) {

    suspend operator fun invoke(correo: String, contrasena: String): Result<Usuario> {
        // Validar correo: formato válido
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            return Result.failure(Exception("Formato de correo inválido"))
        }

        // Validar contraseña: mínimo 8 caracteres
        if (contrasena.length < 8) {
            return Result.failure(Exception("La contraseña debe tener al menos 8 caracteres"))
        }

        return repository.login(correo, contrasena)
    }
}
