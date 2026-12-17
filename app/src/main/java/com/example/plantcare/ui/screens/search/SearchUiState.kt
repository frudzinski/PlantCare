package com.example.plantcare.ui.screens.search

import com.example.plantcare.data.model.LightRequirement
import com.example.plantcare.data.model.Plant

/**
 * Stan zakładki "Moje rośliny" w wyszukiwarce.
 * results == null → pierwsze ładowanie jeszcze trwa,
 * results == pusta lista → brak wyników.
 */
data class SearchUiState(
    // --- kryteria wyszukiwania ---
    val query: String = "",
    val lightFilter: LightRequirement? = null,   // null = wszystkie stanowiska
    val onlyNeedsWatering: Boolean = false,

    // --- wyniki i stany ---
    val results: List<Plant>? = null,
    val isSearching: Boolean = false,            // trwa wyszukiwanie (pasek postępu)
    val errorMessage: String? = null,
    val isNetworkError: Boolean = false
) {
    /** Czy użytkownik włączył jakikolwiek filtr. */
    val hasActiveFilters: Boolean
        get() = lightFilter != null || onlyNeedsWatering
}