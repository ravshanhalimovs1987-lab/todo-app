package com.todoapp.android

import org.junit.Assert.*
import org.junit.Test

class TaskListTest {
    @Test fun addsTrimmedTitleAsIncomplete() {
        val list = TaskList()
        list.add("  Купить молоко  ")
        assertEquals(listOf(Task(1, "Купить молоко", false)), list.tasks)
    }

    @Test fun ignoresBlankInput() {
        val list = TaskList()
        assertFalse(list.add(" \t "))
        assertTrue(list.tasks.isEmpty())
    }

    @Test fun updatesOnlySelectedTaskInBothDirections() {
        val list = TaskList()
        list.add("Одинаковое название")
        list.add("Одинаковое название")
        val selected = list.tasks.last().id
        list.setDone(selected, true)
        assertEquals(listOf(false, true), list.tasks.map(Task::done))
        list.setDone(selected, false)
        assertEquals(listOf(false, false), list.tasks.map(Task::done))
    }

    @Test fun replaceAllAdoptsServerIdsAndResumesCounterAboveThem() {
        val list = TaskList()
        list.replaceAll(listOf(Task(5, "С сервера", true), Task(2, "Другая", false)))
        assertEquals(listOf(Task(5, "С сервера", true), Task(2, "Другая", false)), list.tasks)
        list.add("Новая локальная")
        assertEquals(6, list.tasks.last().id)
    }

    @Test fun replaceAllOnEmptyServerListResetsCounterToOne() {
        val list = TaskList()
        list.add("Будет заменена")
        list.replaceAll(emptyList())
        assertTrue(list.tasks.isEmpty())
        list.add("Первая после замены")
        assertEquals(1, list.tasks.single().id)
    }

    @Test fun deletesOnlySelectedTaskAndNeverReusesId() {
        val list = TaskList()
        list.add("Первая")
        list.add("Вторая")
        val second = list.tasks.last()
        list.remove(second.id)
        list.add("Третья")
        assertEquals(listOf("Первая", "Третья"), list.tasks.map(Task::title))
        assertTrue(list.tasks.last().id > second.id)
    }
}
