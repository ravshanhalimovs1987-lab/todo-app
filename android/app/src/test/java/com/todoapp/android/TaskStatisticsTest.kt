package com.todoapp.android

import org.junit.Assert.assertEquals
import org.junit.Test

class TaskStatisticsTest {
    @Test fun emptyListHasZeroCompletion() {
        assertEquals(TaskStatistics(0, 0, 0, 0), calculateStatistics(emptyList()))
    }

    @Test fun mixedTasksProduceCountsAndRoundedPercentage() {
        val tasks = listOf(Task(1, "Первая", true), Task(2, "Вторая", true), Task(3, "Третья"))
        assertEquals(TaskStatistics(3, 2, 1, 67), calculateStatistics(tasks))
    }

    @Test fun fullyDoneListHasOneHundredPercentCompletion() {
        assertEquals(TaskStatistics(1, 1, 0, 100), calculateStatistics(listOf(Task(1, "Готово", true))))
    }
}
