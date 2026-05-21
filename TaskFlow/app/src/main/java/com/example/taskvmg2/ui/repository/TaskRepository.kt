package com.example.taskvmg2.ui.repository

import com.example.taskvmg2.ui.model.Priority
import com.example.taskvmg2.ui.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object TaskRepository {
    private val _tasks = MutableStateFlow<List<Task>>(listOf(
        Task(1, "Estudiar Jetpack Compose", false, Priority.High),
        Task(2, "Hacer la compra", true, Priority.Low),
        Task(3, "Revisar código base", false, Priority.Medium),
        Task(4, "Enviar reporte", true, Priority.High),
        Task(5, "Pasear al perro", false, Priority.Low)
    ))
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    fun addTask(task: Task) {
        println("[DEBUG] Adding task: $task")
        val currentList = _tasks.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == task.id }
        if (index != -1) {
            currentList[index] = task
        } else {
            currentList.add(task)
        }
        _tasks.value = currentList
    }

    fun getTaskId(id: Int): Task? = _tasks.value.find { it.id == id }

    fun removeTask(task: Task) {
        _tasks.value = _tasks.value.filter { it.id != task.id }
    }

    fun toggleTask(task: Task) {
        _tasks.value = _tasks.value.map {
            if (it.id == task.id) it.copy(completed = !it.completed) else it
        }
    }
}