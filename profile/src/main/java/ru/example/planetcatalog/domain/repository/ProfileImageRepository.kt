package ru.example.planetcatalog.domain.repository

import ru.example.planetcatalog.domain.model.PendingCameraPhoto

interface ProfileImageRepository {
    suspend fun importGalleryImage(sourceUri: String): String
    fun prepareCameraPhoto(): PendingCameraPhoto
    fun discardCameraPhoto(photo: PendingCameraPhoto)
}
