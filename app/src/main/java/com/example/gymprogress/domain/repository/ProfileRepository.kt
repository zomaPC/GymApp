package com.example.gymprogress.domain.repository

import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import com.example.gymprogress.data.dao.BodyMeasurementDao
import com.example.gymprogress.data.dao.ProfileDao
import com.example.gymprogress.data.entities.BodyMeasurement
import com.example.gymprogress.data.entities.ProfileEntity
import com.example.gymprogress.ui.utils.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@RequiresApi(Build.VERSION_CODES.O)
@Singleton
class ProfileRepository @Inject constructor(
    private val profileDao: ProfileDao,
    private val bodyMeasurementDao: BodyMeasurementDao,
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val DEFAULT_USER_NAME = "Usuario"
        private const val DEFAULT_GENDER = "No especificado"
        private const val MAIN_PROFILE_ID = 1
        private const val TAG = "ProfileRepository" // Para logs
    }

    init {
        initializeDefaultProfile()
    }

    private fun initializeDefaultProfile() {

    }

    val latestBodyMeasurement: Flow<BodyMeasurement?> =
        bodyMeasurementDao.getLatestMeasurementForProfile(MAIN_PROFILE_ID)


    val allBodyMeasurements: Flow<List<BodyMeasurement>> =
        bodyMeasurementDao.getAllMeasurementsForProfile(MAIN_PROFILE_ID)

    @OptIn(UnstableApi::class)
    suspend fun saveBodyMeasurement(measurementDetails: BodyMeasurementInput) {
        val newMeasurement = BodyMeasurement(
            profileId = MAIN_PROFILE_ID, // Usamos el ID fijo
            date = measurementDetails.date,
            armCircumference = measurementDetails.arm,
            chestCircumference = measurementDetails.chest,
            waistCircumference = measurementDetails.waist,
            hipCircumference = measurementDetails.hip,
            thighCircumference = measurementDetails.thigh,
            calfCircumference = measurementDetails.calf,
            bodyFatPercentage = measurementDetails.bodyFat
        )
        try {
            bodyMeasurementDao.insertMeasurement(newMeasurement)
            Log.d("ProfileRepository", "BodyMeasurement guardado: $newMeasurement")
        } catch (e: Exception) {
            Log.e("ProfileRepository", "Error al guardar BodyMeasurement", e)

        }
    }

    val profileFlow: Flow<ProfileEntity> = profileDao.getProfile()
        .map { it ?: createDefaultProfile() }

    private fun createDefaultProfile(): ProfileEntity {
        return ProfileEntity(
            id = 1,
            userName = DEFAULT_USER_NAME,
            profileImagePath = null,
            weight = null,
            height = null,
            age = null,
            gender = DEFAULT_GENDER
        )
    }

    suspend fun ensureProfileExists() {
        if (profileDao.getProfile().firstOrNull() == null) {
            profileDao.insertProfile(createDefaultProfile())
        }
    }

    suspend fun updateUserName(name: String) {
        profileDao.updateUserName(name)
    }

    suspend fun updateProfileImagePath(imagePath: String?) {
        profileDao.updateProfileImagePath(imagePath)
    }

    suspend fun updateWeight(weight: Double?) {
        profileDao.updateWeight(weight)
    }

    suspend fun updateHeight(height: Double?) {
        profileDao.updateHeight(height)
    }

    suspend fun updateAge(age: Int?) {
        profileDao.updateAge(age)
    }

    suspend fun updateGender(gender: String?) {
        profileDao.updateGender(gender)
    }

    suspend fun updateProfile(profile: ProfileEntity) {
        profileDao.updateFullProfile(profile)
    }

    suspend fun updateProfileDetails(
        weight: Double?,
        height: Double?,
        age: Int?,
        gender: String?
    ) {

        val currentProfile = profileDao.getProfile().firstOrNull() ?: createDefaultProfile()

        profileDao.updateFullProfile(
            currentProfile.copy(
                weight = weight,
                height = height,
                age = age,
                gender = gender,
            )
        )
    }

    suspend fun handleSelectedImage(uri: Uri): String? {
        return FileUtils.copyUriToInternalStorage(
            context = context,
            uri = uri,
            desiredFileName = "profile_image"
        )?.also { path ->
            updateProfileImagePath(path)
        }
    }
}