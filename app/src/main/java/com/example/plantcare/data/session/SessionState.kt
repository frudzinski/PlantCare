package com.example.plantcare.data.session

/** Zalogowany użytkownik (dane potrzebne aplikacji, niezależne od Firebase). */
data class AppUser(
    val uid: String,
    val email: String?,
    val displayName: String?
)

/** Globalny stan sesji. */
sealed interface SessionState {
    /** Start aplikacji – jeszcze nie wiadomo, czy ktoś jest zalogowany. */
    data object Unknown : SessionState

    /** Nikt nie jest zalogowany → ekran logowania (krok 3.6). */
    data object SignedOut : SessionState

    /** Użytkownik zalogowany. */
    data class SignedIn(val user: AppUser) : SessionState
}