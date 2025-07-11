package com.data.entities

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.gymprogress.domain.model.Session
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Entity(tableName = "sessions")
data class SessionEntity (
    @PrimaryKey val id: String,
    val day: String,
    val date: LocalDate,
    val notes: String? = null,
    val sessionImageFilePath: String? = null
)


@RequiresApi(Build.VERSION_CODES.O)
fun Session.toSessionEntity(): SessionEntity {
    Log.d("Mapping", "toSessionEntity - Session ID: ${this.id}, ImagePath being mapped: ${this.sessionImageFilePath}")
    return SessionEntity(
        id = this.id,
        day = this.day,
        date = LocalDate.parse(this.date, DateTimeFormatter.ISO_LOCAL_DATE),
        notes = this.notes,
        sessionImageFilePath = this.sessionImageFilePath
    )
}