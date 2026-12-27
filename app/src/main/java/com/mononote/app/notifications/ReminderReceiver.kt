package com.mononote.app.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mononote.app.MainActivity
import com.mononote.app.R

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_REMINDER_ALARM = "com.mononote.app.ACTION_REMINDER_ALARM"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TEXT = "extra_task_text"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REMINDER_ALARM) {
            val taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
            val taskText = intent.getStringExtra(EXTRA_TASK_TEXT) ?: "Task Reminder"

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                taskId.toInt(),
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val completeIntent = Intent(context, TaskActionReceiver::class.java).apply {
                action = TaskActionReceiver.ACTION_TOGGLE_TASK
                putExtra(TaskActionReceiver.EXTRA_TASK_ID, taskId)
            }
            val completePendingIntent = PendingIntent.getBroadcast(
                context,
                (taskId + 100000).toInt(),
                completeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val reminderNotification = NotificationCompat.Builder(context, MonoNotificationManager.CHANNEL_REMINDER_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Task Reminder")
                .setContentText(taskText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(openAppPendingIntent)
                .addAction(R.drawable.ic_check, "Mark Complete", completePendingIntent)
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return
                }
            }

            NotificationManagerCompat.from(context).notify(
                (taskId + 20000).toInt(),
                reminderNotification
            )
        }
    }
}
