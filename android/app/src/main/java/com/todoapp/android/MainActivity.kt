package com.todoapp.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider

private val SeedBlue = Color(0xFF3F5EFB)
private val TodoLightColors = lightColorScheme(
    primary = SeedBlue,
    secondary = Color(0xFF00B4A0),
    error = Color(0xFFE5484D),
    surfaceVariant = Color(0xFFEEF1FF),
    background = Color(0xFFF7F8FC),
)
private val TodoDarkColors = darkColorScheme(
    primary = Color(0xFF8FA6FF),
    secondary = Color(0xFF4DD9C7),
    error = Color(0xFFFF8A8A),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val profile = getSharedPreferences("local_profile", MODE_PRIVATE)
        val session = LocalSession(profile.getString("name", null)) { name ->
            profile.edit().putString("name", name).apply()
        }
        val model by lazy { ViewModelProvider(this)[TasksViewModel::class.java] }
        setContent {
            val isDark = androidx.compose.foundation.isSystemInDarkTheme()
            MaterialTheme(colorScheme = if (isDark) TodoDarkColors else TodoLightColors) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val name = session.name
                    if (name == null) {
                        LoginScreen(onSignIn = session::signIn)
                    } else {
                        MainScreens(model, name, session::rename, session::signOut)
                    }
                }
            }
        }
    }
}

private enum class Screen(val label: String) {
    Tasks("Задачи"), Profile("Профиль"), Statistics("Статистика"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreens(model: TasksViewModel, name: String, onRename: (String) -> Boolean, onSignOut: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(Screen.Tasks) }
    val screenState = rememberSaveableStateHolder()
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = settingsOpen || screen != Screen.Tasks) {
        if (settingsOpen) settingsOpen = false else screen = Screen.Tasks
    }
    if (settingsOpen) {
        SettingsScreen(onBack = { settingsOpen = false }, modifier = Modifier.safeDrawingPadding())
        return
    }
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        PrimaryTabRow(selectedTabIndex = screen.ordinal) {
            Screen.entries.forEach { tab ->
                Tab(selected = tab == screen, onClick = { screen = tab }, text = { Text(tab.label) })
            }
        }
        Box(Modifier.weight(1f)) {
            screenState.SaveableStateProvider(screen.name) {
                when (screen) {
                    Screen.Tasks -> TasksScreen(
                        tasks = model.tasks,
                        isLoading = model.isLoading,
                        errorMessage = model.errorMessage,
                        onAdd = model::add,
                        onDoneChange = model::setDone,
                        onDelete = model::remove,
                    )
                    Screen.Profile -> ProfileScreen(name, onRename, onSignOut, onOpenSettings = { settingsOpen = true })
                    Screen.Statistics -> StatisticsScreen(model.tasks, model.isLoading, model.loadErrorMessage, model::refresh)
                }
            }
        }
    }
}

@Composable
private fun TasksScreen(
    tasks: List<Task>,
    isLoading: Boolean,
    errorMessage: String?,
    onAdd: (String) -> Boolean,
    onDoneChange: (Int, Boolean) -> Unit,
    onDelete: (Int) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "Задачи",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        val remaining = tasks.count { !it.done }
        if (tasks.isNotEmpty()) {
            Text(
                text = "Осталось: $remaining из ${tasks.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Новая задача") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { if (onAdd(title)) title = "" },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.height(56.dp),
            ) {
                Text("Добавить", fontWeight = FontWeight.SemiBold)
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        if (errorMessage != null) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Ошибка: $errorMessage",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        if (!isLoading && errorMessage == null && tasks.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "Пока нет задач",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(tasks, key = { it.id }) { task ->
                TaskRow(task = task, onDoneChange = onDoneChange, onDelete = onDelete)
            }
        }
    }
}

@Composable
private fun TaskRow(
    task: Task,
    onDoneChange: (Int, Boolean) -> Unit,
    onDelete: (Int) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.done) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = task.done,
                onCheckedChange = { onDoneChange(task.id, it) },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.secondary),
            )
            Text(
                text = task.title,
                textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                color = if (task.done) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            TextButton(
                onClick = { onDelete(task.id) },
                shape = CircleShape,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.size(40.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            ) {
                Text("✕", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
