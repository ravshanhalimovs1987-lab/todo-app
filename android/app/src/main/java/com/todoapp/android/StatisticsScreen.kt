package com.todoapp.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun StatisticsScreen(
    tasks: List<Task>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Статистика", style = MaterialTheme.typography.headlineMedium)
        when {
            isLoading -> CircularProgressIndicator()
            errorMessage != null -> {
                Text("Не удалось обновить статистику", color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = onRetry) { Text("Повторить") }
            }
            else -> {
                val stats = calculateStatistics(tasks)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Всего задач: ${stats.total}")
                        Text("Выполнено: ${stats.completed}")
                        Text("Осталось: ${stats.remaining}")
                        Text("Прогресс: ${stats.percent}%", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(
                            progress = { if (stats.total == 0) 0f else stats.completed.toFloat() / stats.total },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (stats.total == 0) Text("Добавьте задачу, чтобы отслеживать прогресс.")
            }
        }
    }
}
