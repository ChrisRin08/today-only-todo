package com.christianrincon.todayonlytodo.ui.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.christianrincon.todayonlytodo.data.local.TaskEntity
import com.christianrincon.todayonlytodo.data.repository.TaskRepository
import com.christianrincon.todayonlytodo.domain.ClockProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    clockProvider: ClockProvider
) : ViewModel() {
    // This value controls which calendar day's tasks are shown.
    private val todayEpochDay = clockProvider.today().toEpochDay()

    // The UI can observe this StateFlow later to redraw when today's tasks change.
    val tasks: StateFlow<List<TaskEntity>> = taskRepository.getTasksByDay(todayEpochDay)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTask(title: String) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isBlank()) return

        viewModelScope.launch {
            taskRepository.insertTask(
                TaskEntity(
                    title = trimmedTitle,
                    createdDateEpochDay = todayEpochDay
                )
            )
        }
    }

    fun toggleComplete(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.updateTask(
                task.copy(isCompleted = !task.isCompleted)
            )
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
        }
    }

    fun clearToday() {
        viewModelScope.launch {
            taskRepository.deleteTasksByDay(todayEpochDay)
        }
    }
}
