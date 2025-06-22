package com.example.gymprogress.domain.repository

import com.example.gymprogress.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun getAllSessionsStream(): Flow<List<Session>>
    suspend fun insertSession(session: Session)
    // Opción 2: Devolver una lista directamente (para una carga única)
    // suspend fun getAllSessions(): List<Session>

    // Podrías añadir más funciones aquí según necesites:
    // suspend fun getSessionById(sessionId: String): Session?
    // suspend fun insertSession(session: Session)
    // suspend fun updateSession(session: Session)
    // suspend fun deleteSession(session: Session)
}