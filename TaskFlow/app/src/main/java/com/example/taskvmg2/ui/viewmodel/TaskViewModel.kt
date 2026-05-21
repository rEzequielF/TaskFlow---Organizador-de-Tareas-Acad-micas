package com.example.taskvmg2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskvmg2.ui.model.Priority
import com.example.taskvmg2.ui.repository.TaskRepository
import com.example.taskvmg2.ui.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TaskViewModel : ViewModel() {
    private val repository = TaskRepository

    val tasks: StateFlow<List<Task>> = repository.tasks

    private val _id = MutableStateFlow("")
    val id: StateFlow<String> = _id.asStateFlow()

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _completed = MutableStateFlow(false)
    val completed: StateFlow<Boolean> = _completed.asStateFlow()

    private val _priority = MutableStateFlow(Priority.Low)
    val priority: StateFlow<Priority> = _priority.asStateFlow()

    fun onIdChange(newId: String) {
        _id.value = newId
    }
    fun onTitleChange(newTitle: String) {
        _title.value = newTitle
    }
    fun onCompletedChange(newCompleted: Boolean) {
        _completed.value = newCompleted
    }
    fun onPriorityChange(newPriority: Priority) {
        _priority.value = newPriority
    }

    fun loadTask(taskId: Int?) {
        if (taskId == null) {
            clearForm()
        } else {
            val task = repository.getTaskId(taskId)
            task?.let {
                _id.value = it.id.toString()
                _title.value = it.title
                _completed.value = it.completed
                _priority.value = it.priority
            }
        }
    }
    fun addTask(task: Task) {
        repository.addTask(task)
    }
    fun removeTask(task: Task) {
        repository.removeTask(task)
    }
    fun toggleTask(task: Task) {
        repository.toggleTask(task)
    }
    fun clearForm(){
        _id.value = ""
        _title.value = ""
        _completed.value = false
        _priority.value = Priority.Low
    }
}