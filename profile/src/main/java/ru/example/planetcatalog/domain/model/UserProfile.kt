package ru.example.planetcatalog.domain.model

/** Одна небольшая структура профиля — для неё достаточно Preferences DataStore. */
data class UserProfile(
    val fullName: String = "",
    val position: String = "",
    val avatarUri: String? = null,
    val resumeUrl: String = "",
    val favoriteClassTime: String = ""
)
