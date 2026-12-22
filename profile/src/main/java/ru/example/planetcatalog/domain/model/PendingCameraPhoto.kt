package ru.example.planetcatalog.domain.model

/** Описание подготовленного файла камеры без зависимости domain от Android Uri и File. */
data class PendingCameraPhoto(
    val uriString: String,
    val filePath: String
)
