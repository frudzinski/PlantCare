package com.example.plantcare.data.auth

/**
 * Operacje na koncie użytkownika. Każda metoda może rzucić DataError.
 * Wynik logowania/wylogowania widać w globalnym stanie sesji (SessionManager).
 */
interface AuthRepository {
    suspend fun signIn(email: String, password: String)
    suspend fun register(email: String, password: String, displayName: String?)
    suspend fun sendPasswordReset(email: String)
    suspend fun signOut()
}