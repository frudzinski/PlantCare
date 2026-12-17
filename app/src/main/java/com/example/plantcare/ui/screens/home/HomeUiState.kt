package com.example.plantcare.ui.screens.home

import com.example.plantcare.data.model.Plant


sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val plants: List<Plant>) : HomeUiState
    data class Error(
        val message: String,
        val isNetworkError: Boolean
    ) : HomeUiState
}