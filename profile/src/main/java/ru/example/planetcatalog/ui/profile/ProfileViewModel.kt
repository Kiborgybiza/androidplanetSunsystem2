package ru.example.planetcatalog.ui.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.example.planetcatalog.domain.model.DownloadedResume
import ru.example.planetcatalog.domain.model.PendingCameraPhoto
import ru.example.planetcatalog.domain.model.ProfileValidator
import ru.example.planetcatalog.domain.model.UserProfile
import ru.example.planetcatalog.domain.repository.ProfileImageRepository
import ru.example.planetcatalog.domain.repository.ProfileRepository
import ru.example.planetcatalog.domain.repository.ReminderScheduler
import ru.example.planetcatalog.domain.repository.ResumeRepository

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val fullNameInput: String = "",
    val positionInput: String = "",
    val resumeUrlInput: String = "",
    val favoriteClassTimeInput: String = "",
    val avatarUri: String? = null,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val closeEditor: Boolean = false,
    val isImageLoading: Boolean = false,
    val pendingCameraUri: String? = null,
    val isDownloadingResume: Boolean = false,
    val resumeToOpen: DownloadedResume? = null,
    val reminderMessage: String? = null,
    val errorMessage: String? = null
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val imageRepository: ProfileImageRepository,
    private val resumeRepository: ResumeRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()
    private var pendingCameraPhoto: PendingCameraPhoto? = null

    init {
        viewModelScope.launch {
            profileRepository.profile.collect { savedProfile ->
                _state.update { state ->
                    state.copy(
                        profile = savedProfile,
                        fullNameInput = if (state.isEditing) state.fullNameInput else savedProfile.fullName,
                        positionInput = if (state.isEditing) state.positionInput else savedProfile.position,
                        resumeUrlInput = if (state.isEditing) state.resumeUrlInput else savedProfile.resumeUrl,
                        favoriteClassTimeInput = if (state.isEditing) {
                            state.favoriteClassTimeInput
                        } else {
                            savedProfile.favoriteClassTime
                        },
                        avatarUri = if (state.isEditing) state.avatarUri else savedProfile.avatarUri
                    )
                }
            }
        }
    }

    fun openEditor() {
        val profile = _state.value.profile
        _state.update {
            it.copy(
                fullNameInput = profile.fullName,
                positionInput = profile.position,
                resumeUrlInput = profile.resumeUrl,
                favoriteClassTimeInput = profile.favoriteClassTime,
                avatarUri = profile.avatarUri,
                isEditing = true,
                closeEditor = false,
                errorMessage = null
            )
        }
    }

    fun cancelEditing() {
        discardPendingCameraPhoto()
        val profile = _state.value.profile
        _state.update {
            it.copy(
                fullNameInput = profile.fullName,
                positionInput = profile.position,
                resumeUrlInput = profile.resumeUrl,
                favoriteClassTimeInput = profile.favoriteClassTime,
                avatarUri = profile.avatarUri,
                isEditing = false,
                closeEditor = false,
                errorMessage = null
            )
        }
    }

    fun onEditorCloseHandled() {
        _state.update { it.copy(closeEditor = false, isEditing = false) }
    }

    fun onFullNameChange(value: String) {
        _state.update { it.copy(fullNameInput = value.take(100), errorMessage = null) }
    }

    fun onPositionChange(value: String) {
        _state.update { it.copy(positionInput = value.take(100), errorMessage = null) }
    }

    fun onResumeUrlChange(value: String) {
        _state.update { it.copy(resumeUrlInput = value.take(500).trimStart(), errorMessage = null) }
    }

    fun onFavoriteClassTimeChange(value: String) {
        _state.update {
            it.copy(favoriteClassTimeInput = value.take(12), errorMessage = null)
        }
    }

    fun importGalleryAvatar(uriString: String?) {
        if (uriString == null) return
        viewModelScope.launch {
            _state.update { it.copy(isImageLoading = true, errorMessage = null) }
            try {
                val localUri = imageRepository.importGalleryImage(uriString)
                _state.update { it.copy(avatarUri = localUri, isImageLoading = false) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("ProfileViewModel", "Ошибка импорта аватара", exception)
                _state.update {
                    it.copy(isImageLoading = false, errorMessage = "Не удалось открыть изображение")
                }
            }
        }
    }

    fun prepareCameraPhoto() {
        runCatching { imageRepository.prepareCameraPhoto() }
            .onSuccess { photo ->
                discardPendingCameraPhoto()
                pendingCameraPhoto = photo
                _state.update { it.copy(pendingCameraUri = photo.uriString, errorMessage = null) }
            }
            .onFailure {
                _state.update { it.copy(errorMessage = "Не удалось подготовить файл для камеры") }
            }
    }

    fun onCameraResult(success: Boolean) {
        val photo = pendingCameraPhoto
        if (success && photo != null) {
            _state.update { it.copy(avatarUri = photo.uriString) }
        } else {
            photo?.let(imageRepository::discardCameraPhoto)
        }
        pendingCameraPhoto = null
        _state.update { it.copy(pendingCameraUri = null) }
    }

    fun onCameraLaunchFailed() {
        discardPendingCameraPhoto()
        _state.update { it.copy(errorMessage = "Не найдено приложение камеры") }
    }

    fun onCameraPermissionDenied() {
        _state.update {
            it.copy(errorMessage = "Для фотосъёмки нужно разрешение CAMERA. Галерея доступна без него.")
        }
    }

    fun onNotificationPermissionDenied() {
        _state.update {
            it.copy(errorMessage = "Для напоминания нужно разрешить уведомления")
        }
    }

    fun saveProfile() {
        val editor = _state.value
        if (editor.fullNameInput.isBlank()) {
            _state.update { it.copy(errorMessage = "Введите ФИО") }
            return
        }
        val classTime = editor.favoriteClassTimeInput.trim()
        if (!ProfileValidator.isValidClassTime(classTime)) {
            _state.update { it.copy(errorMessage = "Введите время пары в формате HH:mm") }
            return
        }
        val resumeUrl = editor.resumeUrlInput.trim()
        if (resumeUrl.isNotEmpty() && !ProfileValidator.isValidResumeUrl(resumeUrl)) {
            _state.update { it.copy(errorMessage = "Введите корректную HTTP/HTTPS-ссылку на документ") }
            return
        }
        val profileToSave = UserProfile(
            fullName = editor.fullNameInput,
            position = editor.positionInput,
            avatarUri = editor.avatarUri,
            resumeUrl = resumeUrl,
            favoriteClassTime = classTime
        )

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                profileRepository.saveProfile(profileToSave)
                val scheduleResult = reminderScheduler.scheduleReminder(profileToSave)
                val reminderMessage = when {
                    !scheduleResult.notificationsEnabled ->
                        "Профиль сохранён, но уведомления отключены в настройках системы"
                    !scheduleResult.usedExactAlarm ->
                        "Напоминание установлено на $classTime. Система может ограничить точность срабатывания."
                    else -> "Напоминание установлено на $classTime"
                }
                _state.update {
                    it.copy(
                        isSaving = false,
                        isEditing = false,
                        closeEditor = true,
                        reminderMessage = reminderMessage
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("ProfileViewModel", "Ошибка сохранения профиля", exception)
                _state.update {
                    it.copy(isSaving = false, errorMessage = "Не удалось сохранить профиль или напоминание")
                }
            }
        }
    }

    fun downloadResume() {
        val url = _state.value.profile.resumeUrl
        if (!ProfileValidator.isValidResumeUrl(url)) {
            _state.update { it.copy(errorMessage = "Сначала добавьте корректную ссылку на резюме") }
            return
        }
        viewModelScope.launch {
            _state.update {
                it.copy(isDownloadingResume = true, errorMessage = null, resumeToOpen = null)
            }
            try {
                val downloaded = resumeRepository.downloadResume(url)
                _state.update {
                    it.copy(isDownloadingResume = false, resumeToOpen = downloaded)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("ProfileViewModel", "Ошибка скачивания резюме", exception)
                val message = if (exception is IOException) {
                    "Не удалось скачать документ: ${exception.message ?: "ошибка сети"}"
                } else {
                    "Не удалось скачать документ"
                }
                _state.update { it.copy(isDownloadingResume = false, errorMessage = message) }
            }
        }
    }

    fun onResumeOpenHandled(errorMessage: String? = null) {
        _state.update { it.copy(resumeToOpen = null, errorMessage = errorMessage) }
    }

    private fun discardPendingCameraPhoto() {
        pendingCameraPhoto?.let(imageRepository::discardCameraPhoto)
        pendingCameraPhoto = null
        _state.update { it.copy(pendingCameraUri = null) }
    }
}
