package com.example.plantcare.ui.screens.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcare.data.mock.MockPlants
import com.example.plantcare.data.model.Plant
import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.WateringLevel
import com.example.plantcare.ui.common.UiError
import com.example.plantcare.ui.components.EmptyState
import com.example.plantcare.ui.components.ErrorState
import com.example.plantcare.ui.components.LoadingState
import com.example.plantcare.ui.components.PhotoViewerDialog
import com.example.plantcare.ui.components.PlantThumbnail
import com.example.plantcare.ui.components.SectionHeader
import com.example.plantcare.ui.components.SpeciesInfoContent
import com.example.plantcare.ui.components.WateringBadge
import com.example.plantcare.ui.theme.PlantCareTheme
import kotlin.math.roundToInt

// =====================================================================
//  Wersja stanowa
// =====================================================================

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = DetailViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DetailContent(
        uiState = uiState,
        onBack = onBack,
        onEditClick = onEditClick,
        onRetry = viewModel::loadPlant,
        onRetryCareInfo = viewModel::retryCareInfo,
        onDeleteConfirmed = { viewModel.deletePlant(onDeleted = onBack) },
        onWaterClick = viewModel::markAsWatered
    )
}

// =====================================================================
//  Wersja bezstanowa
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailContent(
    uiState: DetailUiState,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    onRetry: () -> Unit,
    onRetryCareInfo: () -> Unit,
    onWaterClick: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = (uiState as? DetailUiState.Success)?.plant?.name ?: "Szczegóły",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz")
                    }
                },
                actions = {
                    if (uiState is DetailUiState.Success) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Usuń roślinę")
                        }
                        IconButton(onClick = onEditClick) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edytuj roślinę")
                        }
                    }
                }
            )
        }
    ) { padding ->
        val contentModifier = Modifier.padding(padding)

        when (uiState) {
            DetailUiState.Loading -> LoadingState(
                modifier = contentModifier,
                message = "Ładowanie szczegółów…"
            )

            DetailUiState.NotFound -> EmptyState(
                icon = Icons.Outlined.SearchOff,
                title = "Nie znaleziono rośliny",
                message = "Ta roślina mogła zostać usunięta.",
                modifier = contentModifier,
                action = { Button(onClick = onBack) { Text("Wróć") } }
            )

            is DetailUiState.Error -> ErrorState(
                message = uiState.message,
                onRetry = onRetry,
                isNetworkError = uiState.isNetworkError,
                modifier = contentModifier
            )

            is DetailUiState.Success -> PlantDetails(
                state = uiState,
                onWaterClick = onWaterClick,
                onRetryCareInfo = onRetryCareInfo,
                modifier = contentModifier
            )
        }
    }
    if (showDeleteDialog && uiState is DetailUiState.Success) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
            title = { Text("Usunąć roślinę?") },
            text = {
                Text("Roślina „${uiState.plant.name}” zostanie trwale usunięta. Tej operacji nie można cofnąć.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirmed()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Usuń") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Anuluj") }
            }
        )
    }
}

// =====================================================================
//  Sekcje ekranu
// =====================================================================

@Composable
private fun PlantDetails(
    state: DetailUiState.Success,
    onWaterClick: () -> Unit,
    onRetryCareInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PlantHeader(plant = state.plant)

        SectionHeader("Pielęgnacja")
        CareCard(plant = state.plant, onWaterClick = onWaterClick)
        if (state.plant.notes.isNotBlank()) {
            NotesCard(notes = state.plant.notes)
        }

        SectionHeader("Informacje o gatunku")
        CareInfoSection(
            state = state.careInfo,
            plantSpecies = state.plant.species,
            isOffline = state.isOffline,
            onRetry = onRetryCareInfo
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PlantHeader(plant: Plant) {
    var showPhoto by rememberSaveable { mutableStateOf(false) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        PlantThumbnail(
            name = plant.name,
            imageUrl = plant.imageUrl,
            size = 112.dp,
            cornerRadius = 24.dp,
            // Zdjęcie można powiększyć dotknięciem.
            modifier = if (plant.imageUrl != null) {
                Modifier.clickable { showPhoto = true }
            } else {
                Modifier
            }
        )
        Spacer(Modifier.width(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = plant.name, style = MaterialTheme.typography.headlineSmall)
            if (plant.species.isNotBlank()) {
                Text(
                    text = plant.species,
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = plant.location,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            WateringBadge(plant = plant)
        }
    }

    if (showPhoto && plant.imageUrl != null) {
        PhotoViewerDialog(
            imageUrl = plant.imageUrl,
            contentDescription = "Zdjęcie rośliny ${plant.name}",
            onDismiss = { showPhoto = false }
        )
    }
}

@Composable
private fun CareCard(plant: Plant, onWaterClick: () -> Unit) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        CareRow(
            icon = Icons.Outlined.Schedule,
            label = "Podlewanie",
            value = "Co ${plant.wateringIntervalDays} dni"
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        CareRow(
            icon = Icons.Outlined.History,
            label = "Ostatnie podlewanie",
            value = lastWateredText(plant.daysSinceWatering)
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        CareRow(
            icon = Icons.Outlined.WbSunny,
            label = "Stanowisko",
            value = plant.lightRequirement.label
        )
        FilledTonalButton(
            onClick = onWaterClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WaterDrop,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text("Podlej teraz")
        }
    }
}

@Composable
private fun CareRow(icon: ImageVector, label: String, value: String) {
    ListItem(
        overlineContent = { Text(label) },
        headlineContent = { Text(value) },
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Composable
private fun NotesCard(notes: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = Icons.Outlined.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(12.dp))
            Text(text = notes, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// =====================================================================
//  Sekcja "Informacje o gatunku" – dane z API
// =====================================================================

@Composable
private fun CareInfoSection(
    state: CareInfoState,
    plantSpecies: String,
    isOffline: Boolean,
    onRetry: () -> Unit
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.padding(16.dp)) {
            when (state) {
                CareInfoState.Loading -> CareInfoLoading()

                is CareInfoState.Loaded -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isOffline) OfflineDataNote()
                    SpeciesInfoContent(
                        info = state.info,
                        plantSpecies = plantSpecies
                    )
                }

                CareInfoState.NoSpecies -> CareInfoMessage(
                    icon = Icons.Outlined.Info,
                    title = "Brak nazwy gatunku",
                    message = "Uzupełnij gatunek (nazwę łacińską) w edycji rośliny, " +
                            "aby pobrać informacje z bazy roślin."
                )

                is CareInfoState.NotFound -> CareInfoMessage(
                    icon = Icons.Outlined.SearchOff,
                    title = "Nie znaleziono w bazie",
                    message = "Gatunku „${state.speciesName}” nie ma w bazie roślin. " +
                            "Sprawdź pisownię nazwy łacińskiej."
                )

                CareInfoState.PremiumOnly -> CareInfoMessage(
                    icon = Icons.Outlined.Lock,
                    title = "Dane niedostępne",
                    message = "Szczegóły tego gatunku są dostępne tylko w płatnym planie bazy Perenual."
                )

                is CareInfoState.Error -> CareInfoMessage(
                    icon = if (state.error.isConnectionProblem) Icons.Filled.WifiOff else Icons.Outlined.ErrorOutline,
                    title = if (state.error.isConnectionProblem) "Brak połączenia" else "Nie udało się pobrać danych",
                    message = state.error.message +
                            if (state.error.isConnectionProblem) {
                                "\nSpróbujemy ponownie automatycznie po przywróceniu połączenia."
                            } else {
                                ""
                            },
                    isError = true,
                    action = {
                        TextButton(onClick = onRetry) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize)
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Spróbuj ponownie")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CareInfoLoading() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = "Pobieranie informacji o gatunku…",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/** Informacja, że dane gatunku pochodzą z pamięci urządzenia (tryb offline). */
@Composable
private fun OfflineDataNote() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(percent = 50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.OfflinePin,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Offline – dane zapisane na urządzeniu",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/** Komunikat w sekcji gatunku: ikona + tytuł + opis + opcjonalna akcja. */
@Composable
private fun CareInfoMessage(
    icon: ImageVector,
    title: String,
    message: String,
    isError: Boolean = false,
    action: (@Composable () -> Unit)? = null
) {
    Row {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(16.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(2.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            action?.invoke()
        }
    }
}

private fun lastWateredText(days: Long): String = when (days) {
    0L -> "Dzisiaj"
    1L -> "Wczoraj"
    else -> "$days dni temu"
}

// =====================================================================
//  Podglądy
// =====================================================================

private val samplePlant = MockPlants.plants[1]   // Skrzydłokwiat

private val sampleCareInfo = PlantCareInfo(
    scientificName = "Spathiphyllum wallisii",
    family = "Araceae",
    description = "Popularna roślina doniczkowa o ciemnozielonych liściach i białych kwiatostanach.",
    careLevel = "Łatwa",
    isToxicToPets = true,
    commonName = "Peace lily",
    watering = WateringLevel.AVERAGE,
    wateringBenchmark = "co 5–7 dni",
    sunlight = listOf("Półcień", "Rozproszone światło"),
    isToxicToHumans = null,
    isIndoor = true
)

@Composable
private fun DetailPreview(careInfo: CareInfoState) {
    PlantCareTheme {
        DetailContent(
            uiState = DetailUiState.Success(
                plant = samplePlant,
                careInfo = careInfo
            ),
            onBack = {}, onEditClick = {}, onRetry = {}, onRetryCareInfo = {}, onWaterClick = {}, onDeleteConfirmed = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun DetailLoadedPreview() = DetailPreview(CareInfoState.Loaded(sampleCareInfo))

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DetailCareLoadingPreview() = DetailPreview(CareInfoState.Loading)

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DetailCareNetworkErrorPreview() = DetailPreview(
    CareInfoState.Error(
        UiError(
            message = "Brak połączenia z internetem. Sprawdź sieć i spróbuj ponownie.",
            isConnectionProblem = true
        )
    )
)

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DetailCarePremiumPreview() = DetailPreview(CareInfoState.PremiumOnly)