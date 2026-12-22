package ru.example.planetcatalog.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.example.planetcatalog.domain.model.UserProfile

interface ProfileRepository {
    val profile: Flow<UserProfile>
    suspend fun saveProfile(profile: UserProfile)
}
