package com.example.plantcare.ui.screens.form

import com.example.plantcare.data.model.LightRequirement

/** Gatunek z bazy, z którym powiązano roślinę. */
data class LinkedSpecies(
    val id: Int,
    val commonName: String?,      // null, gdy edytujemy roślinę i znamy tylko id
    val scientificName: String
)

/**
 * Stan formularza dodawania/edycji rośliny.
 */
data class AddEditUiState(
    // --- tryb i stany techniczne ---
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val loadError: String? = null,
    val isNetworkError: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: String? = null,
    val isSaved: Boolean = false,

    // --- pola formularza ---
    val name: String = "",
    val species: String = "",
    val location: String = "",
    val wateringIntervalDays: Int = 7,
    val lightRequirement: LightRequirement = LightRequirement.MEDIUM,
    val notes: String = "",
    val imageUri: String? = null,
    val isProcessingPhoto: Boolean = false,    // trwa kopiowanie zdjęcia z galerii
    val photoError: String? = null,

    // --- powiązanie z bazą gatunków (Etap 2) ---
    val linkedSpecies: LinkedSpecies? = null,
    val isApplyingSpecies: Boolean = false,    // trwa pobieranie zaleceń z bazy
    val speciesNote: String? = null,           // informacja lub błąd pod kartą gatunku
    val speciesNoteIsError: Boolean = false,

    // --- błędy walidacji ---
    val nameError: String? = null,
    val locationError: String? = null
)