package com.example.plantcare.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcare.data.mock.MockPlants
import com.example.plantcare.data.model.Plant
import com.example.plantcare.ui.components.EmptyState
import com.example.plantcare.ui.components.ErrorState
import com.example.plantcare.ui.components.LoadingState
import com.example.plantcare.ui.components.PlantCard
import com.example.plantcare.ui.theme.PlantCareTheme


@Composable
fun HomeScreen(
    onPlantClick: (plantId: String) -> Unit,
    onAddPlantClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        onPlantClick = onPlantClick,
        onAddPlantClick = onAddPlantClick,
        onAddSamplesClick = viewModel::addSamplePlants,
        onRetry = viewModel::retry
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onPlantClick: (plantId: String) -> Unit,
    onAddPlantClick: () -> Unit,
    onRetry: () -> Unit,
    onAddSamplesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text("Moje rośliny") })
        },
        floatingActionButton = {
            if (uiState is HomeUiState.Success && uiState.plants.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onAddPlantClick,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Dodaj") }
                )
            }
        }
    ) { padding ->
        val contentModifier = Modifier.padding(padding)

        when (uiState) {
            HomeUiState.Loading -> LoadingState(
                modifier = contentModifier,
                message = "Ładowanie roślin…"
            )

            is HomeUiState.Error -> ErrorState(
                message = uiState.message,
                onRetry = onRetry,
                isNetworkError = uiState.isNetworkError,
                modifier = contentModifier
            )

            is HomeUiState.Success -> {
                if (uiState.plants.isEmpty()) {
                    EmptyState(
                        icon = Icons.Outlined.Eco,
                        title = "Brak roślin",
                        message = "Dodaj swoją pierwszą roślinę, aby śledzić jej podlewanie i warunki.",
                        modifier = contentModifier,
                        action = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Button(onClick = onAddPlantClick) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(ButtonDefaults.IconSize)
                                    )
                                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                                    Text("Dodaj roślinę")
                                }
                                TextButton(onClick = onAddSamplesClick) {
                                    Text("Dodaj przykładowe rośliny")
                                }
                            }
                        }
                    )
                } else {
                    PlantList(
                        plants = uiState.plants,
                        onPlantClick = onPlantClick,
                        modifier = contentModifier
                    )
                }
            }
        }
    }
}

@Composable
private fun PlantList(
    plants: List<Plant>,
    onPlantClick: (plantId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            WateringSummaryCard(
                total = plants.size,
                toWater = plants.count { it.needsWatering }
            )
        }
        items(items = plants, key = { it.id }) { plant ->
            PlantCard(
                plant = plant,
                onClick = { onPlantClick(plant.id) }
            )
        }
    }
}

@Composable
private fun WateringSummaryCard(
    total: Int,
    toWater: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.WaterDrop,
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = "Masz $total ${pluralPlants(total)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (toWater == 0) "Wszystkie są podlane" else "Do podlania: $toWater",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun pluralPlants(count: Int): String {
    val lastDigit = count % 10
    val lastTwoDigits = count % 100
    return when {
        count == 1 -> "roślinę"
        lastDigit in 2..4 && lastTwoDigits !in 12..14 -> "rośliny"
        else -> "roślin"
    }
}

// ---------- Podglądy ----------

@Preview(showBackground = true)
@Composable
private fun HomeSuccessPreview() {
    PlantCareTheme {
        HomeContent(
            uiState = HomeUiState.Success(MockPlants.plants),
            onPlantClick = {}, onAddPlantClick = {}, onAddSamplesClick = {}, onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeLoadingPreview() {
    PlantCareTheme {
        HomeContent(
            uiState = HomeUiState.Loading,
            onPlantClick = {}, onAddPlantClick = {}, onAddSamplesClick = {}, onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeNetworkErrorPreview() {
    PlantCareTheme {
        HomeContent(
            uiState = HomeUiState.Error(
                message = "Sprawdź połączenie z internetem i spróbuj ponownie.",
                isNetworkError = true
            ),
            onPlantClick = {}, onAddPlantClick = {}, onAddSamplesClick = {}, onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeEmptyPreview() {
    PlantCareTheme {
        HomeContent(
            uiState = HomeUiState.Success(emptyList()),
            onPlantClick = {}, onAddPlantClick = {}, onAddSamplesClick = {}, onRetry = {}
        )
    }
}