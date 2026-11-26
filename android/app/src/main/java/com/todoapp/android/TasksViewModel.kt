package com.todoapp.android

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class TasksViewModel(
    private val api: TasksApi = TasksApiClient.service,
) : ViewModel() {
    private val taskList = TaskList()
    var tasks by mutableStateOf(taskList.tasks)
        private set
    var isLoading by mutableStateOf(true)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        refresh()
    }

    fun refresh() {
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            try {
                val fetched = api.getTasks().map(TaskDto::toTask)
                taskList.replaceAll(fetched)
                tasks = taskList.tasks
            } catch (e: Exception) {
                errorMessage = e.message ?: "Не удалось загрузить задачи"
            } finally {
                isLoading = false
            }
        }
    }

    fun add(title: String): Boolean {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return false
        viewModelScope.launch {
            try {
                api.createTask(CreateTaskRequest(trimmed))
                refresh()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Не удалось добавить задачу"
            }
        }
        return true
    }

    fun setDone(id: Int, done: Boolean) {
        viewModelScope.launch {
            try {
                api.updateTask(id, UpdateTaskRequest(done))
                refresh()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Не удалось обновить задачу"
            }
        }
    }

    fun remove(id: Int) {
        viewModelScope.launch {
            try {
                api.deleteTask(id)
                refresh()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Не удалось удалить задачу"
            }
        }
    }
}
