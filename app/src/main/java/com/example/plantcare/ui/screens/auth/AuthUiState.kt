package com.example.plantcare.ui.screens.auth

/** Tryb ekranu: logowanie albo rejestracja. */
enum class AuthMode(val label: String) {
    SIGN_IN("Logowanie"),
    REGISTER("Rejestracja")
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,

    // --- pola formularza ---
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isPasswordVisible: Boolean = false,

    // --- walidacja ---
    val emailError: String? = null,
    val passwordError: String? = null,

    // --- stan operacji ---
    val isLoading: Boolean = false,
    val error: String? = null,     // błąd z serwera (złe hasło, brak sieci…)
    val info: String? = null       // informacja (np. wysłano link resetu hasła)
)