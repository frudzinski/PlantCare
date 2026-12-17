package com.example.plantcare.ui.screens.form

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.plantcare.data.AppContainer
import com.example.plantcare.data.local.ImageStorage
import com.example.plantcare.data.model.LightRequirement
import com.example.plantcare.data.model.Plant
import com.example.plantcare.data.model.SpeciesSummary
import com.example.plantcare.data.remote.mapper.toLightRequirement
import com.example.plantcare.data.repository.PlantRepository
import com.example.plantcare.data.repository.SpeciesRepository
import com.example.plantcare.ui.common.toUiError
import com.example.plantcare.ui.navigation.ARG_PLANT_ID
import com.example.plantcare.ui.navigation.ARG_SPECIES_ID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

/**
 * ViewModel formularza.
 * - plantId != null   → edycja,
 * - speciesId != null → nowa roślina uzupełniona danymi gatunku z bazy,
 * - oba null          → pusty formularz.
 */
class AddEditViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: PlantRepository,
    private val speciesRepository: SpeciesRepository,
    private val imageStorage: ImageStorage
) : ViewModel() {

    private val plantId: String? = savedStateHandle.get<String>(ARG_PLANT_ID)

    // -1 (wartość domyślna z nawigacji) oznacza "brak gatunku".
    private val initialSpeciesId: Int? =
        savedStateHandle.get<Int>(ARG_SPECIES_ID)?.takeIf { it > 0 }

    private var originalPlant: Plant? = null
    private var speciesJob: Job? = null
    /** Zdjęcia zrobione lub zaimportowane w tym formularzu – nieużyte zostaną usunięte. */
    private val sessionPhotos = mutableSetOf<String>()
    private var savedSuccessfully = false

    var uiState by mutableStateOf(AddEditUiState(isEditMode = plantId != null))
        private set

    init {
        when {
            plantId != null -> loadPlant()
            initialSpeciesId != null -> applySpecies(initialSpeciesId)
        }
    }

    // ------------------------------------------------------------------
    //  Wczytywanie (tryb edycji)
    // ------------------------------------------------------------------

    fun loadPlant() {
        val id = plantId ?: return
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, loadError = null)
            uiState = try {
                val plant = repository.getPlantById(id)
                if (plant == null) {
                    uiState.copy(
                        isLoading = false,
                        loadError = "Nie znaleziono rośliny do edycji.",
                        isNetworkError = false
                    )
                } else {
                    originalPlant = plant
                    uiState.copy(
                        isLoading = false,
                        name = plant.name,
                        species = plant.species,
                        location = plant.location,
                        wateringIntervalDays = plant.wateringIntervalDays,
                        lightRequirement = plant.lightRequirement,
                        notes = plant.notes,
                        imageUri = plant.imageUrl,
                        linkedSpecies = plant.speciesId?.let { speciesId ->
                            LinkedSpecies(id = speciesId, commonName = null, scientificName = plant.species)
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val error = e.toUiError()
                uiState.copy(
                    isLoading = false,
                    loadError = error.message,
                    isNetworkError = error.isConnectionProblem
                )
            }
        }
    }

    // ------------------------------------------------------------------
    //  Zmiany pól
    // ------------------------------------------------------------------

    fun onNameChange(value: String) {
        uiState = uiState.copy(name = value, nameError = null)
    }

    /**
     * Ręczna zmiana nazwy gatunku na inną niż w bazie zrywa powiązanie –
     * inaczej zapisane speciesId wskazywałoby na zupełnie inną roślinę.
     */
    fun onSpeciesChange(value: String) {
        val linked = uiState.linkedSpecies
        val breaksLink = linked != null &&
                !value.trim().equals(linked.scientificName, ignoreCase = true)

        uiState = if (breaksLink) {
            speciesJob?.cancel()
            uiState.copy(
                species = value,
                linkedSpecies = null,
                isApplyingSpecies = false,
                speciesNote = "Usunięto powiązanie z bazą – nazwa gatunku została zmieniona.",
                speciesNoteIsError = false
            )
        } else {
            uiState.copy(species = value)
        }
    }

    fun onLocationChange(value: String) {
        uiState = uiState.copy(location = value, locationError = null)
    }

    fun onWateringIntervalChange(days: Int) {
        uiState = uiState.copy(wateringIntervalDays = days)
    }

    fun onLightRequirementChange(light: LightRequirement) {
        uiState = uiState.copy(lightRequirement = light)
    }

    fun onNotesChange(value: String) {
        uiState = uiState.copy(notes = value)
    }

    /** PLACEHOLDER: w etapie z aparatem tu trafi URI zdjęcia. */
    // ------------------------------------------------------------------
    //  Zdjęcie rośliny
    // ------------------------------------------------------------------

    /** Zdjęcie gotowe w katalogu aplikacji (z aparatu lub po imporcie z galerii). */
    fun onPhotoSelected(uri: String) {
        sessionPhotos += uri
        uiState = uiState.copy(imageUri = uri, isProcessingPhoto = false, photoError = null)
    }

    /** Zdjęcie wybrane w galerii – kopiujemy je do katalogu aplikacji. */
    fun onGalleryImagePicked(source: Uri) {
        viewModelScope.launch {
            uiState = uiState.copy(isProcessingPhoto = true, photoError = null)
            try {
                onPhotoSelected(imageStorage.importFromUri(source))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isProcessingPhoto = false,
                    photoError = "Nie udało się wczytać zdjęcia z galerii."
                )
            }
        }
    }

    fun onRemovePhoto() {
        uiState = uiState.copy(imageUri = null, photoError = null)
    }

    // ------------------------------------------------------------------
    //  Powiązanie z bazą gatunków
    // ------------------------------------------------------------------

    /** Użytkownik wybrał gatunek w panelu wyszukiwania. */
    fun onSpeciesSelected(species: SpeciesSummary) {
        // Od razu pokazujemy wybór – nazwy mamy już z listy wyników.
        uiState = uiState.copy(
            linkedSpecies = LinkedSpecies(
                id = species.id,
                commonName = species.commonName,
                scientificName = species.scientificName
            ),
            species = species.scientificName,
            name = uiState.name.ifBlank { species.commonName },
            nameError = null
        )
        // Zalecenia pielęgnacji (podlewanie, światło) są tylko w szczegółach – pobieramy je.
        applySpecies(species.id)
    }

    fun onUnlinkSpecies() {
        speciesJob?.cancel()
        uiState = uiState.copy(
            linkedSpecies = null,
            isApplyingSpecies = false,
            speciesNote = null,
            speciesNoteIsError = false
        )
    }

    /** Pobiera szczegóły gatunku i uzupełnia formularz zaleceniami z bazy. */
    private fun applySpecies(speciesId: Int) {
        speciesJob?.cancel()
        speciesJob = viewModelScope.launch {
            uiState = uiState.copy(isApplyingSpecies = true, speciesNote = null, speciesNoteIsError = false)
            uiState = try {
                val info = speciesRepository.getSpeciesDetails(speciesId)
                val suggestedDays = info.watering?.suggestedIntervalDays
                val suggestedLight = info.sunlight.toLightRequirement()

                val applied = listOfNotNull(
                    suggestedDays?.let { "podlewanie" },
                    suggestedLight?.let { "stanowisko" }
                )

                uiState.copy(
                    isApplyingSpecies = false,
                    linkedSpecies = LinkedSpecies(
                        id = speciesId,
                        commonName = info.commonName,
                        scientificName = info.scientificName
                    ),
                    species = info.scientificName,
                    name = uiState.name.ifBlank { info.commonName ?: info.scientificName },
                    nameError = null,
                    wateringIntervalDays = suggestedDays ?: uiState.wateringIntervalDays,
                    lightRequirement = suggestedLight ?: uiState.lightRequirement,
                    speciesNote = if (applied.isEmpty()) {
                        "Baza nie zawiera zaleceń pielęgnacji dla tego gatunku – ustaw je ręcznie."
                    } else {
                        "Uzupełniono ${applied.joinToString(" i ")} na podstawie bazy gatunków. Możesz je zmienić."
                    },
                    speciesNoteIsError = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState.copy(
                    isApplyingSpecies = false,
                    speciesNote = "Nie udało się pobrać zaleceń z bazy. ${e.toUiError().message}",
                    speciesNoteIsError = true
                )
            }
        }
    }

    // ------------------------------------------------------------------
    //  Zapis
    // ------------------------------------------------------------------

    fun save() {
        if (uiState.isSaving) return
        if (!validate()) return

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, saveError = null)
            uiState = try {
                val plant = buildPlant()
                repository.savePlant(plant)
                cleanUpPhotos(keep = plant.imageUrl)
                savedSuccessfully = true
                uiState.copy(isSaving = false, isSaved = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState.copy(isSaving = false, saveError = "Nie udało się zapisać rośliny. Spróbuj ponownie.")
            }
        }
    }

    private fun validate(): Boolean {
        val name = uiState.name.trim()
        val nameError = when {
            name.isEmpty() -> "Podaj nazwę rośliny"
            name.length < 2 -> "Nazwa musi mieć co najmniej 2 znaki"
            else -> null
        }
        val locationError =
            if (uiState.location.isBlank()) "Podaj miejsce, w którym stoi roślina" else null

        uiState = uiState.copy(nameError = nameError, locationError = locationError)
        return nameError == null && locationError == null
    }

    private fun buildPlant(): Plant {
        val base = originalPlant
        return Plant(
            id = base?.id ?: UUID.randomUUID().toString(),
            name = uiState.name.trim(),
            species = uiState.species.trim(),
            location = uiState.location.trim(),
            wateringIntervalDays = uiState.wateringIntervalDays,
            lastWatered = base?.lastWatered ?: LocalDate.now(),
            lightRequirement = uiState.lightRequirement,
            notes = uiState.notes.trim(),
            imageUrl = uiState.imageUri,
            speciesId = uiState.linkedSpecies?.id
        )
    }

    private fun cleanUpPhotos(keep: String?) {
        val toDelete = sessionPhotos.filter { it != keep }.toMutableList()
        originalPlant?.imageUrl
            ?.takeIf { it != keep }
            ?.let { toDelete += it }

        toDelete.forEach(imageStorage::deleteInBackground)
        sessionPhotos.clear()
    }

    /** Formularz zamknięty bez zapisu → zdjęcia z tej sesji są niepotrzebne. */
    override fun onCleared() {
        if (!savedSuccessfully) {
            sessionPhotos.forEach(imageStorage::deleteInBackground)
        }
        super.onCleared()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AddEditViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = AppContainer.plantRepository,
                    speciesRepository = AppContainer.speciesRepository,
                    imageStorage = AppContainer.imageStorage
                )
            }
        }
    }
}