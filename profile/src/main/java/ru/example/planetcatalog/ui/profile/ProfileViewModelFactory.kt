package ru.example.planetcatalog.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ru.example.planetcatalog.domain.repository.ProfileImageRepository
import ru.example.planetcatalog.domain.repository.ProfileRepository
import ru.example.planetcatalog.domain.repository.ReminderScheduler
import ru.example.planetcatalog.domain.repository.ResumeRepository

class ProfileViewModelFactory(
    private val profileRepository: ProfileRepository,
    private val imageRepository: ProfileImageRepository,
    private val resumeRepository: ResumeRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(
                profileRepository,
                imageRepository,
                resumeRepository,
                reminderScheduler
            ) as T
        }
        throw IllegalArgumentException("Неизвестный класс ViewModel: ${modelClass.name}")
    }
}
