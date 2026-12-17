package com.example.plantcare.ui.screens.search

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcare.data.mock.MockPlants
import com.example.plantcare.data.model.LightRequirement
import com.example.plantcare.data.model.Plant
import com.example.plantcare.ui.components.EmptyState
import com.example.plantcare.ui.components.ErrorState
import com.example.plantcare.ui.components.LoadingState
import com.example.plantcare.ui.components.PlantCard
import com.example.plantcare.ui.components.SearchField
import com.example.plantcare.ui.theme.PlantCareTheme

/** Zakładki ekranu wyszukiwania. */
private enum class SearchTab(val label: String, val icon: ImageVector) {
    MY_PLANTS("Moje rośliny", Icons.Outlined.Eco),
    DATABASE("Baza gatunków", Icons.Outlined.TravelExplore)
}

// =====================================================================
//  Ekran z zakładkami
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onPlantClick: (plantId: String) -> Unit,
    onSpeciesClick: (speciesId: Int) -> Unit,
    plantsViewModel: SearchViewModel = viewModel(),
    speciesViewModel: SpeciesSearchViewModel = viewModel()
) {
    // rememberSaveable – wybrana zakładka przetrwa obrót ekranu i przełączanie zakładek dolnego paska.
    var selectedTab by rememberSaveable { mutableStateOf(SearchTab.MY_PLANTS) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Szukaj") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab.ordinal) {
                SearchTab.entries.forEach { tab ->
                    Tab(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab.label) },
                        icon = { Icon(tab.icon, contentDescription = null) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            when (selectedTab) {
                SearchTab.MY_PLANTS -> MyPlantsSearchTab(
                    uiState = plantsViewModel.uiState,
                    onPlantClick = onPlantClick,
                    onQueryChange = plantsViewModel::onQueryChange,
                    onClearQuery = plantsViewModel::onClearQuery,
                    onLightFilterClick = plantsViewModel::onLightFilterClick,
                    onNeedsWateringClick = plantsViewModel::onNeedsWateringClick,
                    onClearFilters = plantsViewModel::onClearFilters,
                    onRetry = plantsViewModel::retry,
                    onSearchInDatabase = { query ->
                        speciesViewModel.searchFor(query)
                        selectedTab = SearchTab.DATABASE
                    },
                    modifier = Modifier.weight(1f)
                )

                SearchTab.DATABASE -> SpeciesSearchTab(
                    uiState = speciesViewModel.uiState,
                    onQueryChange = speciesViewModel::onQueryChange,
                    onClearQuery = speciesViewModel::onClearQuery,
                    onRetry = speciesViewModel::retry,
                    onLoadMore = speciesViewModel::loadMore,
                    onSpeciesClick = onSpeciesClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// =====================================================================
//  Zakładka "Moje rośliny" (wyszukiwanie z Etapu 1)
// =====================================================================

@Composable
fun MyPlantsSearchTab(
    uiState: SearchUiState,
    onPlantClick: (plantId: String) -> Unit,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onLightFilterClick: (LightRequirement) -> Unit,
    onNeedsWateringClick: () -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onSearchInDatabase: (query: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        SearchField(
            query = uiState.query,
            onQueryChange = onQueryChange,
            onClearQuery = onClearQuery,
            placeholder = "Nazwa, gatunek lub miejsce…",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(8.dp))

        FilterRow(
            lightFilter = uiState.lightFilter,
            onlyNeedsWatering = uiState.onlyNeedsWatering,
            onLightFilterClick = onLightFilterClick,
            onNeedsWateringClick = onNeedsWateringClick
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        ) {
            if (uiState.isSearching && uiState.results != null) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        MyPlantsResultsArea(
            uiState = uiState,
            onPlantClick = onPlantClick,
            onClearFilters = onClearFilters,
            onRetry = onRetry,
            onSearchInDatabase = onSearchInDatabase,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun FilterRow(
    lightFilter: LightRequirement?,
    onlyNeedsWatering: Boolean,
    onLightFilterClick: (LightRequirement) -> Unit,
    onNeedsWateringClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = onlyNeedsWatering,
            onClick = onNeedsWateringClick,
            label = { Text("Do podlania") },
            leadingIcon = {
                Icon(
                    imageVector = if (onlyNeedsWatering) Icons.Filled.Check else Icons.Outlined.WaterDrop,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        )

        LightRequirement.entries.forEach { light ->
            val selected = lightFilter == light
            FilterChip(
                selected = selected,
                onClick = { onLightFilterClick(light) },
                label = { Text(light.label) },
                leadingIcon = if (selected) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                }
            )
        }
    }
}

@Composable
private fun MyPlantsResultsArea(
    uiState: SearchUiState,
    onPlantClick: (plantId: String) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onSearchInDatabase: (query: String) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        uiState.errorMessage != null -> ErrorState(
            message = uiState.errorMessage,
            onRetry = onRetry,
            isNetworkError = uiState.isNetworkError,
            modifier = modifier
        )

        uiState.results == null -> LoadingState(
            modifier = modifier,
            message = "Wyszukiwanie…"
        )

        uiState.results.isEmpty() -> EmptyState(
            icon = Icons.Outlined.SearchOff,
            title = "Brak wyników",
            message = if (uiState.query.isNotBlank()) {
                "Nie masz roślin pasujących do „${uiState.query.trim()}”."
            } else {
                "Żadna roślina nie spełnia wybranych filtrów."
            },
            modifier = modifier,
            action = when {
                uiState.hasActiveFilters -> {
                    { OutlinedButton(onClick = onClearFilters) { Text("Wyczyść filtry") } }
                }
                uiState.query.isNotBlank() -> {
                    {
                        OutlinedButton(onClick = { onSearchInDatabase(uiState.query.trim()) }) {
                            Icon(
                                imageVector = Icons.Outlined.TravelExplore,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize)
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Szukaj w bazie gatunków")
                        }
                    }
                }
                else -> null
            }
        )

        else -> MyPlantsResultsList(
            plants = uiState.results,
            query = uiState.query,
            onPlantClick = onPlantClick,
            onSearchInDatabase = onSearchInDatabase,
            modifier = modifier
        )
    }
}

@Composable
private fun MyPlantsResultsList(
    plants: List<Plant>,
    query: String,
    onPlantClick: (plantId: String) -> Unit,
    onSearchInDatabase: (query: String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Wyniki: ${plants.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(items = plants, key = { it.id }) { plant ->
            PlantCard(
                plant = plant,
                onClick = { onPlantClick(plant.id) }
            )
        }
        // Skrót do bazy gatunków (w Etapie 1 był tu placeholder).
        if (query.isNotBlank()) {
            item {
                DatabaseSearchCard(
                    query = query.trim(),
                    onClick = { onSearchInDatabase(query.trim()) }
                )
            }
        }
    }
}

@Composable
private fun DatabaseSearchCard(query: String, onClick: () -> Unit) {
    OutlinedCard(
        onClick = onClick,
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
                Text(
                    text = "Szukaj „$query” w bazie gatunków",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Sprawdź wymagania gatunku w bazie roślin Perenual.",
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
}

// =====================================================================
//  Podglądy
// =====================================================================

@Preview(showBackground = true, heightDp = 600)
@Composable
private fun MyPlantsSearchPreview() {
    PlantCareTheme {
        MyPlantsSearchTab(
            uiState = SearchUiState(
                query = "s",
                onlyNeedsWatering = true,
                results = MockPlants.plants.filter { it.needsWatering }
            ),
            onPlantClick = {}, onQueryChange = {}, onClearQuery = {},
            onLightFilterClick = {}, onNeedsWateringClick = {},
            onClearFilters = {}, onRetry = {}, onSearchInDatabase = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 600)
@Composable
private fun MyPlantsEmptyPreview() {
    PlantCareTheme {
        MyPlantsSearchTab(
            uiState = SearchUiState(query = "storczyk", results = emptyList()),
            onPlantClick = {}, onQueryChange = {}, onClearQuery = {},
            onLightFilterClick = {}, onNeedsWateringClick = {},
            onClearFilters = {}, onRetry = {}, onSearchInDatabase = {}
        )
    }
}