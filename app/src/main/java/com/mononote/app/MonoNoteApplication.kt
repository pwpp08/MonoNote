package com.mononote.app

import android.app.Application
import com.mononote.app.notifications.MonoNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MonoNoteApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Create the notification channels
        MonoNotificationManager.createNotificationChannels(this)

        // Update persistent notification on startup
        CoroutineScope(Dispatchers.IO).launch {
            MonoNotificationManager.updateNotification(this@MonoNoteApplication)
        }
    }
}
