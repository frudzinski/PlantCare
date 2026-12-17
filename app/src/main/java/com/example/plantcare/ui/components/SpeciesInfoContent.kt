package com.example.plantcare.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.plantcare.data.model.PlantCareInfo


@Composable
fun SpeciesInfoContent(
    info: PlantCareInfo,
    modifier: Modifier = Modifier,
    plantSpecies: String = ""
) {
    val isRelatedSpecies = plantSpecies.isNotBlank() &&
            !info.scientificName.startsWith(plantSpecies.trim(), ignoreCase = true)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        info.imageUrl?.let { url ->
            AsyncImage(
                model = url,
                contentDescription = "Zdjęcie gatunku ${info.scientificName}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }

        Column {
            Text(
                text = info.commonName ?: info.scientificName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = info.scientificName,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            info.family?.let {
                Text(
                    text = "Rodzina: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isRelatedSpecies) {
            RelatedSpeciesNote(info = info, plantSpecies = plantSpecies)
        }

        HorizontalDivider()

        FactRow(
            icon = Icons.Outlined.WaterDrop,
            label = "Podlewanie",
            value = listOfNotNull(info.watering?.label, info.wateringBenchmark)
                .joinToString(" · ")
                .ifBlank { null }
        )
        FactRow(
            icon = Icons.Outlined.WbSunny,
            label = "Nasłonecznienie",
            value = info.sunlight.joinToString(", ").ifBlank { null }
        )
        FactRow(
            icon = Icons.Outlined.Spa,
            label = "Trudność uprawy",
            value = info.careLevel
        )
        FactRow(
            icon = Icons.Outlined.Pets,
            label = "Dla zwierząt",
            value = toxicityText(info.isToxicToPets),
            highlight = info.isToxicToPets == true
        )
        FactRow(
            icon = Icons.Outlined.Person,
            label = "Dla ludzi",
            value = toxicityText(info.isToxicToHumans),
            highlight = info.isToxicToHumans == true
        )
        FactRow(
            icon = Icons.Outlined.Home,
            label = "Uprawa w domu",
            value = info.isIndoor?.let { if (it) "Tak" else "Nie" }
        )
        if (info.origin.isNotEmpty()) {
            FactRow(
                icon = Icons.Outlined.Public,
                label = "Pochodzenie",
                value = info.origin.take(5).joinToString(", ") +
                        if (info.origin.size > 5) "…" else ""
            )
        }

        info.description?.let { description ->
            HorizontalDivider()
            Text(text = "Opis", style = MaterialTheme.typography.titleSmall)
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Źródło: baza roślin Perenual",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RelatedSpeciesNote(info: PlantCareInfo, plantSpecies: String) {
    val isGroupEntry = info.scientificName.contains("(group)", ignoreCase = true)
    val genus = info.scientificName.substringBefore(' ')

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (isGroupEntry) {
                    "Baza nie rozróżnia gatunków z rodzaju $genus – " +
                            "pokazujemy ogólne dane dla całej grupy."
                } else {
                    "Nie znaleziono dokładnie „${plantSpecies.trim()}”. " +
                            "Pokazujemy dane pokrewnego gatunku z tego samego rodzaju."
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun FactRow(
    icon: ImageVector,
    label: String,
    value: String?,
    highlight: Boolean = false
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value ?: "Brak danych",
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = if (value == null) FontStyle.Italic else FontStyle.Normal,
                color = when {
                    value == null -> MaterialTheme.colorScheme.onSurfaceVariant
                    highlight -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

private fun toxicityText(isToxic: Boolean?): String? =
    isToxic?.let { if (it) "Trująca" else "Nietrująca" }