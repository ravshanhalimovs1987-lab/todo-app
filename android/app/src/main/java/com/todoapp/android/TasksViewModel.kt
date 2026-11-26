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
    var loadErrorMessage by mutableStateOf<String?>(null)
        private set
    private var editErrorMessage by mutableStateOf<String?>(null)
    val errorMessage: String? get() = editErrorMessage ?: loadErrorMessage
    private var refreshVersion = 0L

    init {
        refresh()
    }

    fun refresh() {
        val version = ++refreshVersion
        isLoading = true
        loadErrorMessage = null
        viewModelScope.launch {
            try {
                val fetched = api.getTasks().map(TaskDto::toTask)
                if (version == refreshVersion) {
                    taskList.replaceAll(fetched)
                    tasks = taskList.tasks
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                if (version == refreshVersion) {
                    loadErrorMessage = e.message ?: "Не удалось загрузить задачи"
                }
            } finally {
                if (version == refreshVersion) isLoading = false
            }
        }
    }

    fun add(title: String): Boolean {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return false
        editErrorMessage = null
        viewModelScope.launch {
            try {
                api.createTask(CreateTaskRequest(trimmed))
                refresh()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                editErrorMessage = e.message ?: "Не удалось добавить задачу"
            }
        }
        return true
    }

    fun setDone(id: Int, done: Boolean) {
        editErrorMessage = null
        viewModelScope.launch {
            try {
                api.updateTask(id, UpdateTaskRequest(done))
                refresh()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                editErrorMessage = e.message ?: "Не удалось обновить задачу"
            }
        }
    }

    fun remove(id: Int) {
        editErrorMessage = null
        viewModelScope.launch {
            try {
                api.deleteTask(id)
                refresh()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                editErrorMessage = e.message ?: "Не удалось удалить задачу"
            }
        }
    }
}
