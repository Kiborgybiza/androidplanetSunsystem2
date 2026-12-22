package ru.example.planetcatalog.data.local

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.example.planetcatalog.domain.model.PendingCameraPhoto
import ru.example.planetcatalog.domain.repository.ProfileImageRepository

/** Копирует изображения в приватную папку, поэтому доступ к ним не зависит от срока жизни URI галереи. */
class ProfileImageRepositoryImpl(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ProfileImageRepository {

    override suspend fun importGalleryImage(sourceUri: String): String =
        withContext(ioDispatcher) {
            val source = Uri.parse(sourceUri)
            val mimeType = context.contentResolver.getType(source)
            val extension = MimeTypeMap.getSingleton()
                .getExtensionFromMimeType(mimeType) ?: "jpg"
            val target = newImageFile("avatar_gallery", extension)

            context.contentResolver.openInputStream(source)?.use { input ->
                target.outputStream().buffered().use { output -> input.copyTo(output) }
            } ?: throw IOException("Не удалось открыть выбранное изображение")

            fileProviderUri(target).toString()
        }

    override fun prepareCameraPhoto(): PendingCameraPhoto {
        val file = newImageFile("avatar_camera", "jpg")
        return PendingCameraPhoto(
            uriString = fileProviderUri(file).toString(),
            filePath = file.absolutePath
        )
    }

    override fun discardCameraPhoto(photo: PendingCameraPhoto) {
        File(photo.filePath).delete()
    }

    private fun newImageFile(prefix: String, extension: String): File {
        val directory = File(context.filesDir, "profile_images").apply { mkdirs() }
        return File(directory, "${prefix}_${System.currentTimeMillis()}.$extension")
    }

    private fun fileProviderUri(file: File): Uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}
