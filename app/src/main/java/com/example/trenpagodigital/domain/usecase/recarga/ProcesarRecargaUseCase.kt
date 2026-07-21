package com.example.trenpagodigital.domain.usecase.recarga

import com.example.trenpagodigital.data.remote.Linea1Simulator
import com.example.trenpagodigital.domain.model.AuditLog
import com.example.trenpagodigital.domain.model.EstadoPago
import com.example.trenpagodigital.domain.model.Tarjeta
import com.example.trenpagodigital.domain.model.Transaccion
import com.example.trenpagodigital.domain.repository.AuditRepository
import com.example.trenpagodigital.domain.repository.PagoRepository
import com.example.trenpagodigital.domain.repository.TarjetaRepository
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ProcesarRecargaUseCase(
    private val pagoRepository: PagoRepository,
    private val tarjetaRepository: TarjetaRepository,
    private val auditRepository: AuditRepository
) {
    suspend operator fun invoke(tarjeta: Tarjeta, monto: Double, transactionId: String = UUID.randomUUID().toString()): Result<Transaccion> {
        
        // RF14: Evitar transacciones duplicadas (Idempotencia)
        if (tarjetaRepository.verificarIdempotencia(transactionId)) {
            return Result.failure(Exception("Esta transacción ya ha sido procesada anteriormente."))
        }

        // RF15: Reintento ante timeout (hasta 3 intentos) para el pago
        var attempts = 0
        var pagoResult: Result<EstadoPago>? = null
        
        while (attempts < 3) {
            val preferenciaResult = pagoRepository.crearPreferencia(monto)
            if (preferenciaResult.isSuccess) {
                pagoResult = pagoRepository.procesarPago(preferenciaResult.getOrNull()!!.id)
                if (pagoResult.isSuccess) break
            }
            attempts++
            if (attempts < 3) delay(1000L * attempts)
        }

        if (pagoResult == null || pagoResult.isFailure) {
            logAudit(tarjeta.usuarioId, "RECARGA", "FALLIDO", "Error en pasarela de pagos tras reintentos")
            return Result.failure(pagoResult?.exceptionOrNull() ?: Exception("Error tras agotar reintentos de pago"))
        }

        val estadoPago = pagoResult.getOrNull()!!

        if (estadoPago == EstadoPago.APROBADO) {
            // RF39: Simular Webhook
            delay(1000L)
            
            // RF11: Actualizar saldo en BD
            val nuevoSaldo = tarjeta.saldo + monto
            val updateResult = tarjetaRepository.actualizarSaldo(tarjeta.id!!, nuevoSaldo)

            if (updateResult.isSuccess) {
                // RF12: Sincronizar con API Línea 1
                var syncAttempts = 0
                var syncSuccess = false
                while (syncAttempts < 3) {
                    if (Linea1Simulator.procesarRecarga(tarjeta.numero, monto)) {
                        syncSuccess = true
                        break
                    }
                    syncAttempts++
                    delay(500L)
                }

                val transaccion = Transaccion(
                    id = transactionId,
                    tarjetaId = tarjeta.id,
                    monto = monto,
                    fecha = getCurrentTimestamp(),
                    estado = if (syncSuccess) "COMPLETADO" else "PENDIENTE_SINCRONIZACION",
                    metodoPago = "MERCADOPAGO_SIMULADO"
                )

                tarjetaRepository.registrarTransaccion(transaccion)
                logAudit(tarjeta.usuarioId, "RECARGA", "EXITOSO", "Monto: S/ $monto")
                return Result.success(transaccion)
            } else {
                logAudit(tarjeta.usuarioId, "RECARGA", "FALLIDO", "Error al actualizar saldo en BD")
                return Result.failure(Exception("Pago aprobado pero falló la actualización de saldo."))
            }
        } else {
            logAudit(tarjeta.usuarioId, "RECARGA", "RECHAZADO", "Pago rechazado por la pasarela")
            return Result.failure(Exception("Pago rechazado por la pasarela de pagos."))
        }
    }

    private suspend fun logAudit(userId: String, accion: String, resultado: String, detalles: String) {
        auditRepository.logEvent(
            AuditLog(
                usuarioId = userId,
                accion = accion,
                resultado = resultado,
                fecha = getCurrentTimestamp(),
                detalles = detalles
            )
        )
    }

    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }
}
