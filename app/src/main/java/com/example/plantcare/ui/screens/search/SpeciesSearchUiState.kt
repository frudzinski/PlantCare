package com.example.plantcare.ui.screens.search

import com.example.plantcare.data.model.SpeciesSummary
import com.example.plantcare.ui.common.UiError

/** Stan wyszukiwania pierwszej strony wyników. */
sealed interface SpeciesSearchStatus {
    /** Za krótka fraza – nie wysyłamy zapytania (oszczędzamy limit API). */
    data object Idle : SpeciesSearchStatus
    data object Loading : SpeciesSearchStatus
    data object Loaded : SpeciesSearchStatus
    data class Error(val error: UiError) : SpeciesSearchStatus
}

/** Stan zakładki "Baza gatunków". */
data class SpeciesSearchUiState(
    val query: String = "",
    val status: SpeciesSearchStatus = SpeciesSearchStatus.Idle,
    val items: List<SpeciesSummary> = emptyList(),
    val total: Int = 0,
    val currentPage: Int = 0,
    val hasMore: Boolean = false,

    // Doczytywanie kolejnych stron – osobny stan, żeby błąd strony 2
    // nie zasłaniał już pokazanych wyników ze strony 1.
    val isLoadingMore: Boolean = false,
    val loadMoreError: UiError? = null
)