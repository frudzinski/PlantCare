package com.example.plantcare.data.model

/** Wynik przenoszenia roślin lokalnych na konto. */
data class LocalImportResult(
    val moved: Int,
    val duplicatesRemoved: Int
)