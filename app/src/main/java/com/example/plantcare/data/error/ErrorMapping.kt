package com.example.plantcare.data.error

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException


fun Throwable.toDataError(): DataError = when (this) {
    is DataError -> this

    // --- problemy z połączeniem ---
    is SocketTimeoutException -> DataError.Timeout(this)
    is UnknownHostException -> DataError.NoNetwork(this)
    is ConnectException -> DataError.NoNetwork(this)
    is SerializationException -> DataError.InvalidResponse(this)
    is IOException -> DataError.NoNetwork(this)

    // --- odpowiedzi HTTP z kodem błędu ---
    is HttpException -> {
        // Perenual zwraca kod 429 zarówno przy limicie zapytań, jak i dla gatunków premium –
        // rozróżniamy je po treści odpowiedzi.
        val body = runCatching { response()?.errorBody()?.string() }.getOrNull().orEmpty()
        when {
            body.contains("upgrade", ignoreCase = true) -> DataError.PremiumOnly()
            code() == 401 || code() == 403 -> DataError.InvalidApiKey()
            code() == 404 -> DataError.NotFound()
            code() == 429 -> DataError.RateLimited()
            code() in 500..599 -> DataError.Server(code())
            else -> DataError.Unknown(this)
        }
    }

    // --- błędy parsowania / mapowania danych ---
    is IllegalArgumentException -> DataError.InvalidResponse(this)

    else -> DataError.Unknown(this)
}

suspend fun <T> safeApiCall(block: suspend () -> T): T =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw e.toDataError()
    }