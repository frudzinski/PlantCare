package com.example.plantcare.data.auth

import com.example.plantcare.data.error.DataError
import com.example.plantcare.data.error.toDataError
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

/**
 * Wyjątki Firebase Auth → DataError z polskim komunikatem.
 * Kolejność ma znaczenie: WeakPassword dziedziczy po InvalidCredentials.
 */
fun Throwable.toAuthError(): DataError = when (this) {
    is DataError -> this

    is FirebaseNetworkException -> DataError.NoNetwork(this)

    is FirebaseTooManyRequestsException ->
        DataError.AuthFailed("Zbyt wiele prób. Odczekaj chwilę i spróbuj ponownie.")

    is FirebaseAuthWeakPasswordException ->
        DataError.AuthFailed("Hasło jest zbyt słabe – użyj co najmniej 6 znaków.")

    is FirebaseAuthUserCollisionException ->
        DataError.AuthFailed("Konto z tym adresem e-mail już istnieje. Zaloguj się.")

    is FirebaseAuthInvalidUserException ->
        DataError.AuthFailed("Nie znaleziono konta o tym adresie lub zostało ono wyłączone.")

    is FirebaseAuthInvalidCredentialsException ->
        if (errorCode == "ERROR_INVALID_EMAIL") {
            DataError.AuthFailed("Nieprawidłowy format adresu e-mail.")
        } else {
            DataError.AuthFailed("Nieprawidłowy e-mail lub hasło.")
        }

    else -> toDataError()
}