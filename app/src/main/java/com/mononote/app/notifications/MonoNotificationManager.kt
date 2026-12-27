package com.mononote.app.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mononote.app.MainActivity
import com.mononote.app.R
import com.mononote.app.data.local.MonoNoteDatabase
import com.mononote.app.data.model.TaskItem
import com.mononote.app.data.repository.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

object MonoNotificationManager {

    const val CHANNEL_PERSISTENT_ID = "mononote_persistent_tasks"
    const val CHANNEL_REMINDER_ID = "mononote_reminders"
    const val NOTIFICATION_ID_PERSISTENT = 1001

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Persistent Tasks Channel (Low disruption / silent ongoing with public lockscreen display)
            val persistentChannel = NotificationChannel(
                CHANNEL_PERSISTENT_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            // Reminders Channel (High priority alerts with sound/vibration)
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
                setShowBadge(true)
                enableLights(true)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            notificationManager.createNotificationChannel(persistentChannel)
            notificationManager.createNotificationChannel(reminderChannel)
        }
    }

    suspend fun updateNotification(context: Context) = withContext(Dispatchers.IO) {
        val prefs = UserPreferencesRepository(context)
        val isEnabled = prefs.isPersistentNotificationEnabled.first()
        val maxTasks = prefs.maxNotificationTasks.first()

        if (!isEnabled) {
            cancelNotification(context)
            return@withContext
        }

        val db = MonoNoteDatabase.getDatabase(context)
        val tasks = db.taskDao().getActiveTasksForNotification(maxTasks)
        val totalActiveCount = db.taskDao().getTotalActiveTasksCountSync()

        if (tasks.isEmpty() || totalActiveCount == 0) {
            cancelNotification(context)
            return@withContext
        }

        val notification = buildPersistentNotification(context, tasks, totalActiveCount)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return@withContext
            }
        }

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_PERSISTENT, notification)
    }

    fun cancelNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_PERSISTENT)
    }

    private fun buildPersistentNotification(
        context: Context,
        tasks: List<TaskItem>,
        totalActiveCount: Int
    ): Notification {
        val appIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val appPendingIntent = PendingIntent.getActivity(
            context,
            0,
            appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Collapsed Remote View (Supports up to 5 preview lines)
        val collapsedViews = RemoteViews(context.packageName, R.layout.notification_mononote_collapsed)
        val collapsedTextIds = listOf(
            R.id.tv_collapsed_task_1,
            R.id.tv_collapsed_task_2,
            R.id.tv_collapsed_task_3,
            R.id.tv_collapsed_task_4,
            R.id.tv_collapsed_task_5
        )

        for (id in collapsedTextIds) {
            collapsedViews.setViewVisibility(id, View.GONE)
        }

        if (tasks.isEmpty()) {
            collapsedViews.setViewVisibility(R.id.tv_collapsed_empty, View.VISIBLE)
            collapsedViews.setViewVisibility(R.id.tv_collapsed_more, View.GONE)
        } else {
            collapsedViews.setViewVisibility(R.id.tv_collapsed_empty, View.GONE)
            val collapsedTasks = tasks.take(5)
            collapsedTasks.forEachIndexed { index, task ->
                collapsedViews.setViewVisibility(collapsedTextIds[index], View.VISIBLE)
                collapsedViews.setTextViewText(collapsedTextIds[index], "◆  ${task.text}")
            }

            val remainingCount = totalActiveCount - collapsedTasks.size
            if (remainingCount > 0) {
                collapsedViews.setViewVisibility(R.id.tv_collapsed_more, View.VISIBLE)
                collapsedViews.setTextViewText(R.id.tv_collapsed_more, "+ $remainingCount more...")
            } else {
                collapsedViews.setViewVisibility(R.id.tv_collapsed_more, View.GONE)
            }
        }

        // Expanded Remote View (Supports up to 10 preview lines)
        val expandedViews = RemoteViews(context.packageName, R.layout.notification_mononote_expanded)
        val expandedTextIds = listOf(
            R.id.tv_expanded_task_1,
            R.id.tv_expanded_task_2,
            R.id.tv_expanded_task_3,
            R.id.tv_expanded_task_4,
            R.id.tv_expanded_task_5,
            R.id.tv_expanded_task_6,
            R.id.tv_expanded_task_7,
            R.id.tv_expanded_task_8,
            R.id.tv_expanded_task_9,
            R.id.tv_expanded_task_10
        )

        for (id in expandedTextIds) {
            expandedViews.setViewVisibility(id, View.GONE)
        }

        if (tasks.isEmpty()) {
            expandedViews.setViewVisibility(R.id.tv_expanded_empty, View.VISIBLE)
            expandedViews.setViewVisibility(R.id.tv_expanded_more, View.GONE)
        } else {
            expandedViews.setViewVisibility(R.id.tv_expanded_empty, View.GONE)
            val expandedTasks = tasks.take(10)
            expandedTasks.forEachIndexed { index, task ->
                expandedViews.setViewVisibility(expandedTextIds[index], View.VISIBLE)
                expandedViews.setTextViewText(expandedTextIds[index], "◆  ${task.text}")
            }

            val remainingCount = totalActiveCount - expandedTasks.size
            if (remainingCount > 0) {
                expandedViews.setViewVisibility(R.id.tv_expanded_more, View.VISIBLE)
                expandedViews.setTextViewText(
                    R.id.tv_expanded_more,
                    "+ $remainingCount more items"
                )
            } else {
                expandedViews.setViewVisibility(R.id.tv_expanded_more, View.GONE)
            }
        }

        val publicNotification = NotificationCompat.Builder(context, CHANNEL_PERSISTENT_ID)
            .setSmallIcon(R.drawable.ic_notification_blank)
            .setCustomContentView(collapsedViews)
            .setContentIntent(appPendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        return NotificationCompat.Builder(context, CHANNEL_PERSISTENT_ID)
            .setSmallIcon(R.drawable.ic_notification_blank)
            .setCustomContentView(collapsedViews)
            .setCustomBigContentView(expandedViews)
            .setContentIntent(appPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPublicVersion(publicNotification)
            .build()
    }
}
