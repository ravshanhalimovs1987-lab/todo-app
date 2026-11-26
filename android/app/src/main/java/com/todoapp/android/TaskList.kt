package com.todoapp.android

data class Task(val id: Int, val title: String, val done: Boolean = false)

class TaskList {
    private var nextId = 1
    var tasks: List<Task> = emptyList()
        private set

    fun add(input: String): Boolean {
        val title = input.trim()
        if (title.isEmpty()) return false
        tasks = tasks + Task(nextId++, title)
        return true
    }

    fun setDone(id: Int, done: Boolean) {
        tasks = tasks.map { task -> if (task.id == id) task.copy(done = done) else task }
    }

    fun remove(id: Int) {
        tasks = tasks.filterNot { it.id == id }
    }

    fun replaceAll(newTasks: List<Task>) {
        tasks = newTasks
        nextId = (newTasks.maxOfOrNull { it.id } ?: 0) + 1
    }
}
