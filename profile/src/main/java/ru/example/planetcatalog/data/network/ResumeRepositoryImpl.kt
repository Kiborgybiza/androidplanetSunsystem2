package ru.example.planetcatalog.data.network

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import ru.example.planetcatalog.domain.model.DownloadedResume
import ru.example.planetcatalog.domain.repository.ResumeRepository

/** Скачивает документ в приватную папку приложения и выдаёт безопасный content URI. */
class ResumeRepositoryImpl(
    private val context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ResumeRepository {

    override suspend fun downloadResume(url: String): DownloadedResume =
        withContext(ioDispatcher) {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "SolarSystemCatalog/10.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Сервер вернул HTTP ${response.code}")
                }
                val body = response.body ?: throw IOException("Ответ не содержит файла")
                val extension = url.extensionOrDefault()
                val mimeType = response.header("Content-Type")
                    ?.substringBefore(';')
                    ?.trim()
                    ?.takeIf { it.contains('/') && it != "application/octet-stream" }
                    ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
                    ?: "application/octet-stream"
                val file = File(
                    File(context.filesDir, "downloads").apply { mkdirs() },
                    "resume_${System.currentTimeMillis()}.$extension"
                )

                try {
                    body.byteStream().use { input ->
                        file.outputStream().buffered().use { output -> input.copyTo(output) }
                    }
                } catch (exception: Exception) {
                    file.delete()
                    throw exception
                }
                file.validateDownloadedFile(mimeType)

                DownloadedResume(
                    uriString = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    ).toString(),
                    mimeType = mimeType
                )
            }
        }

    /** Не передаём просмотрщику пустой файл или HTML-страницу вместо документа. */
    private fun File.validateDownloadedFile(contentType: String) {
        if (length() == 0L) {
            delete()
            throw IOException("Сервер вернул пустой файл")
        }
        val prefix = inputStream().use { input ->
            val bytes = ByteArray(512)
            val count = input.read(bytes)
            if (count > 0) String(bytes, 0, count, Charsets.UTF_8) else ""
        }.trimStart()
        val isHtml = contentType.equals("text/html", ignoreCase = true) ||
            prefix.startsWith("<!doctype html", ignoreCase = true) ||
            prefix.startsWith("<html", ignoreCase = true)
        if (isHtml) {
            delete()
            throw IOException(
                "По ссылке находится HTML-страница, а не документ. " +
                    "Используйте прямую ссылку на скачивание PDF-файла."
            )
        }
    }

    private fun String.extensionOrDefault(): String {
        val segment = Uri.parse(this).lastPathSegment.orEmpty()
        return segment.substringAfterLast('.', "pdf")
            .filter { it.isLetterOrDigit() }
            .take(8)
            .ifEmpty { "pdf" }
    }
}
