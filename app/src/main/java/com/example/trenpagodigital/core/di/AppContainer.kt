package com.example.trenpagodigital.core.di

import android.content.Context
import androidx.room.Room
import com.example.trenpagodigital.data.local.AppDatabase
import com.example.trenpagodigital.data.local.LoginPreferences
import com.example.trenpagodigital.data.repository.SimuladoPagoRepositoryImpl
import com.example.trenpagodigital.data.repository.SupabaseAuditRepository
import com.example.trenpagodigital.data.repository.SupabaseAuthRepository
import com.example.trenpagodigital.data.repository.SupabaseTarjetaRepository
import com.example.trenpagodigital.domain.repository.AuditRepository
import com.example.trenpagodigital.domain.repository.AuthRepository
import com.example.trenpagodigital.domain.repository.PagoRepository
import com.example.trenpagodigital.domain.repository.TarjetaRepository
import com.example.trenpagodigital.domain.usecase.auth.*
import com.example.trenpagodigital.domain.usecase.tarjeta.*
import com.example.trenpagodigital.domain.usecase.recarga.ProcesarRecargaUseCase

import com.example.trenpagodigital.data.repository.SupabaseIncidenciaRepository
import com.example.trenpagodigital.domain.repository.IncidenciaRepository
// ...
class AppContainer(private val context: Context) {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "trenpago_db").build()
    }

    val authRepository: AuthRepository by lazy { SupabaseAuthRepository() }
    val tarjetaRepository: TarjetaRepository by lazy { SupabaseTarjetaRepository() }
    val pagoRepository: PagoRepository by lazy { SimuladoPagoRepositoryImpl() }
    val auditRepository: AuditRepository by lazy { SupabaseAuditRepository() }
    val incidenciaRepository: IncidenciaRepository by lazy { SupabaseIncidenciaRepository(database.incidenciaDao()) }
    
    val loginPreferences by lazy { LoginPreferences(context) }
    val notificationPreferences by lazy { com.example.trenpagodigital.data.local.NotificationPreferences(context) }

    val loginUseCase by lazy { LoginUseCase(authRepository) }
    val registerUseCase by lazy { RegisterUseCase(authRepository) }
    val logoutUseCase by lazy { LogoutUseCase(authRepository) }
    val recoverPasswordUseCase by lazy { RecoverPasswordUseCase(authRepository) }
    val updateProfileUseCase by lazy { UpdateProfileUseCase(authRepository) }
    
    val getTarjetasUseCase by lazy { GetTarjetasUseCase(tarjetaRepository) }
    val vincularTarjetaUseCase by lazy { VincularTarjetaUseCase(tarjetaRepository) }
    val procesarRecargaUseCase by lazy { ProcesarRecargaUseCase(pagoRepository, tarjetaRepository, auditRepository) }
    val getHistorialUseCase by lazy { GetHistorialUseCase(tarjetaRepository) }
}
