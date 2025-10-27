package com.example.gymprogress.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val userName: String,
    val profileImagePath: String?,
    val weight: Double?,
    val height: Double?,
    val age: Int?,
    val gender: String?
)
