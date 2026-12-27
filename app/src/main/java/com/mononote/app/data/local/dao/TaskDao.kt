package com.mononote.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mononote.app.data.model.TaskItem
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY orderIndex ASC")
    fun getAllTasks(): Flow<List<TaskItem>>

    @Query("SELECT * FROM tasks WHERE parentTaskId IS NULL AND isCompleted = 0 ORDER BY isPinned DESC, orderIndex ASC")
    fun getRootActiveTasks(): Flow<List<TaskItem>>

    @Query("SELECT * FROM tasks WHERE parentTaskId IS NULL AND isCompleted = 1 ORDER BY updatedAt DESC")
    fun getRootCompletedTasks(): Flow<List<TaskItem>>

    @Query("SELECT * FROM tasks WHERE parentTaskId = :parentId ORDER BY orderIndex ASC")
    fun getSubtasksForParent(parentId: Long): Flow<List<TaskItem>>

    @Query("SELECT * FROM tasks WHERE parentTaskId = :parentId ORDER BY orderIndex ASC")
    suspend fun getSubtasksSync(parentId: Long): List<TaskItem>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY isPinned DESC, orderIndex ASC LIMIT :limit")
    suspend fun getActiveTasksForNotification(limit: Int): List<TaskItem>

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 0")
    fun getTotalActiveTasksCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 0")
    suspend fun getTotalActiveTasksCountSync(): Int

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): TaskItem?

    @Query("SELECT * FROM tasks WHERE hasReminder = 1 AND isCompleted = 0 AND dueDate IS NOT NULL AND dueDate > :currentTime")
    suspend fun getUpcomingReminders(currentTime: Long): List<TaskItem>

    @Query("SELECT MAX(orderIndex) FROM tasks WHERE parentTaskId IS NULL")
    suspend fun getMaxRootOrderIndex(): Int?

    @Query("SELECT MAX(orderIndex) FROM tasks WHERE parentTaskId = :parentId")
    suspend fun getMaxSubtaskOrderIndex(parentId: Long): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskItem>): List<Long>

    @Update
    suspend fun updateTask(task: TaskItem)

    @Query("UPDATE tasks SET isCompleted = :isCompleted, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTaskCompletion(id: Long, isCompleted: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE tasks SET isCompleted = :isCompleted, updatedAt = :updatedAt WHERE parentTaskId = :parentId")
    suspend fun updateSubtasksCompletion(parentId: Long, isCompleted: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE tasks SET orderIndex = :newOrder WHERE id = :id")
    suspend fun updateOrderIndex(id: Long, newOrder: Int)

    @Delete
    suspend fun deleteTask(task: TaskItem)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("DELETE FROM tasks WHERE parentTaskId = :parentId")
    suspend fun deleteSubtasksByParentId(parentId: Long)

    @Query("DELETE FROM tasks WHERE isCompleted = 1")
    suspend fun deleteCompletedTasks()
}
