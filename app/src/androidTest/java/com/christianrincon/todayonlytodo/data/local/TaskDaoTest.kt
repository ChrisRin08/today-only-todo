package com.christianrincon.todayonlytodo.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var taskDao: TaskDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        taskDao = database.taskDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun getTasksByDay_returnsOnlyTasksForRequestedEpochDay() = runTest {
        val today = 20_000L
        val yesterday = today - 1

        taskDao.insertTask(TaskEntity(title = "Today task", createdDateEpochDay = today))
        taskDao.insertTask(TaskEntity(title = "Yesterday task", createdDateEpochDay = yesterday))

        val tasks = taskDao.getTasksByDay(today).first()

        assertEquals(1, tasks.size)
        assertEquals("Today task", tasks.first().title)
    }

    @Test
    fun getTasksByDay_doesNotReturnYesterdaysTasks() = runTest {
        val today = 20_000L
        val yesterday = today - 1

        taskDao.insertTask(TaskEntity(title = "Yesterday task", createdDateEpochDay = yesterday))

        val tasks = taskDao.getTasksByDay(today).first()

        assertEquals(emptyList<TaskEntity>(), tasks)
    }

    @Test
    fun getTasksByDay_ordersTasksNewestFirstByIdDescending() = runTest {
        val today = 20_000L

        taskDao.insertTask(TaskEntity(title = "First task", createdDateEpochDay = today))
        taskDao.insertTask(TaskEntity(title = "Second task", createdDateEpochDay = today))
        taskDao.insertTask(TaskEntity(title = "Third task", createdDateEpochDay = today))

        val tasks = taskDao.getTasksByDay(today).first()

        assertEquals(listOf("Third task", "Second task", "First task"), tasks.map { it.title })
    }

    @Test
    fun updateTask_changesCompletionState() = runTest {
        val today = 20_000L
        taskDao.insertTask(TaskEntity(title = "Task", createdDateEpochDay = today))
        val task = taskDao.getTasksByDay(today).first().first()

        taskDao.updateTask(task.copy(isCompleted = true))

        val updatedTask = taskDao.getTasksByDay(today).first().first()
        assertEquals(true, updatedTask.isCompleted)
    }

    @Test
    fun deleteTask_removesOneSelectedTask() = runTest {
        val today = 20_000L
        taskDao.insertTask(TaskEntity(title = "Keep", createdDateEpochDay = today))
        taskDao.insertTask(TaskEntity(title = "Delete", createdDateEpochDay = today))
        val taskToDelete = taskDao.getTasksByDay(today).first().first { it.title == "Delete" }

        taskDao.deleteTask(taskToDelete)

        val tasks = taskDao.getTasksByDay(today).first()
        assertEquals(1, tasks.size)
        assertEquals("Keep", tasks.first().title)
    }

    @Test
    fun deleteTasksByDay_clearsOnlyRequestedEpochDay() = runTest {
        val today = 20_000L
        val yesterday = today - 1
        taskDao.insertTask(TaskEntity(title = "Today task", createdDateEpochDay = today))
        taskDao.insertTask(TaskEntity(title = "Yesterday task", createdDateEpochDay = yesterday))

        taskDao.deleteTasksByDay(today)

        assertEquals(emptyList<TaskEntity>(), taskDao.getTasksByDay(today).first())
        assertFalse(taskDao.getTasksByDay(yesterday).first().isEmpty())
        assertEquals("Yesterday task", taskDao.getTasksByDay(yesterday).first().first().title)
    }
}
