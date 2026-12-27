package com.mononote.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mononote.app.data.local.MonoNoteDatabase
import com.mononote.app.data.model.TaskItem
import com.mononote.app.data.model.TaskWithSubtasks
import com.mononote.app.data.repository.TaskRepository
import com.mononote.app.data.repository.UserPreferencesRepository
import com.mononote.app.notifications.AlarmScheduler
import com.mononote.app.notifications.MonoNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val activeTasksWithSubtasks: List<TaskWithSubtasks> = emptyList(),
    val completedTasks: List<TaskItem> = emptyList(),
    val totalActiveCount: Int = 0,
    val isNotificationEnabled: Boolean = true,
    val showCompletedSection: Boolean = true,
    val isLoading: Boolean = false,
    val editingTask: TaskItem? = null,
    val searchQuery: String = ""
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val db = MonoNoteDatabase.getDatabase(context)
    private val taskRepository = TaskRepository(db.taskDao())
    private val preferencesRepository = UserPreferencesRepository(context)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _editingTask = MutableStateFlow<TaskItem?>(null)
    val editingTask = _editingTask.asStateFlow()

    private val _subtasksMap = MutableStateFlow<Map<Long, List<TaskItem>>>(emptyMap())
    val subtasksMap = _subtasksMap.asStateFlow()

    val isNotificationEnabled: StateFlow<Boolean> = preferencesRepository.isPersistentNotificationEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val swipeRightAction: StateFlow<String> = preferencesRepository.swipeRightAction
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "DELETE")

    val swipeLeftAction: StateFlow<String> = preferencesRepository.swipeLeftAction
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "COMPLETE")

    val activeTasks: StateFlow<List<TaskItem>> = taskRepository.rootActiveTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedTasks: StateFlow<List<TaskItem>> = taskRepository.rootCompletedTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalActiveCount: StateFlow<Int> = taskRepository.totalActiveCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            activeTasks.collect { tasks ->
                loadSubtasksForTasks(tasks)
                refreshNotification()
            }
        }
    }

    private suspend fun loadSubtasksForTasks(tasks: List<TaskItem>) {
        val map = mutableMapOf<Long, List<TaskItem>>()
        tasks.forEach { task ->
            val subtasks = taskRepository.getSubtasksSync(task.id)
            if (subtasks.isNotEmpty()) {
                map[task.id] = subtasks
            }
        }
        _subtasksMap.value = map
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setEditingTask(task: TaskItem?) {
        _editingTask.value = task
    }

    fun addTask(
        text: String,
        parentTaskId: Long? = null,
        noteContent: String = "",
        dueDate: Long? = null,
        hasReminder: Boolean = false,
        isPinned: Boolean = false,
        tags: List<String> = emptyList(),
        subtasks: List<String> = emptyList()
    ) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val taskId = taskRepository.insertTask(
                text = text,
                parentTaskId = parentTaskId,
                noteContent = noteContent,
                dueDate = dueDate,
                hasReminder = hasReminder,
                isPinned = isPinned,
                tags = tags
            )

            // Insert subtasks if any
            subtasks.forEach { subtaskText ->
                if (subtaskText.isNotBlank()) {
                    taskRepository.insertTask(
                        text = subtaskText,
                        parentTaskId = taskId
                    )
                }
            }

            if (hasReminder && dueDate != null) {
                AlarmScheduler.scheduleReminder(context, taskId, text, dueDate)
            }

            // Reload subtasks
            if (subtasks.isNotEmpty()) {
                val createdSubtasks = taskRepository.getSubtasksSync(taskId)
                _subtasksMap.value = _subtasksMap.value.toMutableMap().apply {
                    put(taskId, createdSubtasks)
                }
            }

            refreshNotification()
        }
    }

    fun addSubtask(parentTaskId: Long, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            taskRepository.insertTask(
                text = text,
                parentTaskId = parentTaskId
            )
            val subtasks = taskRepository.getSubtasksSync(parentTaskId)
            _subtasksMap.value = _subtasksMap.value.toMutableMap().apply {
                put(parentTaskId, subtasks)
            }
            refreshNotification()
        }
    }

    fun updateTask(
        task: TaskItem,
        subtasks: List<String>? = null
    ) {
        viewModelScope.launch {
            taskRepository.updateTask(task)
            if (task.hasReminder && task.dueDate != null && !task.isCompleted) {
                AlarmScheduler.scheduleReminder(context, task.id, task.text, task.dueDate)
            } else {
                AlarmScheduler.cancelReminder(context, task.id)
            }

            if (subtasks != null) {
                val existing = taskRepository.getSubtasksSync(task.id)
                // Add new subtasks
                val existingTexts = existing.map { it.text }
                subtasks.filter { it.isNotBlank() && it !in existingTexts }.forEach { newSubtask ->
                    taskRepository.insertTask(text = newSubtask, parentTaskId = task.id)
                }
                // Delete removed subtasks
                existing.filter { it.text !in subtasks }.forEach { removedSubtask ->
                    taskRepository.deleteTaskWithSubtasks(removedSubtask.id)
                }
                val updatedSubtasks = taskRepository.getSubtasksSync(task.id)
                _subtasksMap.value = _subtasksMap.value.toMutableMap().apply {
                    put(task.id, updatedSubtasks)
                }
            }

            refreshNotification()
        }
    }

    fun toggleTask(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            taskRepository.toggleTaskCompletion(taskId, isCompleted)
            if (isCompleted) {
                AlarmScheduler.cancelReminder(context, taskId)
            }
            // Update subtasks state if this was a subtask or parent
            val parentTask = taskRepository.getTaskById(taskId)?.parentTaskId
            if (parentTask != null) {
                val subtasks = taskRepository.getSubtasksSync(parentTask)
                _subtasksMap.value = _subtasksMap.value.toMutableMap().apply {
                    put(parentTask, subtasks)
                }
            } else {
                val subtasks = taskRepository.getSubtasksSync(taskId)
                if (subtasks.isNotEmpty()) {
                    _subtasksMap.value = _subtasksMap.value.toMutableMap().apply {
                        put(taskId, subtasks)
                    }
                }
            }
            refreshNotification()
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            AlarmScheduler.cancelReminder(context, taskId)
            taskRepository.deleteTaskWithSubtasks(taskId)
            _subtasksMap.value = _subtasksMap.value.toMutableMap().apply {
                remove(taskId)
            }
            refreshNotification()
        }
    }

    fun reorderTasks(fromIndex: Int, toIndex: Int, currentList: List<TaskItem>) {
        val mutable = currentList.toMutableList()
        if (fromIndex in mutable.indices && toIndex in mutable.indices) {
            val item = mutable.removeAt(fromIndex)
            mutable.add(toIndex, item)
            viewModelScope.launch {
                taskRepository.reorderTasks(mutable)
                refreshNotification()
            }
        }
    }

    fun saveReorderedTasks(orderedTasks: List<TaskItem>) {
        viewModelScope.launch {
            taskRepository.reorderTasks(orderedTasks)
            refreshNotification()
        }
    }

    fun togglePersistentNotification(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setPersistentNotificationEnabled(enabled)
            if (enabled) {
                MonoNotificationManager.updateNotification(context)
            } else {
                MonoNotificationManager.cancelNotification(context)
            }
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            taskRepository.deleteCompletedTasks()
            refreshNotification()
        }
    }

    fun refreshNotification() {
        viewModelScope.launch {
            MonoNotificationManager.updateNotification(context)
        }
    }
}
