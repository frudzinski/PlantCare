package com.example.plantcare.ui.screens.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcare.data.AppContainer
import com.example.plantcare.data.connectivity.ConnectivityObserver
import com.example.plantcare.data.repository.SpeciesRepository
import com.example.plantcare.ui.common.toUiError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

/** Minimalna długość frazy wyszukiwania w bazie API. */
const val MIN_SPECIES_QUERY_LENGTH = 3

/**
 * ViewModel zakładki "Baza gatunków".
 * Wyszukiwanie z debounce, stronicowanie na żądanie, auto-ponawianie po powrocie sieci.
 */
class SpeciesSearchViewModel(
    private val speciesRepository: SpeciesRepository = AppContainer.speciesRepository,
    connectivityObserver: ConnectivityObserver = AppContainer.connectivityObserver
) : ViewModel() {

    var uiState by mutableStateOf(SpeciesSearchUiState())
        private set

    private var searchJob: Job? = null
    private var loadMoreJob: Job? = null

    init {
        viewModelScope.launch {
            connectivityObserver.isOnline
                .filter { online -> online }
                .collect { retryAfterReconnect() }
        }
    }

    // ------------------------------------------------------------------
    //  Zdarzenia z UI
    // ------------------------------------------------------------------

    fun onQueryChange(query: String) {
        uiState = uiState.copy(query = query)
        search(debounce = true)
    }

    fun onClearQuery() {
        searchJob?.cancel()
        loadMoreJob?.cancel()
        uiState = SpeciesSearchUiState()
    }

    /** Wyszukanie od razu, bez debounce – np. ze skrótu w zakładce "Moje rośliny". */
    fun searchFor(query: String) {
        uiState = uiState.copy(query = query)
        search(debounce = false)
    }

    fun retry() = search(debounce = false)

    /** Doczytanie kolejnej strony wyników. */
    fun loadMore() {
        val state = uiState
        if (!state.hasMore || state.isLoadingMore || state.status != SpeciesSearchStatus.Loaded) return

        loadMoreJob?.cancel()
        loadMoreJob = viewModelScope.launch {
            uiState = uiState.copy(isLoadingMore = true, loadMoreError = null)
            uiState = try {
                val page = speciesRepository.searchSpecies(state.query.trim(), state.currentPage + 1)
                uiState.copy(
                    items = (uiState.items + page.items).distinctBy { it.id },
                    currentPage = page.currentPage,
                    hasMore = page.hasMore,
                    isLoadingMore = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState.copy(isLoadingMore = false, loadMoreError = e.toUiError())
            }
        }
    }

    // ------------------------------------------------------------------
    //  Wyszukiwanie
    // ------------------------------------------------------------------

    private fun search(debounce: Boolean) {
        searchJob?.cancel()
        loadMoreJob?.cancel()

        val query = uiState.query.trim()
        if (query.length < MIN_SPECIES_QUERY_LENGTH) {
            uiState = uiState.copy(
                status = SpeciesSearchStatus.Idle,
                items = emptyList(),
                total = 0,
                currentPage = 0,
                hasMore = false,
                isLoadingMore = false,
                loadMoreError = null
            )
            return
        }

        searchJob = viewModelScope.launch {
            if (debounce) delay(DEBOUNCE_MS)

            uiState = uiState.copy(
                status = SpeciesSearchStatus.Loading,
                isLoadingMore = false,
                loadMoreError = null
            )
            uiState = try {
                val page = speciesRepository.searchSpecies(query, page = 1)
                uiState.copy(
                    status = SpeciesSearchStatus.Loaded,
                    items = page.items,
                    total = page.total,
                    currentPage = page.currentPage,
                    hasMore = page.hasMore
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState.copy(
                    status = SpeciesSearchStatus.Error(e.toUiError()),
                    items = emptyList()
                )
            }
        }
    }

    private fun retryAfterReconnect() {
        val state = uiState
        val status = state.status
        when {
            status is SpeciesSearchStatus.Error && status.error.isConnectionProblem -> search(debounce = false)
            state.loadMoreError?.isConnectionProblem == true -> loadMore()
        }
    }

    private companion object {
        /** Dłuższy niż w "Moich roślinach" – każde zapytanie zużywa limit API. */
        const val DEBOUNCE_MS = 500L
    }
}