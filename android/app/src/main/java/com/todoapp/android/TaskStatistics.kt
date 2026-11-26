package com.todoapp.android

import kotlin.math.roundToInt

internal data class TaskStatistics(val total: Int, val completed: Int, val remaining: Int, val percent: Int)

internal fun calculateStatistics(tasks: List<Task>): TaskStatistics {
    val completed = tasks.count { it.done }
    val percent = if (tasks.isEmpty()) 0 else (100.0 * completed / tasks.size).roundToInt()
    return TaskStatistics(tasks.size, completed, tasks.size - completed, percent)
}
