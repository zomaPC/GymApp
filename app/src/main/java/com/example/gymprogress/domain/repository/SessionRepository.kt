package com.example.gymprogress.domain.repository

import androidx.room.Query
import com.data.entities.SessionEntity
import com.example.gymprogress.domain.model.Session
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate


interface SessionRepository {
    // Para el Dashboard: obtener las N sesiones más recientes
    fun getRecentSessions(count: Int): Flow<List<Session>> // Usa este

    // Para el Dashboard: obtener sesiones para una semana específica
    suspend fun getSessionsForWeek(dateInWeek: LocalDate): Flow<List<Session>>

    // Para el Dashboard: obtener sesiones para un rango de fechas genérico (si es diferente a getSessionsForWeek)
    // Este ya lo tienes implementado como getSessionsStreamBetweenDates en tu Impl.
    // Decide si lo mantienes o si getSessionsForWeek es suficiente.
    // Si lo mantienes, el nombre en la interfaz y en la impl deben coincidir.
    fun getSessionsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<Session>> // Cambiado de "Stream"

    // Para ver/editar una sesión específica
    suspend fun getSessionById(sessionId: String): Session?

    suspend fun insertSession(session: Session)

    suspend fun updateSession(session: Session)

    // ELIMINA ESTO de la interfaz, ya que getRecentSessions es más específico.
    // fun getAllSessionsStream(numberOfRecentSessionsToLoad: Int): Flow<List<Session>>

    // ELIMINA ESTO COMPLETAMENTE de la interfaz, es una query de DAO.
    // @Query("SELECT * FROM sessions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    // fun getSessionsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<SessionEntity>>
}