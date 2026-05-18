package com.christianrincon.todayonlytodo.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    // Clear Today deletes only tasks for the selected epoch day, not historical tasks.
    @Query("DELETE FROM tasks WHERE createdDateEpochDay = :epochDay")
    suspend fun deleteTasksByDay(epochDay: Long)

    // Filtering by createdDateEpochDay hides old tasks without deleting them from the database.
    // Flow lets Room emit updates automatically when today's task list changes.
    @Query("SELECT * FROM tasks WHERE createdDateEpochDay = :epochDay ORDER BY id DESC")
    fun getTasksByDay(epochDay: Long): Flow<List<TaskEntity>>
}
