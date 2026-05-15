package com.christianrincon.todayonlytodo.data.local

import androidx.room.Dao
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

    // Filtering by createdDateEpochDay hides old tasks without deleting them from the database.
    // Flow lets Room emit updates automatically when today's task list changes.
    @Query("SELECT * FROM tasks WHERE createdDateEpochDay = :epochDay ORDER BY id ASC")
    fun getTasksByDay(epochDay: Long): Flow<List<TaskEntity>>
}
