package com.mononote.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mononote.app.data.local.MonoNoteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val pendingResult = goAsync()

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Re-post the persistent notification
                    MonoNotificationManager.updateNotification(context)

                    // Reschedule any future active reminders
                    val db = MonoNoteDatabase.getDatabase(context)
                    val upcoming = db.taskDao().getUpcomingReminders(System.currentTimeMillis())
                    upcoming.forEach { task ->
                        task.dueDate?.let { due ->
                            AlarmScheduler.scheduleReminder(context, task.id, task.text, due)
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
