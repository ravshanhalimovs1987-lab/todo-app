package com.todoapp.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun ProfileScreen(
    name: String,
    onSave: (String) -> Boolean,
    onSignOut: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var draft by rememberSaveable(name) { mutableStateOf(name) }
    var invalid by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Профиль", style = MaterialTheme.typography.headlineMedium)
        Text("Имя хранится на этом устройстве. Выход не удаляет задачи.")
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it.take(MaxProfileNameLength + 1); invalid = false; saved = false },
            label = { Text("Имя") },
            isError = invalid,
            supportingText = {
                when {
                    invalid -> Text("Введите от 1 до $MaxProfileNameLength символов")
                    saved -> Text("Имя сохранено")
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = { saved = onSave(draft); invalid = !saved }) { Text("Сохранить") }
        OutlinedButton(onClick = onOpenSettings) { Text("Настройки") }
        OutlinedButton(onClick = onSignOut) { Text("Выйти из профиля") }
    }
}
