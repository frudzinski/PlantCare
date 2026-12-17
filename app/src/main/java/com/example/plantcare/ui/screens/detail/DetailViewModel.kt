package com.example.plantcare.ui.screens.detail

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
import com.example.plantcare.data.local.ImageStorage
import com.example.plantcare.data.model.Plant
import com.example.plantcare.data.repository.PlantRepository
import com.example.plantcare.data.repository.SpeciesRepository
import com.example.plantcare.ui.common.toUiError
import com.example.plantcare.ui.navigation.ARG_PLANT_ID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * ViewModel ekranu szczegółów.
 * - roślina: obserwowana w bazie (podlanie i edycja widoczne od razu),
 * - dane gatunku: pobierane przy wejściu i ponownie tylko po zmianie gatunku,
 * - auto-ponawianie danych gatunku po powrocie internetu.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val plantRepository: PlantRepository,
    private val speciesRepository: SpeciesRepository,
    private val imageStorage: ImageStorage,
    connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val plantId: String = checkNotNull(savedStateHandle.get<String>(ARG_PLANT_ID)) {
        "Brak id rośliny w argumentach nawigacji"
    }

    private val retryTrigger = MutableStateFlow(0)
    private val careInfo = MutableStateFlow<CareInfoState>(CareInfoState.Loading)

    private var careInfoJob: Job? = null
    private var latestPlant: Plant? = null

    /** Roślina z bazy opakowana w Result – błąd strumienia trafi do stanu ekranu. */
    private val plantResult: Flow<Result<Plant?>> = retryTrigger.flatMapLatest {
        plantRepository.observePlant(plantId)
            .map { plant -> Result.success(plant) }
            .catch { e -> emit(Result.failure(e)) }
    }

    /** Stan ekranu = roślina + dane gatunku + stan sieci. */
    val uiState: StateFlow<DetailUiState> =
        combine(
            plantResult,
            careInfo,
            connectivityObserver.isOnline
        ) { result, care, isOnline ->
            result.fold(
                onSuccess = { plant ->
                    if (plant == null) {
                        DetailUiState.NotFound
                    } else {
                        DetailUiState.Success(
                            plant = plant,
                            careInfo = care,
                            isOffline = !isOnline
                        )
                    }
                },
                onFailure = { e ->
                    val error = e.toUiError()
                    DetailUiState.Error(message = error.message, isNetworkError = error.isConnectionProblem)
                }
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState.Loading
        )

    init {
        // Dane gatunku: przy pierwszym wczytaniu i ponownie TYLKO po zmianie gatunku.
        viewModelScope.launch {
            plantRepository.observePlant(plantId)
                .filterNotNull()
                .distinctUntilChangedBy { plant -> plant.species to plant.speciesId }
                .catch { /* błąd odczytu pokazuje już uiState */ }
                .collect { plant ->
                    latestPlant = plant
                    loadCareInfo(plant)
                }
        }

        // Automatyczne ponawianie danych gatunku po powrocie internetu.
        viewModelScope.launch {
            connectivityObserver.isOnline
                .filter { online -> online }
                .collect {
                    val care = careInfo.value
                    if (care is CareInfoState.Error && care.error.isConnectionProblem) retryCareInfo()
                }
        }
    }

    // ------------------------------------------------------------------
    //  Akcje z UI
    // ------------------------------------------------------------------

    fun loadPlant() {
        retryTrigger.update { it + 1 }
    }

    fun retryCareInfo() {
        latestPlant?.let(::loadCareInfo)
    }

    fun markAsWatered() {
        val plant = (uiState.value as? DetailUiState.Success)?.plant ?: return
        viewModelScope.launch {
            plantRepository.savePlant(plant.copy(lastWatered = LocalDate.now()))
        }
    }

    /**
     * Usuwa roślinę z bazy i jej zdjęcie z dysku.
     * onDeleted wywołujemy PO zakończeniu – inaczej zamknięcie ekranu
     * anulowałoby viewModelScope w trakcie usuwania.
     */
    fun deletePlant(onDeleted: () -> Unit) {
        val photo = (uiState.value as? DetailUiState.Success)?.plant?.imageUrl
        viewModelScope.launch {
            plantRepository.deletePlant(plantId)
            imageStorage.deleteInBackground(photo)
            onDeleted()
        }
    }

    // ------------------------------------------------------------------
    //  Dane gatunku
    // ------------------------------------------------------------------

    private fun loadCareInfo(plant: Plant) {
        careInfoJob?.cancel()
        careInfoJob = viewModelScope.launch {
            careInfo.value = CareInfoState.Loading
            careInfo.value = fetchCareInfo(plant)
        }
    }

    private suspend fun fetchCareInfo(plant: Plant): CareInfoState {
        if (plant.speciesId == null && plant.species.isBlank()) {
            return CareInfoState.NoSpecies
        }
        return try {
            val info = plant.speciesId
                ?.let { id -> speciesRepository.getSpeciesDetails(id) }
                ?: speciesRepository.findCareInfo(plant.species)

            if (info != null) CareInfoState.Loaded(info) else CareInfoState.NotFound(plant.species)
        } catch (e: CancellationException) {
            throw e
        } catch (e: DataError.PremiumOnly) {
            CareInfoState.PremiumOnly
        } catch (e: Exception) {
            CareInfoState.Error(e.toUiError())
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    plantRepository = AppContainer.plantRepository,
                    speciesRepository = AppContainer.speciesRepository,
                    imageStorage = AppContainer.imageStorage,
                    connectivityObserver = AppContainer.connectivityObserver
                )
            }
        }
    }
}