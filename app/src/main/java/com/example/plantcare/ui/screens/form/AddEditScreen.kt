package com.example.plantcare.ui.screens.form

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcare.data.model.LightRequirement
import com.example.plantcare.ui.components.ErrorState
import com.example.plantcare.ui.components.LoadingState
import com.example.plantcare.ui.components.PlantThumbnail
import com.example.plantcare.ui.components.SectionHeader
import com.example.plantcare.ui.screens.search.MIN_SPECIES_QUERY_LENGTH
import com.example.plantcare.ui.screens.search.SpeciesSearchViewModel
import com.example.plantcare.ui.theme.PlantCareTheme
import kotlin.math.roundToInt

/** Szybkie podpowiedzi miejsc – kliknięcie wpisuje wartość do pola "Miejsce". */
private val locationSuggestions = listOf("Salon", "Sypialnia", "Kuchnia", "Łazienka", "Biuro", "Balkon")

// =====================================================================
//  Wersja stanowa
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onTakePhotoClick: () -> Unit,
    returnedPhotoUri: String? = null,
    onReturnedPhotoConsumed: () -> Unit = {},
    viewModel: AddEditViewModel = viewModel(factory = AddEditViewModel.Factory),
    speciesSearchViewModel: SpeciesSearchViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    var showSpeciesPicker by rememberSaveable { mutableStateOf(false) }

    // Systemowy wybór zdjęcia (Photo Picker) – nie wymaga uprawnień.
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(viewModel::onGalleryImagePicked)   // null = użytkownik anulował
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    LaunchedEffect(returnedPhotoUri) {
        returnedPhotoUri?.let { uri ->
            viewModel.onPhotoSelected(uri)
            onReturnedPhotoConsumed()
        }
    }

    AddEditContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::loadPlant,
        onNameChange = viewModel::onNameChange,
        onSpeciesChange = viewModel::onSpeciesChange,
        onLocationChange = viewModel::onLocationChange,
        onWateringIntervalChange = viewModel::onWateringIntervalChange,
        onLightRequirementChange = viewModel::onLightRequirementChange,
        onNotesChange = viewModel::onNotesChange,
        onSaveClick = viewModel::save,
        onPickSpeciesClick = {
            val typed = uiState.species.trim()
            if (speciesSearchViewModel.uiState.query.isBlank() &&
                typed.length >= MIN_SPECIES_QUERY_LENGTH
            ) {
                speciesSearchViewModel.searchFor(typed)
            }
            showSpeciesPicker = true
        },
        onUnlinkSpecies = viewModel::onUnlinkSpecies,
        onTakePhotoClick = onTakePhotoClick,
        onPickFromGalleryClick = {
            galleryLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onRemovePhotoClick = viewModel::onRemovePhoto
    )

    if (showSpeciesPicker) {
        SpeciesPickerSheet(
            uiState = speciesSearchViewModel.uiState,
            onQueryChange = speciesSearchViewModel::onQueryChange,
            onClearQuery = speciesSearchViewModel::onClearQuery,
            onRetry = speciesSearchViewModel::retry,
            onLoadMore = speciesSearchViewModel::loadMore,
            onSpeciesSelected = { species ->
                viewModel.onSpeciesSelected(species)
                showSpeciesPicker = false
            },
            onDismiss = { showSpeciesPicker = false }
        )
    }
}

// =====================================================================
//  Wersja bezstanowa
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditContent(
    uiState: AddEditUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onNameChange: (String) -> Unit,
    onSpeciesChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onWateringIntervalChange: (Int) -> Unit,
    onLightRequirementChange: (LightRequirement) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onPickSpeciesClick: () -> Unit,
    onUnlinkSpecies: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onPickFromGalleryClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditMode) "Edytuj roślinę" else "Nowa roślina") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.Close, contentDescription = "Anuluj")
                    }
                }
            )
        },
    ) { padding ->
        val contentModifier = Modifier.padding(padding)

        when {
            uiState.isLoading -> LoadingState(
                modifier = contentModifier,
                message = "Wczytywanie rośliny…"
            )

            uiState.loadError != null -> ErrorState(
                message = uiState.loadError,
                onRetry = onRetry,
                isNetworkError = uiState.isNetworkError,
                modifier = contentModifier
            )

            else -> PlantForm(
                uiState = uiState,
                onNameChange = onNameChange,
                onSpeciesChange = onSpeciesChange,
                onLocationChange = onLocationChange,
                onWateringIntervalChange = onWateringIntervalChange,
                onLightRequirementChange = onLightRequirementChange,
                onNotesChange = onNotesChange,
                onCameraClick = onTakePhotoClick,
                onGalleryClick = onPickFromGalleryClick,
                onRemovePhotoClick = onRemovePhotoClick,
                onSaveClick = onSaveClick,
                onPickSpeciesClick = onPickSpeciesClick,
                onUnlinkSpecies = onUnlinkSpecies,
                modifier = contentModifier
            )
        }
    }
}

// =====================================================================
//  Formularz
// =====================================================================

@Composable
private fun PlantForm(
    uiState: AddEditUiState,
    onNameChange: (String) -> Unit,
    onSpeciesChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onWateringIntervalChange: (Int) -> Unit,
    onLightRequirementChange: (LightRequirement) -> Unit,
    onNotesChange: (String) -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
    onSaveClick: () -> Unit,
    onPickSpeciesClick: () -> Unit,
    onUnlinkSpecies: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textKeyboard = KeyboardOptions(
        capitalization = KeyboardCapitalization.Sentences,
        imeAction = ImeAction.Next
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PhotoPicker(
            name = uiState.name,
            imageUri = uiState.imageUri,
            isProcessing = uiState.isProcessingPhoto,
            error = uiState.photoError,
            onCameraClick = onCameraClick,
            onGalleryClick = onGalleryClick,
            onRemoveClick = onRemovePhotoClick
        )

        // ---------- Podstawowe informacje ----------
        SectionHeader("Podstawowe informacje")

        SpeciesLinkSection(
            linkedSpecies = uiState.linkedSpecies,
            isApplying = uiState.isApplyingSpecies,
            note = uiState.speciesNote,
            noteIsError = uiState.speciesNoteIsError,
            onPickClick = onPickSpeciesClick,
            onUnlinkClick = onUnlinkSpecies
        )

        OutlinedTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = { Text("Nazwa *") },
            leadingIcon = { Icon(Icons.Outlined.Eco, contentDescription = null) },
            isError = uiState.nameError != null,
            supportingText = { Text(uiState.nameError ?: "Np. Monstera, Fikus") },
            singleLine = true,
            keyboardOptions = textKeyboard,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.species,
            onValueChange = onSpeciesChange,
            label = { Text("Gatunek (opcjonalnie)") },
            supportingText = { Text("Nazwa łacińska – posłuży do pobrania danych z API") },
            singleLine = true,
            keyboardOptions = textKeyboard,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.location,
            onValueChange = onLocationChange,
            label = { Text("Miejsce *") },
            leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
            isError = uiState.locationError != null,
            supportingText = { Text(uiState.locationError ?: "Wpisz lub wybierz poniżej") },
            singleLine = true,
            keyboardOptions = textKeyboard,
            modifier = Modifier.fillMaxWidth()
        )

        LocationSuggestions(
            selected = uiState.location,
            onSelect = onLocationChange
        )

        // ---------- Pielęgnacja ----------
        SectionHeader("Pielęgnacja")

        WateringIntervalSlider(
            days = uiState.wateringIntervalDays,
            onDaysChange = onWateringIntervalChange
        )

        LightRequirementSelector(
            selected = uiState.lightRequirement,
            onSelect = onLightRequirementChange
        )

        // ---------- Notatki ----------
        SectionHeader("Notatki")

        OutlinedTextField(
            value = uiState.notes,
            onValueChange = onNotesChange,
            label = { Text("Notatki") },
            placeholder = { Text("Np. przecierać liście, nawozić wiosną…") },
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "* pole wymagane",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        uiState.saveError?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        // ---------- Zapis ----------
        Button(
            onClick = onSaveClick,
            enabled = !uiState.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text(if (uiState.isEditMode) "Zapisz zmiany" else "Dodaj roślinę")
            }
        }
    }
}

/** Miejsce na zdjęcie – PLACEHOLDER pod aparat/galerię. */
/** Zdjęcie rośliny: podgląd + aparat / galeria / usunięcie. */
@Composable
private fun PhotoPicker(
    name: String,
    imageUri: String?,
    isProcessing: Boolean,
    error: String?,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (imageUri != null) {
                    PlantThumbnail(
                        name = name.ifBlank { "Roślina" },
                        imageUrl = imageUri,
                        size = 160.dp,
                        cornerRadius = 24.dp
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddAPhoto,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
                if (isProcessing) {
                    CircularProgressIndicator()
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = if (imageUri == null) "Dodaj zdjęcie rośliny" else "Zdjęcie rośliny",
                style = MaterialTheme.typography.titleSmall
            )

            error?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onCameraClick, enabled = !isProcessing) {
                    Icon(
                        imageVector = Icons.Filled.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Aparat")
                }
                OutlinedButton(onClick = onGalleryClick, enabled = !isProcessing) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Galeria")
                }
            }

            if (imageUri != null) {
                TextButton(onClick = onRemoveClick, enabled = !isProcessing) {
                    Text("Usuń zdjęcie")
                }
            }
        }
    }
}

/** Powiązanie z bazą gatunków: przycisk wyboru albo karta wybranego gatunku. */
@Composable
private fun SpeciesLinkSection(
    linkedSpecies: LinkedSpecies?,
    isApplying: Boolean,
    note: String?,
    noteIsError: Boolean,
    onPickClick: () -> Unit,
    onUnlinkClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (linkedSpecies == null) {
            OutlinedCard(
                onClick = onPickClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TravelExplore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Wybierz gatunek z bazy", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Uzupełnimy nazwę gatunku, podlewanie i stanowisko.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Outlined.Link, contentDescription = null)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Powiązano z bazą gatunków", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = linkedSpecies.commonName ?: linkedSpecies.scientificName,
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (linkedSpecies.commonName != null && linkedSpecies.scientificName.isNotBlank()) {
                            Text(
                                text = linkedSpecies.scientificName,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }
                    if (isApplying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    TextButton(onClick = onPickClick) { Text("Zmień") }
                    IconButton(onClick = onUnlinkClick) {
                        Icon(Icons.Filled.Close, contentDescription = "Usuń powiązanie z bazą")
                    }
                }
            }
        }

        note?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = if (noteIsError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Poziomo przewijane chipy z podpowiedziami miejsc. */
@Composable
private fun LocationSuggestions(
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        locationSuggestions.forEach { suggestion ->
            FilterChip(
                selected = selected.trim().equals(suggestion, ignoreCase = true),
                onClick = { onSelect(suggestion) },
                label = { Text(suggestion) }
            )
        }
    }
}

/** Suwak częstotliwości podlewania: 1–30 dni. */
@Composable
private fun WateringIntervalSlider(
    days: Int,
    onDaysChange: (Int) -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Podlewanie",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (days == 1) "Codziennie" else "Co $days dni",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = days.toFloat(),
            onValueChange = { onDaysChange(it.roundToInt()) },
            valueRange = 1f..30f,
            steps = 28   // 30 możliwych wartości → 28 punktów pośrednich
        )
    }
}

/** Wybór stanowiska – grupa przycisków radiowych. */
@Composable
private fun LightRequirementSelector(
    selected: LightRequirement,
    onSelect: (LightRequirement) -> Unit
) {
    Column(modifier = Modifier.selectableGroup()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.WbSunny,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Text(text = "Stanowisko", style = MaterialTheme.typography.bodyLarge)
        }

        LightRequirement.entries.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .selectable(
                        selected = option == selected,
                        onClick = { onSelect(option) },
                        role = Role.RadioButton
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = option == selected,
                    onClick = null   // kliknięcie obsługuje cały wiersz
                )
                Spacer(Modifier.width(12.dp))
                Text(text = option.label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

// =====================================================================
//  Podglądy
// =====================================================================

@Preview(showBackground = true, heightDp = 1300)
@Composable
private fun AddPlantPreview() {
    PlantCareTheme {
        AddEditContent(
            uiState = AddEditUiState(),
            onBack = {}, onRetry = {}, onNameChange = {}, onSpeciesChange = {},
            onLocationChange = {}, onWateringIntervalChange = {},
            onLightRequirementChange = {}, onNotesChange = {}, onSaveClick = {},
            onTakePhotoClick = {}, onPickFromGalleryClick = {}, onRemovePhotoClick = {},
            onPickSpeciesClick = {}, onUnlinkSpecies = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 1300)
@Composable
private fun EditPlantWithSpeciesPreview() {
    PlantCareTheme {
        AddEditContent(
            uiState = AddEditUiState(
                isEditMode = true,
                name = "Fikus w biurze",
                species = "Ficus elastica",
                location = "",
                wateringIntervalDays = 7,
                lightRequirement = LightRequirement.MEDIUM,
                linkedSpecies = LinkedSpecies(
                    id = 9003,
                    commonName = "Rubber plant",
                    scientificName = "Ficus elastica"
                ),
                speciesNote = "Uzupełniono podlewanie i stanowisko na podstawie bazy gatunków. Możesz je zmienić.",
                locationError = "Podaj miejsce, w którym stoi roślina"
            ),
            onBack = {}, onRetry = {}, onNameChange = {}, onSpeciesChange = {},
            onLocationChange = {}, onWateringIntervalChange = {},
            onLightRequirementChange = {}, onNotesChange = {}, onSaveClick = {},
            onTakePhotoClick = {}, onPickFromGalleryClick = {}, onRemovePhotoClick = {},
            onPickSpeciesClick = {}, onUnlinkSpecies = {}
        )
    }
}