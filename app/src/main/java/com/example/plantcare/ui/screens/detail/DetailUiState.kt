package com.example.plantcare.ui.screens.detail

import com.example.plantcare.data.model.Plant
import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.ui.common.UiError

/** Stan całego ekranu szczegółów. */
sealed interface DetailUiState {

    data object Loading : DetailUiState

    /**
     * Roślina wczytana. Informacje o gatunku mają własny stan (careInfo),
     * bo pochodzą z internetu i mogą się nie udać niezależnie od reszty ekranu.
     */
    data class Success(
        val plant: Plant,
        val careInfo: CareInfoState,
        val isOffline: Boolean = false    // brak internetu → dane gatunku z pamięci urządzenia
    ) : DetailUiState

    data object NotFound : DetailUiState

    data class Error(
        val message: String,
        val isNetworkError: Boolean
    ) : DetailUiState
}

/** Stan sekcji "Informacje o gatunku" (dane z zewnętrznego API). */
sealed interface CareInfoState {
    data object Loading : CareInfoState
    data class Loaded(val info: PlantCareInfo) : CareInfoState
    data object NoSpecies : CareInfoState
    data class NotFound(val speciesName: String) : CareInfoState
    data object PremiumOnly : CareInfoState
    data class Error(val error: UiError) : CareInfoState
}