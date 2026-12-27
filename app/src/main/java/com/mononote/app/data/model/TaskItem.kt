package com.mononote.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["orderIndex"]),
        Index(value = ["parentTaskId"]),
        Index(value = ["isCompleted"])
    ]
)
data class TaskItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val text: String,
    val isCompleted: Boolean = false,
    val orderIndex: Int = 0,
    val parentTaskId: Long? = null,
    val noteContent: String = "",
    val dueDate: Long? = null,
    val hasReminder: Boolean = false,
    val isPinned: Boolean = false,
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Data class representing a root task item with its nested subtasks for easy UI rendering
 */
data class TaskWithSubtasks(
    val task: TaskItem,
    val subtasks: List<TaskItem> = emptyList()
)
