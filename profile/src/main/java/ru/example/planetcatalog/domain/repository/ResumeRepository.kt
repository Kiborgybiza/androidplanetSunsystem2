package ru.example.planetcatalog.domain.repository

import ru.example.planetcatalog.domain.model.DownloadedResume

interface ResumeRepository {
    suspend fun downloadResume(url: String): DownloadedResume
}
