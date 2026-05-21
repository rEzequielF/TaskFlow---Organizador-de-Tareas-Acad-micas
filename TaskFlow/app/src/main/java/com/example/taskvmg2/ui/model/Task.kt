package com.example.taskvmg2.ui.model

enum class Priority {
    Low, Medium, High
}

data class Task(
    val id: Int,
    val title: String,
    val completed: Boolean = false,
    val priority: Priority = Priority.Low
)
