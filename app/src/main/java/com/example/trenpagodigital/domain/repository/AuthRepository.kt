package com.example.trenpagodigital.domain.repository

import com.example.trenpagodigital.domain.model.Usuario

interface AuthRepository {
    suspend fun register(usuario: Usuario, contrasena: String): Result<Usuario>
    suspend fun login(correo: String, contrasena: String): Result<Usuario>
    suspend fun logout(): Result<Unit>
    suspend fun getCurrentUser(): Usuario?
    suspend fun recoverPassword(correo: String): Result<Unit>
    suspend fun updateProfile(usuario: Usuario): Result<Usuario>
    suspend fun programarEliminacion(usuarioId: String): Result<Unit>
    suspend fun cancelarEliminacion(usuarioId: String): Result<Unit>
}
