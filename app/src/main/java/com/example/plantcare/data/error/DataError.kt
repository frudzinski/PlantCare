package com.example.plantcare.data.error

sealed class DataError(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause) {

    /** Brak połączenia z internetem (lub połączenie zerwane). */
    class NoNetwork(cause: Throwable? = null) :
        DataError("Brak połączenia z internetem. Sprawdź sieć i spróbuj ponownie.", cause)

    /** Serwer nie odpowiedział w wyznaczonym czasie. */
    class Timeout(cause: Throwable? = null) :
        DataError("Serwer nie odpowiada. Spróbuj ponownie za chwilę.", cause)

    /** Nie skonfigurowano klucza API w local.properties. */
    class MissingApiKey :
        DataError("Brak klucza API. Dodaj PERENUAL_API_KEY do pliku local.properties.")

    /** Serwer odrzucił klucz API (HTTP 401/403). */
    class InvalidApiKey :
        DataError("Klucz API jest nieprawidłowy lub wygasł.")

    /** Przekroczono limit zapytań darmowego planu (HTTP 429). */
    class RateLimited :
        DataError("Wykorzystano dzienny limit zapytań do bazy roślin. Spróbuj ponownie jutro.")

    /** Dane dostępne tylko w płatnym planie Perenual. */
    class PremiumOnly :
        DataError("Szczegóły tego gatunku są dostępne tylko w płatnym planie bazy Perenual.")

    /** Błąd logowania lub rejestracji z konkretnym komunikatem (złe hasło, zajęty e-mail…). */
    class AuthFailed(message: String) : DataError(message)

    /** Zasób nie istnieje (HTTP 404). */
    class NotFound :
        DataError("Nie znaleziono danych w bazie roślin.")

    /** Błąd po stronie serwera (HTTP 5xx). */
    class Server(val code: Int) :
        DataError("Serwer bazy roślin ma chwilowy problem (kod $code). Spróbuj później.")

    /** Odpowiedź serwera ma nieoczekiwany format. */
    class InvalidResponse(cause: Throwable? = null) :
        DataError("Otrzymano nieprawidłowe dane z serwera.", cause)

    /** Każdy inny, nieprzewidziany błąd. */
    class Unknown(cause: Throwable? = null) :
        DataError("Wystąpił nieoczekiwany błąd.", cause)

    /** Czy błąd dotyczy połączenia – UI pokaże wtedy wariant "brak sieci". */
    val isConnectionProblem: Boolean
        get() = this is NoNetwork || this is Timeout
}