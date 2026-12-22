package ru.example.planetcatalog.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** AlarmManager передаёт сюда сохранённые имя и время в момент срабатывания. */
class ClassReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra(EXTRA_NAME).orEmpty()
        val time = intent.getStringExtra(EXTRA_TIME).orEmpty()
        ClassReminderNotifier.show(context, name, time)
    }

    companion object {
        const val EXTRA_NAME = "extra_profile_name"
        const val EXTRA_TIME = "extra_class_time"
    }
}
