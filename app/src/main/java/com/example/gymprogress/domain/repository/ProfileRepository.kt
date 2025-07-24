package com.example.gymprogress.domain.repository

import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import com.data.dao.ProfileDao
import com.data.entities.ProfileEntity
import com.example.gymprogress.ui.FileUtils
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
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val DEFAULT_USER_NAME = "Usuario"
        private const val DEFAULT_GENDER = "No especificado"
    }

    init {
        initializeDefaultProfile()
    }

    private fun initializeDefaultProfile() {
        // Esto debería ejecutarse en un CoroutineScope apropiado desde el ViewModel
        // No es recomendable hacer operaciones suspend aquí en el init
    }

    val profileFlow: Flow<ProfileEntity> = profileDao.getProfile()
        .map { it ?: createDefaultProfile() }

    private fun createDefaultProfile(): ProfileEntity {
        return ProfileEntity(
            id = 1,
            userName = DEFAULT_USER_NAME,
            profileImagePath = null,
            weight = null,  // Mejor usar null que valores por defecto incorrectos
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
        // Primero obtenemos el perfil actual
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