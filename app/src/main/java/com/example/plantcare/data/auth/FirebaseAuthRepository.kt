package com.example.plantcare.data.auth

import com.example.plantcare.data.session.AppUser
import com.example.plantcare.data.session.SessionManager
import com.example.plantcare.data.session.SessionState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Logowanie przez Firebase Authentication.
 * Pełni dwie role:
 *  - AuthRepository – operacje (logowanie, rejestracja, wylogowanie),
 *  - SessionManager – globalny stan sesji dla reszty aplikacji.
 */
class FirebaseAuthRepository(
    private val auth: FirebaseAuth
) : AuthRepository, SessionManager {

    // Firebase pamięta sesję na urządzeniu – currentUser jest dostępny od razu,
    // także bez internetu, więc stan początkowy znamy natychmiast.
    private val _sessionState = MutableStateFlow(auth.currentUser.toSessionState())
    override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    init {
        // Firebase powiadamia o każdym zalogowaniu i wylogowaniu.
        auth.addAuthStateListener { firebaseAuth ->
            _sessionState.value = firebaseAuth.currentUser.toSessionState()
        }
    }

    override suspend fun signIn(email: String, password: String) {
        authCall {
            auth.signInWithEmailAndPassword(email.trim(), password).await()
        }
    }

    override suspend fun register(email: String, password: String, displayName: String?) {
        authCall {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user
            if (user != null && !displayName.isNullOrBlank()) {
                val profileUpdate = UserProfileChangeRequest.Builder()
                    .setDisplayName(displayName.trim())
                    .build()
                user.updateProfile(profileUpdate).await()
                // Zmiana profilu nie wywołuje AuthStateListener – aktualizujemy stan ręcznie.
                _sessionState.value = SessionState.SignedIn(user.toAppUser())
            }
        }
    }

    override suspend fun sendPasswordReset(email: String) {
        authCall {
            auth.sendPasswordResetEmail(email.trim()).await()
        }
    }

    override suspend fun signOut() {
        // Wylogowanie jest lokalne i natychmiastowe – działa także offline.
        auth.signOut()
    }

    /** Wspólna obsługa błędów: każdy wyjątek Firebase → DataError. */
    private suspend fun <T> authCall(block: suspend () -> T): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw e.toAuthError()
        }
}

private fun FirebaseUser?.toSessionState(): SessionState =
    if (this == null) SessionState.SignedOut else SessionState.SignedIn(toAppUser())

private fun FirebaseUser.toAppUser(): AppUser =
    AppUser(uid = uid, email = email, displayName = displayName)