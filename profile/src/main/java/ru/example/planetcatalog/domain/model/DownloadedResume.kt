package ru.example.planetcatalog.domain.model

/** Локальный документ, который можно передать внешнему просмотрщику через FileProvider. */
data class DownloadedResume(
    val uriString: String,
    val mimeType: String
)
