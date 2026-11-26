package com.todoapp.android

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal const val MaxProfileNameLength = 50

internal class LocalSession(initialName: String?, private val persist: (String?) -> Unit) {
    var name by mutableStateOf(initialName)
        private set

    fun signIn(input: String): Boolean = name == null && updateName(input)

    fun rename(input: String): Boolean = name != null && updateName(input)

    fun signOut() {
        persist(null)
        name = null
    }

    private fun updateName(input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed.length > MaxProfileNameLength) return false
        persist(trimmed)
        name = trimmed
        return true
    }
}
