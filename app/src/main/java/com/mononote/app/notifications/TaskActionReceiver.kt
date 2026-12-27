package com.mononote.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mononote.app.data.local.MonoNoteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_TOGGLE_TASK = "com.mononote.app.ACTION_TOGGLE_TASK"
        const val ACTION_DISMISS_NOTIFICATION = "com.mononote.app.ACTION_DISMISS_NOTIFICATION"
        const val EXTRA_TASK_ID = "extra_task_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_TOGGLE_TASK -> {
                        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
                        if (taskId != -1L) {
                            val db = MonoNoteDatabase.getDatabase(context)
                            val task = db.taskDao().getTaskById(taskId)
                            if (task != null) {
                                val newStatus = !task.isCompleted
                                val now = System.currentTimeMillis()
                                db.taskDao().updateTaskCompletion(taskId, newStatus, now)
                                if (newStatus) {
                                    db.taskDao().updateSubtasksCompletion(taskId, true, now)
                                }
                            }
                        }
                        MonoNotificationManager.updateNotification(context)
                    }
                    ACTION_DISMISS_NOTIFICATION -> {
                        MonoNotificationManager.cancelNotification(context)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
