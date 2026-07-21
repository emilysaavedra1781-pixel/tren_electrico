package com.example.trenpagodigital.data.repository

import com.example.trenpagodigital.BuildConfig
import com.example.trenpagodigital.domain.model.Usuario
import com.example.trenpagodigital.domain.repository.AuthRepository
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SupabaseAuthRepository : AuthRepository {

    private val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
    }

    override suspend fun register(usuario: Usuario, contrasena: String): Result<Usuario> = withContext(Dispatchers.IO) {
        try {
            val authUser = client.auth.signUpWith(Email) {
                email = usuario.correo
                password = contrasena
            }

            val userId = authUser?.id ?: throw Exception("Error al obtener ID de usuario")

            val usuarioConId = usuario.copy(id = userId)
            client.postgrest["usuarios"].insert(usuarioConId)

            Result.success(usuarioConId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(correo: String, contrasena: String): Result<Usuario> = withContext(Dispatchers.IO) {
        try {
            client.auth.signInWith(Email) {
                email = correo
                password = contrasena
            }
            
            val userId = client.auth.currentUserOrNull()?.id ?: throw Exception("Error al iniciar sesión")
            
            val usuario = client.postgrest["usuarios"]
                .select {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeSingle<Usuario>()
            
            Result.success(usuario)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): Usuario? = withContext(Dispatchers.IO) {
        try {
            val userId = client.auth.currentUserOrNull()?.id ?: return@withContext null
            client.postgrest["usuarios"]
                .select {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeSingle<Usuario>()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun recoverPassword(correo: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.auth.resetPasswordForEmail(correo)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(usuario: Usuario): Result<Usuario> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["usuarios"].update(usuario) {
                filter {
                    eq("id", usuario.id)
                }
            }
            Result.success(usuario)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun programarEliminacion(usuarioId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val calendar = java.util.Calendar.getInstance()
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 30)
            val fecha = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(calendar.time)
            
            client.postgrest["usuarios"].update(mapOf("fecha_eliminacion_programada" to fecha)) {
                filter { eq("id", usuarioId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelarEliminacion(usuarioId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["usuarios"].update(mapOf("fecha_eliminacion_programada" to null)) {
                filter { eq("id", usuarioId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
