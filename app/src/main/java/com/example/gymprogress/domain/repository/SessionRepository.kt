package com.example.gymprogress.domain.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.gymprogress.domain.model.Session
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate


interface SessionRepository {

    fun getSessionsHistoryStream(): Flow<List<Session>>

    fun getRecentSessions(count: Int): Flow<List<Session>>

    fun getSessionsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<Session>>

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getSessionsForWeek(dateInWeek: LocalDate): Flow<List<Session>>


    fun getSessionById(sessionId: String): Flow<Session?>

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun insertSession(session: Session)

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun updateSession(session: Session)
    suspend fun deleteSessionById(sessionId: String)
}