package com.example.plantcare.ui.screens.profile

import com.example.plantcare.data.session.AppUser

data class ProfileUiState(
    val user: AppUser? = null,
    val plantsCount: Int = 0,
    val needsWateringCount: Int = 0,
    val localPlantsCount: Int = 0,      // rośliny "local" do przeniesienia
    val isOnline: Boolean = true,
    val isImporting: Boolean = false,
    val message: String? = null         // jednorazowy komunikat (Snackbar)
)