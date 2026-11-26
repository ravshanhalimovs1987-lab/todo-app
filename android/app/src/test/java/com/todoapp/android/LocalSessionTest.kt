package com.todoapp.android

import org.junit.Assert.*
import org.junit.Test

class LocalSessionTest {
    @Test fun blankOrLongNameDoesNotOpenSession() {
        val session = LocalSession(null) { error("Invalid name was persisted") }
        assertFalse(session.signIn("  "))
        assertFalse(session.signIn("a".repeat(51)))
        assertNull(session.name)
    }

    @Test fun profileRenamesOnlyAnActiveSession() {
        var stored: String? = "Старое имя"
        val session = LocalSession(stored) { stored = it }
        assertFalse(session.rename(" "))
        assertEquals("Старое имя", stored)
        assertTrue(session.rename(" Новое имя "))
        assertEquals("Новое имя", session.name)
        assertEquals("Новое имя", stored)
        assertFalse(LocalSession(null) {}.rename("Новое имя"))
    }

    @Test fun signingOutClearsSavedSession() {
        var stored: String? = "Равшан"
        val session = LocalSession(stored) { stored = it }
        session.signOut()
        assertNull(session.name)
        assertNull(LocalSession(stored) {}.name)
    }

    @Test fun loginPersistsTrimmedNameAcrossLaunches() {
        var stored: String? = null
        val session = LocalSession(stored) { stored = it }
        assertTrue(session.signIn("  Равшан  "))
        assertEquals("Равшан", session.name)
        assertEquals("Равшан", LocalSession(stored) {}.name)
    }
}
