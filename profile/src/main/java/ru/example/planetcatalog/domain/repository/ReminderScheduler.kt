package ru.example.planetcatalog.domain.repository

import ru.example.planetcatalog.domain.model.UserProfile

/** Результат нужен UI, чтобы честно показать состояние разрешений и точности будильника. */
data class ReminderScheduleResult(
    val triggerAtMillis: Long,
    val notificationsEnabled: Boolean,
    val usedExactAlarm: Boolean
)

interface ReminderScheduler {
    fun scheduleReminder(profile: UserProfile): ReminderScheduleResult
}
