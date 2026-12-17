package com.example.plantcare.ui.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.plantcare.data.model.SpeciesSummary
import com.example.plantcare.ui.common.UiError
import com.example.plantcare.ui.components.EmptyState
import com.example.plantcare.ui.components.ErrorState
import com.example.plantcare.ui.components.LoadingState
import com.example.plantcare.ui.components.SearchField
import com.example.plantcare.ui.components.SpeciesCard
import com.example.plantcare.ui.theme.PlantCareTheme

/** Zakładka "Baza gatunków" – wyszukiwanie w zewnętrznym API. */
@Composable
fun SpeciesSearchTab(
    uiState: SpeciesSearchUiState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onSpeciesClick: (speciesId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        SearchField(
            query = uiState.query,
            onQueryChange = onQueryChange,
            onClearQuery = onClearQuery,
            placeholder = "Nazwa gatunku, np. ficus…",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Text(
            text = "Wyniki z bazy roślin Perenual – szukaj po nazwie angielskiej lub łacińskiej.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        val contentModifier = Modifier.weight(1f)

        when (val status = uiState.status) {
            SpeciesSearchStatus.Idle -> EmptyState(
                icon = Icons.Outlined.TravelExplore,
                title = "Przeszukaj bazę gatunków",
                message = "Wpisz co najmniej $MIN_SPECIES_QUERY_LENGTH znaki, aby znaleźć gatunek " +
                        "i sprawdzić jego wymagania.",
                modifier = contentModifier
            )

            SpeciesSearchStatus.Loading -> LoadingState(
                modifier = contentModifier,
                message = "Szukanie w bazie gatunków…"
            )

            is SpeciesSearchStatus.Error -> ErrorState(
                message = status.error.message,
                onRetry = onRetry,
                isNetworkError = status.error.isConnectionProblem,
                modifier = contentModifier
            )

            SpeciesSearchStatus.Loaded -> {
                if (uiState.items.isEmpty()) {
                    EmptyState(
                        icon = Icons.Outlined.SearchOff,
                        title = "Brak wyników",
                        message = "Nie znaleziono gatunków dla „${uiState.query.trim()}”. " +
                                "Spróbuj nazwy angielskiej lub łacińskiej.",
                        modifier = contentModifier
                    )
                } else {
                    SpeciesResultsList(
                        uiState = uiState,
                        onSpeciesClick = onSpeciesClick,
                        onLoadMore = onLoadMore,
                        modifier = contentModifier
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeciesResultsList(
    uiState: SpeciesSearchUiState,
    onSpeciesClick: (speciesId: Int) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Znaleziono: ${uiState.total}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(items = uiState.items, key = { it.id }) { species ->
            SpeciesCard(
                species = species,
                onClick = { onSpeciesClick(species.id) }
            )
        }
        item {
            LoadMoreFooter(uiState = uiState, onLoadMore = onLoadMore)
        }
    }
}

/** Stopka listy: doczytywanie, błąd doczytania, przycisk "Pokaż więcej" albo koniec wyników. */
@Composable
private fun LoadMoreFooter(
    uiState: SpeciesSearchUiState,
    onLoadMore: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoadingMore -> CircularProgressIndicator(modifier = Modifier.size(32.dp))

            uiState.loadMoreError != null -> Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = uiState.loadMoreError.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onLoadMore) { Text("Spróbuj ponownie") }
            }

            uiState.hasMore -> OutlinedButton(onClick = onLoadMore) {
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text("Pokaż więcej wyników")
            }

            else -> Text(
                text = "To wszystkie wyniki",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ---------- Podglądy ----------

private val previewSpecies = listOf(
    SpeciesSummary(9003, "Rubber plant", "Ficus elastica", family = "Moraceae"),
    SpeciesSummary(5257, "Swiss cheese plant", "Monstera deliciosa", family = "Araceae", isPremiumOnly = true),
    SpeciesSummary(9002, "Snake plant", "Dracaena trifasciata", family = "Asparagaceae")
)

@Preview(showBackground = true, heightDp = 600)
@Composable
private fun SpeciesSearchResultsPreview() {
    PlantCareTheme {
        SpeciesSearchTab(
            uiState = SpeciesSearchUiState(
                query = "plant",
                status = SpeciesSearchStatus.Loaded,
                items = previewSpecies,
                total = 5,
                currentPage = 1,
                hasMore = true
            ),
            onQueryChange = {}, onClearQuery = {}, onRetry = {}, onLoadMore = {}, onSpeciesClick = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 600)
@Composable
private fun SpeciesSearchErrorPreview() {
    PlantCareTheme {
        SpeciesSearchTab(
            uiState = SpeciesSearchUiState(
                query = "ficus",
                status = SpeciesSearchStatus.Error(
                    UiError("Przekroczono limit zapytań do bazy roślin. Spróbuj ponownie później.", false)
                )
            ),
            onQueryChange = {}, onClearQuery = {}, onRetry = {}, onLoadMore = {}, onSpeciesClick = {}
        )
    }
}