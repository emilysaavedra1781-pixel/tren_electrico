package com.example.trenpagodigital.data.repository

import com.example.trenpagodigital.BuildConfig
import com.example.trenpagodigital.domain.model.Tarjeta
import com.example.trenpagodigital.domain.model.Transaccion
import com.example.trenpagodigital.domain.repository.TarjetaRepository
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SupabaseTarjetaRepository : TarjetaRepository {

    private val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
    }

    override suspend fun getTarjetas(usuarioId: String): Result<List<Tarjeta>> = withContext(Dispatchers.IO) {
        try {
            val tarjetas = client.postgrest["tarjetas"]
                .select {
                    filter {
                        eq("usuario_id", usuarioId)
                    }
                }
                .decodeList<Tarjeta>()
            Result.success(tarjetas)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun vincularTarjeta(tarjeta: Tarjeta): Result<Tarjeta> = withContext(Dispatchers.IO) {
        try {
            if (tarjeta.numero.length != 10) {
                return@withContext Result.failure(Exception("El número de tarjeta debe tener 10 dígitos"))
            }

            val nuevaTarjeta = client.postgrest["tarjetas"]
                .insert(tarjeta)
                .decodeSingle<Tarjeta>()
            Result.success(nuevaTarjeta)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun desvincularTarjeta(tarjetaId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["tarjetas"].delete {
                filter {
                    eq("id", tarjetaId)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSaldo(tarjetaId: String): Result<Double> = withContext(Dispatchers.IO) {
        try {
            val tarjeta = client.postgrest["tarjetas"]
                .select {
                    filter {
                        eq("id", tarjetaId)
                    }
                }
                .decodeSingle<Tarjeta>()
            Result.success(tarjeta.saldo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTarjeta(tarjetaId: String): Result<Tarjeta> = withContext(Dispatchers.IO) {
        try {
            val tarjeta = client.postgrest["tarjetas"]
                .select {
                    filter {
                        eq("id", tarjetaId)
                    }
                }
                .decodeSingle<Tarjeta>()
            Result.success(tarjeta)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun actualizarSaldo(tarjetaId: String, nuevoSaldo: Double): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["tarjetas"].update(
                mapOf("saldo" to nuevoSaldo)
            ) {
                filter {
                    eq("id", tarjetaId)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun registrarTransaccion(transaccion: Transaccion): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest["transacciones"].insert(transaccion)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getHistorial(tarjetaId: String): Result<List<Transaccion>> = withContext(Dispatchers.IO) {
        try {
            val history = client.postgrest["transacciones"]
                .select {
                    filter {
                        eq("tarjeta_id", tarjetaId)
                    }
                }
                .decodeList<Transaccion>()
            Result.success(history)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verificarIdempotencia(transaccionId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = client.postgrest["transacciones"]
                .select {
                    filter {
                        eq("id", transaccionId)
                    }
                }
            result.data != "[]"
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun countTarjetas(usuarioId: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val result = client.postgrest["tarjetas"]
                .select {
                    filter {
                        eq("usuario_id", usuarioId)
                    }
                }
                .decodeList<Tarjeta>()
            Result.success(result.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun existeTarjeta(numero: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = client.postgrest["tarjetas"]
                .select {
                    filter {
                        eq("numero", numero)
                    }
                }
            result.data != "[]"
        } catch (e: Exception) {
            false
        }
    }
}
