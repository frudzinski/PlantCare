package com.example.plantcare.data.session

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map

/**
 * Globalne źródło informacji o zalogowanym użytkowniku.
 * Implementacje: LocalSessionManager (teraz), FirebaseSessionManager (krok 3.5).
 */
interface SessionManager {
    val sessionState: StateFlow<SessionState>
}

/**
 * UID zalogowanego użytkownika – emituje nową wartość tylko przy zmianie konta.
 * Używane przez repozytoria do filtrowania danych.
 */
val SessionManager.currentUserId: Flow<String>
    get() = sessionState
        .filterIsInstance<SessionState.SignedIn>()
        .map { it.user.uid }
        .distinctUntilChanged()