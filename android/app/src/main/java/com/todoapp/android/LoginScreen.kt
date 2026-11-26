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
internal fun LoginScreen(onSignIn: (String) -> Boolean) {
    var name by rememberSaveable { mutableStateOf("") }
    var invalid by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Вход", style = MaterialTheme.typography.headlineMedium)
        Text("Введите имя для локального профиля. Пароль не нужен, задачи не привязаны к профилю.")
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(MaxProfileNameLength + 1); invalid = false },
            label = { Text("Имя") },
            isError = invalid,
            supportingText = { if (invalid) Text("Введите от 1 до $MaxProfileNameLength символов") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = { invalid = !onSignIn(name) }, modifier = Modifier.fillMaxWidth()) {
            Text("Войти")
        }
    }
}
