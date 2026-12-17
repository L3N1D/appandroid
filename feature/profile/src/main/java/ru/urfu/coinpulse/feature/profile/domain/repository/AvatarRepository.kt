package ru.urfu.coinpulse.feature.profile.domain.repository

import ru.urfu.coinpulse.feature.profile.domain.model.CameraTarget

interface AvatarRepository {
    fun createCameraTarget(): CameraTarget
    suspend fun importFromGallery(uri: String): String
    fun deleteFile(filePath: String)
}
