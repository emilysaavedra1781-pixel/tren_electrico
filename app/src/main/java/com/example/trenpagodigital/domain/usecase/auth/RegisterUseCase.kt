package com.example.trenpagodigital.domain.usecase.auth

import com.example.trenpagodigital.domain.model.Usuario
import com.example.trenpagodigital.domain.repository.AuthRepository

class RegisterUseCase(private val repository: AuthRepository) {
    
    suspend operator fun invoke(usuario: Usuario, contrasena: String): Result<Usuario> {
        // Validar DNI: exactamente 8 dígitos numéricos
        if (!usuario.dni.matches(Regex("^\\d{8}$"))) {
            return Result.failure(Exception("El DNI debe tener exactamente 8 dígitos numéricos"))
        }

        // Validar correo: formato válido
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(usuario.correo).matches()) {
            return Result.failure(Exception("Formato de correo inválido"))
        }

        // Validar contraseña: mínimo 8 caracteres y algo de complejidad (una letra y un número)
        if (contrasena.length < 8 || !contrasena.any { it.isDigit() } || !contrasena.any { it.isLetter() }) {
            return Result.failure(Exception("La contraseña debe tener al menos 8 caracteres, incluir una letra y un número"))
        }

        if (usuario.nombre.isBlank() || usuario.apellido.isBlank()) {
            return Result.failure(Exception("Nombre y apellido son obligatorios"))
        }

        return repository.register(usuario, contrasena)
    }
}
