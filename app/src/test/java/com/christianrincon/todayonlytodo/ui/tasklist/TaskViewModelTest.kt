package com.christianrincon.todayonlytodo.ui.tasklist

import com.christianrincon.todayonlytodo.MainDispatcherRule
import com.christianrincon.todayonlytodo.data.local.TaskDao
import com.christianrincon.todayonlytodo.data.local.TaskEntity
import com.christianrincon.todayonlytodo.data.repository.TaskRepository
import com.christianrincon.todayonlytodo.domain.ClockProvider
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val fakeToday = LocalDate.of(2026, 5, 18)
    private val fakeTodayEpochDay = fakeToday.toEpochDay()

    @Test
    fun addTask_addsTaskWithFakeTodaysEpochDay() = runTest(mainDispatcherRule.testDispatcher) {
        val fakeTaskDao = FakeTaskDao()
        val viewModel = createViewModel(fakeTaskDao)

        viewModel.addTask(" Finish test ")
        advanceUntilIdle()

        assertEquals(1, fakeTaskDao.tasks.value.size)
        assertEquals("Finish test", fakeTaskDao.tasks.value.first().title)
        assertEquals(fakeTodayEpochDay, fakeTaskDao.tasks.value.first().createdDateEpochDay)
    }

    @Test
    fun addTask_ignoresBlankOrWhitespaceOnlyTitle() = runTest(mainDispatcherRule.testDispatcher) {
        val fakeTaskDao = FakeTaskDao()
        val viewModel = createViewModel(fakeTaskDao)

        viewModel.addTask("")
        viewModel.addTask("   ")
        advanceUntilIdle()

        assertTrue(fakeTaskDao.tasks.value.isEmpty())
    }

    @Test
    fun toggleComplete_flipsIsCompleted() = runTest(mainDispatcherRule.testDispatcher) {
        val fakeTaskDao = FakeTaskDao()
        val viewModel = createViewModel(fakeTaskDao)
        val task = TaskEntity(
            id = 1,
            title = "Toggle task",
            isCompleted = false,
            createdDateEpochDay = fakeTodayEpochDay
        )
        fakeTaskDao.seed(task)

        viewModel.toggleComplete(task)
        advanceUntilIdle()

        assertEquals(true, fakeTaskDao.tasks.value.first().isCompleted)
    }

    @Test
    fun clearToday_clearsOnlyFakeTodaysTasks() = runTest(mainDispatcherRule.testDispatcher) {
        val fakeTaskDao = FakeTaskDao()
        val viewModel = createViewModel(fakeTaskDao)
        fakeTaskDao.seed(
            TaskEntity(id = 1, title = "Today", createdDateEpochDay = fakeTodayEpochDay),
            TaskEntity(id = 2, title = "Yesterday", createdDateEpochDay = fakeTodayEpochDay - 1)
        )

        viewModel.clearToday()
        advanceUntilIdle()

        assertEquals(1, fakeTaskDao.tasks.value.size)
        assertEquals("Yesterday", fakeTaskDao.tasks.value.first().title)
    }

    private fun createViewModel(fakeTaskDao: FakeTaskDao): TaskViewModel {
        return TaskViewModel(
            taskRepository = TaskRepository(fakeTaskDao),
            clockProvider = FakeClockProvider(fakeToday)
        )
    }
}

private class FakeClockProvider(
    private val today: LocalDate
) : ClockProvider {
    override fun today(): LocalDate = today
}

private class FakeTaskDao : TaskDao {
    val tasks = MutableStateFlow<List<TaskEntity>>(emptyList())
    private var nextId = 1

    fun seed(vararg seededTasks: TaskEntity) {
        tasks.value = seededTasks.toList()
        nextId = (seededTasks.maxOfOrNull { it.id } ?: 0) + 1
    }

    override suspend fun insertTask(task: TaskEntity) {
        val taskToInsert = if (task.id == 0) {
            task.copy(id = nextId++)
        } else {
            task
        }
        tasks.value = tasks.value + taskToInsert
    }

    override suspend fun updateTask(task: TaskEntity) {
        tasks.value = tasks.value.map { existingTask ->
            if (existingTask.id == task.id) task else existingTask
        }
    }

    override suspend fun deleteTask(task: TaskEntity) {
        tasks.value = tasks.value.filterNot { it.id == task.id }
    }

    override suspend fun deleteTasksByDay(epochDay: Long) {
        tasks.value = tasks.value.filterNot { it.createdDateEpochDay == epochDay }
    }

    override fun getTasksByDay(epochDay: Long): Flow<List<TaskEntity>> {
        return tasks.map { taskList ->
            taskList
                .filter { it.createdDateEpochDay == epochDay }
                .sortedByDescending { it.id }
        }
    }
}
