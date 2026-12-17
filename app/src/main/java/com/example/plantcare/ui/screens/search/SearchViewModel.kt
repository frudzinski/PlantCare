package com.example.plantcare.ui.screens.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcare.data.AppContainer
import com.example.plantcare.data.model.LightRequirement
import com.example.plantcare.data.model.Plant
import com.example.plantcare.data.repository.PlantRepository
import com.example.plantcare.ui.common.toUiError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * ViewModel zakładki "Moje rośliny".
 * Obserwuje rośliny w bazie i filtruje je w pamięci – wyniki odświeżają się
 * natychmiast po wpisaniu znaku i po każdej zmianie w bazie.
 */
class SearchViewModel(
    private val repository: PlantRepository = AppContainer.plantRepository
) : ViewModel() {

    var uiState by mutableStateOf(SearchUiState())
        private set

    /** Wszystkie rośliny użytkownika (ostatnia wersja z bazy); null = jeszcze nie wczytano. */
    private var allPlants: List<Plant>? = null
    private var observeJob: Job? = null

    init {
        observePlants()
    }

    // ------------------------------------------------------------------
    //  Zdarzenia z UI
    // ------------------------------------------------------------------

    fun onQueryChange(query: String) {
        uiState = uiState.copy(query = query)
        applyFilters()
    }

    fun onClearQuery() {
        uiState = uiState.copy(query = "")
        applyFilters()
    }

    fun onLightFilterClick(light: LightRequirement) {
        val newFilter = if (uiState.lightFilter == light) null else light
        uiState = uiState.copy(lightFilter = newFilter)
        applyFilters()
    }

    fun onNeedsWateringClick() {
        uiState = uiState.copy(onlyNeedsWatering = !uiState.onlyNeedsWatering)
        applyFilters()
    }

    fun onClearFilters() {
        uiState = uiState.copy(lightFilter = null, onlyNeedsWatering = false)
        applyFilters()
    }

    fun retry() {
        uiState = uiState.copy(errorMessage = null, results = null)
        observePlants()
    }

    // ------------------------------------------------------------------
    //  Obserwacja bazy i filtrowanie
    // ------------------------------------------------------------------

    private fun observePlants() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            repository.observePlants()
                .catch { e ->
                    val error = e.toUiError()
                    uiState = uiState.copy(errorMessage = error.message, isNetworkError = error.isConnectionProblem)
                }
                .collect { plants ->
                    allPlants = plants
                    applyFilters()
                }
        }
    }

    /** Filtrowanie w pamięci – kilkadziesiąt roślin to ułamek milisekundy. */
    private fun applyFilters() {
        val plants = allPlants ?: return
        val state = uiState
        val q = state.query.trim()

        val results = plants
            .filter { plant ->
                q.isEmpty() ||
                        plant.name.contains(q, ignoreCase = true) ||
                        plant.species.contains(q, ignoreCase = true) ||
                        plant.location.contains(q, ignoreCase = true)
            }
            .filter { state.lightFilter == null || it.lightRequirement == state.lightFilter }
            .filter { !state.onlyNeedsWatering || it.needsWatering }

        uiState = state.copy(results = results, isSearching = false, errorMessage = null)
    }
}