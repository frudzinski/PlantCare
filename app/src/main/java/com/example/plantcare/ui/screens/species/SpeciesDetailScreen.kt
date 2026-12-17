package com.example.plantcare.ui.screens.species

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.WateringLevel
import com.example.plantcare.ui.components.EmptyState
import com.example.plantcare.ui.components.ErrorState
import com.example.plantcare.ui.components.LoadingState
import com.example.plantcare.ui.components.SpeciesInfoContent
import com.example.plantcare.ui.theme.PlantCareTheme

@Composable
fun SpeciesDetailScreen(
    onBack: () -> Unit,
    onAddToMyPlants: () -> Unit,
    viewModel: SpeciesDetailViewModel = viewModel(factory = SpeciesDetailViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SpeciesDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::load,
        onAddToMyPlants = onAddToMyPlants
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeciesDetailContent(
    uiState: SpeciesDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onAddToMyPlants: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = (uiState as? SpeciesDetailUiState.Loaded)
                            ?.info?.let { it.commonName ?: it.scientificName }
                            ?: "Gatunek",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz")
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState is SpeciesDetailUiState.Loaded) {
                ExtendedFloatingActionButton(
                    onClick = onAddToMyPlants,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Dodaj do moich roślin") }
                )
            }
        }
    ) { padding ->
        val contentModifier = Modifier.padding(padding)

        when (uiState) {
            SpeciesDetailUiState.Loading -> LoadingState(
                modifier = contentModifier,
                message = "Pobieranie informacji o gatunku…"
            )

            SpeciesDetailUiState.PremiumOnly -> EmptyState(
                icon = Icons.Outlined.Lock,
                title = "Dane niedostępne",
                message = "Szczegóły tego gatunku są dostępne tylko w płatnym planie bazy Perenual.",
                modifier = contentModifier,
                action = { OutlinedButton(onClick = onBack) { Text("Wróć") } }
            )

            is SpeciesDetailUiState.Error -> ErrorState(
                message = uiState.error.message,
                onRetry = onRetry,
                isNetworkError = uiState.error.isConnectionProblem,
                modifier = contentModifier
            )

            is SpeciesDetailUiState.Loaded -> SpeciesInfoContent(
                info = uiState.info,
                modifier = contentModifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun SpeciesDetailPreview() {
    PlantCareTheme {
        SpeciesDetailContent(
            uiState = SpeciesDetailUiState.Loaded(
                PlantCareInfo(
                    scientificName = "Ficus elastica",
                    family = "Moraceae",
                    description = "Drzewo o dużych, skórzastych i błyszczących liściach.",
                    careLevel = "Łatwa",
                    isToxicToPets = true,
                    commonName = "Rubber plant",
                    watering = WateringLevel.AVERAGE,
                    wateringBenchmark = "co 7–10 dni",
                    sunlight = listOf("Rozproszone światło", "Słońce / półcień"),
                    isToxicToHumans = false,
                    isIndoor = true
                )
            ),
            onBack = {},
            onRetry = {},
            onAddToMyPlants = {}
        )
    }
}