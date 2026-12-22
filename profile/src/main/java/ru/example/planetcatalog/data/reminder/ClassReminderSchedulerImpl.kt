package ru.example.planetcatalog.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import java.util.Calendar
import ru.example.planetcatalog.domain.model.UserProfile
import ru.example.planetcatalog.domain.repository.ReminderScheduleResult
import ru.example.planetcatalog.domain.repository.ReminderScheduler

class ClassReminderSchedulerImpl(
    private val context: Context
) : ReminderScheduler {

    override fun scheduleReminder(profile: UserProfile): ReminderScheduleResult {
        val (hour, minute) = profile.favoriteClassTime.split(':').map(String::toInt)
        // Дата остаётся сегодняшней. Для уже прошедшего времени Android сработает сразу.
        val triggerAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        ClassReminderNotifier.createChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ClassReminderReceiver::class.java).apply {
            putExtra(ClassReminderReceiver.EXTRA_NAME, profile.fullName)
            putExtra(ClassReminderReceiver.EXTRA_TIME, profile.favoriteClassTime)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)

        val canUseExactAlarm = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        var scheduledExactly = false
        if (canUseExactAlarm) {
            scheduledExactly = runCatching {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            }.isSuccess
        }
        if (!scheduledExactly) {
            // Если специальный доступ к точным будильникам запрещён, не блокируем сохранение.
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        }

        return ReminderScheduleResult(
            triggerAtMillis = triggerAt,
            notificationsEnabled = NotificationManagerCompat.from(context)
                .areNotificationsEnabled(),
            usedExactAlarm = scheduledExactly
        )
    }

    private companion object {
        const val REQUEST_CODE = 7301
    }
}
