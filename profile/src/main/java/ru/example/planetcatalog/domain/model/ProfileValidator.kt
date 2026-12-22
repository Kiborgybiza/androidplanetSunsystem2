package ru.example.planetcatalog.domain.model

import java.net.URI

object ProfileValidator {
    private val classTimePattern = Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")

    /** Строгий формат HH:mm: от 00:00 до 23:59, без однозначных часов. */
    fun isValidClassTime(value: String): Boolean = classTimePattern.matches(value)

    /** Скачивание поддерживается только по обычным HTTP/HTTPS-ссылкам. */
    fun isValidResumeUrl(value: String): Boolean = runCatching {
        val uri = URI(value.trim())
        uri.scheme in listOf("http", "https") && !uri.host.isNullOrBlank()
    }.getOrDefault(false)
}
