package com.example.plantcare.ui.common

import com.example.plantcare.data.error.toDataError


data class UiError(
    val message: String,
    val isConnectionProblem: Boolean
)

fun Throwable.toUiError(): UiError {
    val error = toDataError()
    return UiError(
        message = error.message ?: "Wystąpił nieoczekiwany błąd.",
        isConnectionProblem = error.isConnectionProblem
    )
}