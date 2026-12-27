package com.mononote.app.data.repository

import com.mononote.app.data.local.dao.TaskDao
import com.mononote.app.data.model.TaskItem
import com.mononote.app.data.model.TaskWithSubtasks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

class TaskRepository(private val taskDao: TaskDao) {

    val rootActiveTasks: Flow<List<TaskItem>> = taskDao.getRootActiveTasks()
    val rootCompletedTasks: Flow<List<TaskItem>> = taskDao.getRootCompletedTasks()
    val totalActiveCount: Flow<Int> = taskDao.getTotalActiveTasksCount()

    fun getSubtasks(parentId: Long): Flow<List<TaskItem>> {
        return taskDao.getSubtasksForParent(parentId)
    }

    suspend fun getActiveTasksForNotification(limit: Int = 5): List<TaskItem> {
        return taskDao.getActiveTasksForNotification(limit)
    }

    suspend fun getTotalActiveCountSync(): Int {
        return taskDao.getTotalActiveTasksCountSync()
    }

    suspend fun getTaskById(id: Long): TaskItem? {
        return taskDao.getTaskById(id)
    }

    suspend fun getSubtasksSync(parentId: Long): List<TaskItem> {
        return taskDao.getSubtasksSync(parentId)
    }

    suspend fun getUpcomingReminders(currentTime: Long): List<TaskItem> {
        return taskDao.getUpcomingReminders(currentTime)
    }

    suspend fun insertTask(
        text: String,
        parentTaskId: Long? = null,
        noteContent: String = "",
        dueDate: Long? = null,
        hasReminder: Boolean = false,
        isPinned: Boolean = false,
        tags: List<String> = emptyList()
    ): Long {
        val nextOrder = if (parentTaskId == null) {
            (taskDao.getMaxRootOrderIndex() ?: -1) + 1
        } else {
            (taskDao.getMaxSubtaskOrderIndex(parentTaskId) ?: -1) + 1
        }

        val task = TaskItem(
            text = text.trim(),
            parentTaskId = parentTaskId,
            orderIndex = nextOrder,
            noteContent = noteContent,
            dueDate = dueDate,
            hasReminder = hasReminder,
            isPinned = isPinned,
            tags = tags
        )
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(task: TaskItem) {
        taskDao.updateTask(task.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleTaskCompletion(taskId: Long, isCompleted: Boolean) {
        val now = System.currentTimeMillis()
        taskDao.updateTaskCompletion(taskId, isCompleted, now)
        // Also cascade completion to nested subtasks if marking complete
        if (isCompleted) {
            taskDao.updateSubtasksCompletion(taskId, true, now)
        }
    }

    suspend fun reorderTasks(tasks: List<TaskItem>) {
        tasks.forEachIndexed { index, task ->
            if (task.orderIndex != index) {
                taskDao.updateOrderIndex(task.id, index)
            }
        }
    }

    suspend fun deleteTaskWithSubtasks(taskId: Long) {
        taskDao.deleteSubtasksByParentId(taskId)
        taskDao.deleteTaskById(taskId)
    }

    suspend fun deleteCompletedTasks() {
        taskDao.deleteCompletedTasks()
    }
}
