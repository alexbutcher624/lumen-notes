package com.lumenlabs.notes

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.lumenlabs.notes.data.ReminderReceiver

class LumenNotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ReminderReceiver.CHANNEL_ID,
                "Note reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Reminders you set on notes" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
