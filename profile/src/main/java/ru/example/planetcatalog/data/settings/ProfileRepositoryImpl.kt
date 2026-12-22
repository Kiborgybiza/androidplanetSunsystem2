package ru.example.planetcatalog.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import ru.example.planetcatalog.domain.model.UserProfile
import ru.example.planetcatalog.domain.repository.ProfileRepository

/** Профиль один, поэтому DataStore проще и уместнее отдельной таблицы Room. */
private val Context.profileDataStore by preferencesDataStore(name = "user_profile")

class ProfileRepositoryImpl(
    private val context: Context
) : ProfileRepository {

    override val profile: Flow<UserProfile> = context.profileDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            UserProfile(
                fullName = preferences[Keys.FULL_NAME].orEmpty(),
                position = preferences[Keys.POSITION].orEmpty(),
                avatarUri = preferences[Keys.AVATAR_URI]?.ifBlank { null },
                resumeUrl = preferences[Keys.RESUME_URL].orEmpty(),
                favoriteClassTime = preferences[Keys.FAVORITE_CLASS_TIME].orEmpty()
            )
        }

    override suspend fun saveProfile(profile: UserProfile) {
        context.profileDataStore.edit { preferences ->
            preferences[Keys.FULL_NAME] = profile.fullName.trim()
            preferences[Keys.POSITION] = profile.position.trim()
            preferences[Keys.AVATAR_URI] = profile.avatarUri.orEmpty()
            preferences[Keys.RESUME_URL] = profile.resumeUrl.trim()
            preferences[Keys.FAVORITE_CLASS_TIME] = profile.favoriteClassTime.trim()
        }
    }

    private object Keys {
        val FULL_NAME = stringPreferencesKey("full_name")
        val POSITION = stringPreferencesKey("position")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
        val RESUME_URL = stringPreferencesKey("resume_url")
        val FAVORITE_CLASS_TIME = stringPreferencesKey("favorite_class_time")
    }
}
