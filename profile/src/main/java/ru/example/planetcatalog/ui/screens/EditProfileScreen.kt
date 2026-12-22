package ru.example.planetcatalog.ui.screens

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Calendar
import ru.example.planetcatalog.domain.model.ProfileValidator
import ru.example.planetcatalog.ui.profile.ProfileUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    state: ProfileUiState,
    onFullNameChange: (String) -> Unit,
    onPositionChange: (String) -> Unit,
    onResumeUrlChange: (String) -> Unit,
    onFavoriteClassTimeChange: (String) -> Unit,
    onGalleryAvatar: (String?) -> Unit,
    onPrepareCamera: () -> Unit,
    onCameraResult: (Boolean) -> Unit,
    onCameraLaunchFailed: () -> Unit,
    onCameraPermissionDenied: () -> Unit,
    onNotificationPermissionDenied: () -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onCloseHandled: () -> Unit
) {
    val context = LocalContext.current
    var showSourceDialog by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val isTimeValid = ProfileValidator.isValidClassTime(state.favoriteClassTimeInput.trim())

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> onGalleryAvatar(uri?.toString()) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result -> onCameraResult(result.resultCode == Activity.RESULT_OK) }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onPrepareCamera() else onCameraPermissionDenied()
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onSave() else onNotificationPermissionDenied()
    }

    val saveWithNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onSave()
        }
    }

    LaunchedEffect(state.closeEditor) {
        if (state.closeEditor) {
            onClose()
            onCloseHandled()
        }
    }

    // Файл создаёт репозиторий, а камера получает временное разрешение записи по content URI.
    LaunchedEffect(state.pendingCameraUri) {
        val uriString = state.pendingCameraUri ?: return@LaunchedEffect
        val uri = Uri.parse(uriString)
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, uri)
            clipData = ClipData.newUri(context.contentResolver, "Аватар", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        runCatching { cameraLauncher.launch(intent) }
            .onFailure { onCameraLaunchFailed() }
    }

    if (showTimePicker) {
        LaunchedEffect(showTimePicker) {
            val savedTime = state.favoriteClassTimeInput
            val now = Calendar.getInstance()
            val initialHour = if (isTimeValid) savedTime.substringBefore(':').toInt()
            else now.get(Calendar.HOUR_OF_DAY)
            val initialMinute = if (isTimeValid) savedTime.substringAfter(':').toInt()
            else now.get(Calendar.MINUTE)
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    onFavoriteClassTimeChange("%02d:%02d".format(hour, minute))
                },
                initialHour,
                initialMinute,
                DateFormat.is24HourFormat(context)
            ).apply {
                setOnDismissListener { showTimePicker = false }
                show()
            }
        }
    }

    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            title = { Text("Новая фотография") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            showSourceDialog = false
                            galleryLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Галерея")
                    }
                    TextButton(
                        onClick = {
                            showSourceDialog = false
                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                onPrepareCamera()
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Камера")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSourceDialog = false }) { Text("Отмена") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактирование") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileAvatar(
                uriString = state.avatarUri,
                size = 128.dp,
                onClick = { showSourceDialog = true }
            )
            Text(
                text = "Нажмите на фото, чтобы выбрать галерею или камеру",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (state.isImageLoading) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }

            // Photo Picker не требует разрешений на хранилище ни на новых, ни на старых Android.
            Text(
                text = "Для галереи разрешение на хранилище не требуется. Камера запросит CAMERA.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = state.fullNameInput,
                onValueChange = onFullNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("ФИО") },
                singleLine = true
            )
            OutlinedTextField(
                value = state.positionInput,
                onValueChange = onPositionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Должность (необязательно)") },
                singleLine = true
            )
            OutlinedTextField(
                value = state.resumeUrlInput,
                onValueChange = onResumeUrlChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("URL резюме / портфолио") },
                placeholder = { Text("https://example.com/resume.pdf") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                singleLine = true
            )
            OutlinedTextField(
                value = state.favoriteClassTimeInput,
                onValueChange = onFavoriteClassTimeChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Время любимой пары") },
                placeholder = { Text("HH:mm") },
                isError = !isTimeValid,
                supportingText = {
                    Text(
                        if (isTimeValid) {
                            "Напоминание сработает сегодня в указанное время"
                        } else if (state.favoriteClassTimeInput.isBlank()) {
                            "Поле обязательно: укажите время"
                        } else {
                            "Неверное время. Используйте формат HH:mm, например 09:30"
                        }
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { showTimePicker = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Выбрать время на часах"
                        )
                    }
                },
                singleLine = true
            )
            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Button(
                onClick = saveWithNotificationPermission,
                enabled = isTimeValid && !state.isSaving && !state.isImageLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Готово")
                }
            }
        }
    }
}
