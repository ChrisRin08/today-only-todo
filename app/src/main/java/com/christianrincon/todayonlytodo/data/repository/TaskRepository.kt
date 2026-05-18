package com.christianrincon.todayonlytodo.data.repository

import com.christianrincon.todayonlytodo.data.local.TaskDao
import com.christianrincon.todayonlytodo.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// The repository keeps the rest of the app from talking directly to the DAO.
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao
) {
    fun getTasksByDay(epochDay: Long): Flow<List<TaskEntity>> {
        return taskDao.getTasksByDay(epochDay)
    }

    suspend fun insertTask(task: TaskEntity) {
        taskDao.insertTask(task)
    }

    suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    suspend fun deleteTasksByDay(epochDay: Long) {
        taskDao.deleteTasksByDay(epochDay)
    }
}
