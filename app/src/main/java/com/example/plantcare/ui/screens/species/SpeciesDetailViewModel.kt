package com.example.plantcare.ui.screens.species

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.plantcare.data.AppContainer
import com.example.plantcare.data.connectivity.ConnectivityObserver
import com.example.plantcare.data.error.DataError
import com.example.plantcare.data.repository.SpeciesRepository
import com.example.plantcare.ui.common.toUiError
import com.example.plantcare.ui.navigation.ARG_SPECIES_ID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

/** ViewModel ekranu szczegółów gatunku z bazy API. */
class SpeciesDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val speciesRepository: SpeciesRepository,
    connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val speciesId: Int = checkNotNull(savedStateHandle.get<Int>(ARG_SPECIES_ID)) {
        "Brak id gatunku w argumentach nawigacji"
    }

    private val _uiState = MutableStateFlow<SpeciesDetailUiState>(SpeciesDetailUiState.Loading)
    val uiState: StateFlow<SpeciesDetailUiState> = _uiState.asStateFlow()

    init {
        load()

        viewModelScope.launch {
            connectivityObserver.isOnline
                .filter { online -> online }
                .collect {
                    val state = _uiState.value
                    if (state is SpeciesDetailUiState.Error && state.error.isConnectionProblem) load()
                }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = SpeciesDetailUiState.Loading
            _uiState.value = try {
                SpeciesDetailUiState.Loaded(speciesRepository.getSpeciesDetails(speciesId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: DataError.PremiumOnly) {
                SpeciesDetailUiState.PremiumOnly
            } catch (e: Exception) {
                SpeciesDetailUiState.Error(e.toUiError())
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SpeciesDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    speciesRepository = AppContainer.speciesRepository,
                    connectivityObserver = AppContainer.connectivityObserver
                )
            }
        }
    }
}