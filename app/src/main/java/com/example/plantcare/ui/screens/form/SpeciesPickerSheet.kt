package com.example.plantcare.ui.screens.form

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.plantcare.data.model.SpeciesSummary
import com.example.plantcare.ui.screens.search.SpeciesSearchTab
import com.example.plantcare.ui.screens.search.SpeciesSearchUiState
import kotlinx.coroutines.launch

/**
 * Panel wyboru gatunku (Material 3 bottom sheet).
 * Wewnątrz – ta sama wyszukiwarka co w zakładce "Baza gatunków".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeciesPickerSheet(
    uiState: SpeciesSearchUiState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onSpeciesSelected: (SpeciesSummary) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Text(
            text = "Wybierz gatunek",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )

        SpeciesSearchTab(
            uiState = uiState,
            onQueryChange = onQueryChange,
            onClearQuery = onClearQuery,
            onRetry = onRetry,
            onLoadMore = onLoadMore,
            onSpeciesClick = { speciesId ->
                val species = uiState.items.firstOrNull { it.id == speciesId } ?: return@SpeciesSearchTab
                // Najpierw płynnie chowamy panel, potem przekazujemy wybór.
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    onSpeciesSelected(species)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
        )
    }
}