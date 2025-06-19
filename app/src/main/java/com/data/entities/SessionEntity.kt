package com.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "sessions")
data class SessionEntity (
    @PrimaryKey val id: String,
    val day: String,
    val date: LocalDate,
    val notes: String? = null
)


