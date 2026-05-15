package com.christianrincon.todayonlytodo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val isCompleted: Boolean = false,
    // Stores which calendar day this task belongs to so the app can show only today's tasks.
    val createdDateEpochDay: Long
)
