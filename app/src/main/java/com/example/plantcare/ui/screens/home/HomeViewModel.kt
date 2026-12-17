package com.example.plantcare.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcare.data.AppContainer
import com.example.plantcare.data.model.Plant
import com.example.plantcare.data.repository.PlantRepository
import com.example.plantcare.ui.common.toUiError
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel ekranu głównego.
 * Obserwuje rośliny w bazie – lista odświeża się sama po każdej zmianie
 * (dodanie, edycja, podlanie, zmiana konta).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: PlantRepository = AppContainer.plantRepository,
) : ViewModel() {

    // Każda zmiana wartości restartuje obserwację (przycisk "Spróbuj ponownie").
    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = retryTrigger
        .flatMapLatest {
            repository.observePlants()
                .map<List<Plant>, HomeUiState> { plants -> HomeUiState.Success(plants) }
                .catch { e ->
                    val error = e.toUiError()
                    emit(HomeUiState.Error(message = error.message, isNetworkError = error.isConnectionProblem))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading
        )

    /** "Spróbuj ponownie" po błędzie – ponowne podłączenie do bazy. */
    fun retry() {
        retryTrigger.update { it + 1 }
    }

    /** Dodaje przykładowe rośliny – lista zaktualizuje się sama (Flow z Room). */
    fun addSamplePlants() {
        viewModelScope.launch {
            repository.addSamplePlants()
        }
    }
}