package com.example.plantcare.data.session

import com.example.plantcare.data.local.LOCAL_USER_ID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tymczasowa sesja bez logowania – zawsze "zalogowany" użytkownik lokalny.
 * W kroku 3.5 zastąpi go FirebaseSessionManager.
 */
class LocalSessionManager : SessionManager {
    override val sessionState: StateFlow<SessionState> =
        MutableStateFlow(
            SessionState.SignedIn(
                AppUser(uid = LOCAL_USER_ID, email = null, displayName = "Użytkownik lokalny")
            )
        ).asStateFlow()
}