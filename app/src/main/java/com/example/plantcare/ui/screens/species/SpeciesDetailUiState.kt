package com.example.plantcare.ui.screens.species

import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.ui.common.UiError

sealed interface SpeciesDetailUiState {
    data object Loading : SpeciesDetailUiState
    data class Loaded(val info: PlantCareInfo) : SpeciesDetailUiState
    data object PremiumOnly : SpeciesDetailUiState
    data class Error(val error: UiError) : SpeciesDetailUiState
}