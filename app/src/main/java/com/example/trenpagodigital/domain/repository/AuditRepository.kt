package com.example.trenpagodigital.domain.repository

import com.example.trenpagodigital.domain.model.AuditLog

interface AuditRepository {
    suspend fun logEvent(log: AuditLog)
}
