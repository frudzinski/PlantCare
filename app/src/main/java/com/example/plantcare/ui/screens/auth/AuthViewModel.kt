package com.example.plantcare.ui.screens.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcare.data.AppContainer
import com.example.plantcare.data.auth.AuthRepository
import com.example.plantcare.ui.common.toUiError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * ViewModel ekranu logowania/rejestracji.
 * Po sukcesie NIE nawiguje – zmienia się globalny stan sesji,
 * a PlantCareApp sam pokazuje aplikację.
 */
class AuthViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    // ------------------------------------------------------------------
    //  Zmiany pól
    // ------------------------------------------------------------------

    fun onModeChange(mode: AuthMode) {
        uiState = uiState.copy(
            mode = mode,
            emailError = null,
            passwordError = null,
            error = null,
            info = null
        )
    }

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, emailError = null, error = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, passwordError = null, error = null)
    }

    fun onDisplayNameChange(value: String) {
        uiState = uiState.copy(displayName = value)
    }

    fun onTogglePasswordVisibility() {
        uiState = uiState.copy(isPasswordVisible = !uiState.isPasswordVisible)
    }

    // ------------------------------------------------------------------
    //  Akcje
    // ------------------------------------------------------------------

    fun submit() {
        if (uiState.isLoading || !validate()) return
        val state = uiState

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null, info = null)
            try {
                when (state.mode) {
                    AuthMode.SIGN_IN ->
                        authRepository.signIn(state.email, state.password)
                    AuthMode.REGISTER ->
                        authRepository.register(state.email, state.password, state.displayName.ifBlank { null })
                }
                // Sukces: czyścimy hasło (ViewModel przetrwa do następnego wylogowania).
                uiState = AuthUiState(email = state.email.trim())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, error = e.toUiError().message)
            }
        }
    }

    fun sendPasswordReset() {
        val email = uiState.email.trim()
        if (!EMAIL_REGEX.matches(email)) {
            uiState = uiState.copy(emailError = "Wpisz adres e-mail, na który wyślemy link do zmiany hasła.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null, info = null)
            uiState = try {
                authRepository.sendPasswordReset(email)
                uiState.copy(
                    isLoading = false,
                    info = "Jeśli konto istnieje, wysłaliśmy na $email link do zmiany hasła."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState.copy(isLoading = false, error = e.toUiError().message)
            }
        }
    }

    // ------------------------------------------------------------------
    //  Walidacja
    // ------------------------------------------------------------------

    private fun validate(): Boolean {
        val email = uiState.email.trim()
        val emailError = when {
            email.isEmpty() -> "Podaj adres e-mail"
            !EMAIL_REGEX.matches(email) -> "Nieprawidłowy format adresu e-mail"
            else -> null
        }
        val passwordError = when {
            uiState.password.isEmpty() -> "Podaj hasło"
            uiState.mode == AuthMode.REGISTER && uiState.password.length < MIN_PASSWORD_LENGTH ->
                "Hasło musi mieć co najmniej $MIN_PASSWORD_LENGTH znaków"
            else -> null
        }

        uiState = uiState.copy(emailError = emailError, passwordError = passwordError)
        return emailError == null && passwordError == null
    }

    private companion object {
        /** Prosta kontrola formatu: coś@coś.coś (pełną weryfikację robi Firebase). */
        val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        const val MIN_PASSWORD_LENGTH = 6   // minimum wymagane przez Firebase
    }
}