package com.todoapp.android

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModelTest {

    @Before fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun resetMainDispatcher() = Dispatchers.resetMain()

    private class FakeApi(initial: List<TaskDto> = emptyList()) : TasksApi {
        private var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1
        private var serverTasks = initial
        var getTasksError: Throwable? = null
        val createdTitles = mutableListOf<String>()
        val updatedDoneById = mutableListOf<Pair<Int, Boolean>>()
        val deletedIds = mutableListOf<Int>()

        override suspend fun getTasks(): List<TaskDto> {
            getTasksError?.let { throw it }
            return serverTasks
        }

        override suspend fun createTask(body: CreateTaskRequest): TaskDto {
            createdTitles += body.title
            val task = TaskDto(nextId++, body.title, 0)
            serverTasks = serverTasks + task
            return task
        }

        override suspend fun updateTask(id: Int, body: UpdateTaskRequest): TaskDto {
            updatedDoneById += id to body.done
            serverTasks = serverTasks.map { if (it.id == id) it.copy(done = if (body.done) 1 else 0) else it }
            return serverTasks.first { it.id == id }
        }

        override suspend fun deleteTask(id: Int) {
            deletedIds += id
            serverTasks = serverTasks.filterNot { it.id == id }
        }
    }

    @Test fun successfulFetchPopulatesTasksAndClearsLoading() = runTest {
        val viewModel = TasksViewModel(FakeApi(listOf(TaskDto(1, "С сервера", 1))))

        assertEquals(listOf(Task(1, "С сервера", true)), viewModel.tasks)
        assertFalse(viewModel.isLoading)
        assertNull(viewModel.errorMessage)
    }

    @Test fun failedFetchSetsErrorMessageAndClearsLoading() = runTest {
        val api = FakeApi().apply { getTasksError = IOException("нет сети") }
        val viewModel = TasksViewModel(api)

        assertTrue(viewModel.tasks.isEmpty())
        assertFalse(viewModel.isLoading)
        assertEquals("нет сети", viewModel.errorMessage)
    }

    @Test fun failedEditDoesNotMarkStatisticsAsUnloaded() = runTest {
        val api = object : TasksApi by FakeApi(listOf(TaskDto(1, "Задача", 1))) {
            override suspend fun deleteTask(id: Int) { throw IOException("не удалено") }
        }
        val model = TasksViewModel(api)
        model.remove(1)
        assertEquals("не удалено", model.errorMessage)
        assertNull(model.loadErrorMessage)
        assertEquals(1, calculateStatistics(model.tasks).completed)
    }

    @Test fun oldRefreshCannotOverwriteNewerStatistics() = runTest {
        val first = kotlinx.coroutines.CompletableDeferred<List<TaskDto>>()
        var calls = 0
        val api = object : TasksApi by FakeApi() {
            override suspend fun getTasks(): List<TaskDto> =
                if (++calls == 1) first.await() else listOf(TaskDto(1, "Задача", 1))
        }
        val model = TasksViewModel(api)
        model.refresh()
        first.complete(listOf(TaskDto(1, "Задача", 0)))
        assertEquals(1, calculateStatistics(model.tasks).completed)
        assertFalse(model.isLoading)
    }

    @Test fun addSendsPostThenReloadsListFromServer() = runTest {
        val api = FakeApi()
        val viewModel = TasksViewModel(api)

        val accepted = viewModel.add("  Купить хлеб  ")

        assertTrue(accepted)
        assertEquals(listOf("Купить хлеб"), api.createdTitles)
        assertEquals(listOf(Task(1, "Купить хлеб", false)), viewModel.tasks)
    }

    @Test fun addWithBlankTitleNeverCallsServer() = runTest {
        val api = FakeApi()
        val viewModel = TasksViewModel(api)

        val accepted = viewModel.add("   ")

        assertFalse(accepted)
        assertTrue(api.createdTitles.isEmpty())
    }

    @Test fun markingDoneSendsPatchThenReloadsListFromServer() = runTest {
        val api = FakeApi(listOf(TaskDto(1, "Задача", 0)))
        val viewModel = TasksViewModel(api)

        viewModel.setDone(1, true)

        assertEquals(listOf(1 to true), api.updatedDoneById)
        assertEquals(listOf(Task(1, "Задача", true)), viewModel.tasks)
    }

    @Test fun deletingSendsDeleteThenReloadsListFromServer() = runTest {
        val api = FakeApi(listOf(TaskDto(1, "Задача", 0), TaskDto(2, "Другая", 0)))
        val viewModel = TasksViewModel(api)

        viewModel.remove(1)

        assertEquals(listOf(1), api.deletedIds)
        assertEquals(listOf(Task(2, "Другая", false)), viewModel.tasks)
    }
}
