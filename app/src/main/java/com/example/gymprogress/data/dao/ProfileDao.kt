package com.example.gymprogress.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymprogress.data.entities.ProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile WHERE id = 1")
    fun getProfile(): Flow<ProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

    @Query("DELETE FROM profile WHERE id = 1")
    suspend fun deleteProfile()

    @Query("UPDATE profile SET userName = :userName WHERE id = 1")
    suspend fun updateUserName(userName: String)

    @Query("UPDATE profile SET profileImagePath = :profileImagePath WHERE id = 1")
    suspend fun updateProfileImagePath(profileImagePath: String?)

    @Query("UPDATE profile SET weight = :weight WHERE id = 1")
    suspend fun updateWeight(weight: Double?)

    @Query("UPDATE profile SET height = :height WHERE id = 1")
    suspend fun updateHeight(height: Double?)

    @Query("UPDATE profile SET age = :age WHERE id = 1")
    suspend fun updateAge(age: Int?)

    @Query("UPDATE profile SET gender = :gender WHERE id = 1")
    suspend fun updateGender(gender: String?)

    @Update
    suspend fun updateFullProfile(profile: ProfileEntity)


}