package com.example.plantcare.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.plantcare.data.mock.MockPlants
import com.example.plantcare.data.model.Plant
import com.example.plantcare.ui.theme.PlantCareTheme

@Composable
fun WateringBadge(
    plant: Plant,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val daysLeft = plant.wateringIntervalDays - plant.daysSinceWatering

    val containerColor = if (plant.needsWatering) colors.errorContainer else colors.secondaryContainer
    val contentColor = if (plant.needsWatering) colors.onErrorContainer else colors.onSecondaryContainer
    val text = when {
        plant.needsWatering -> "Do podlania"
        daysLeft == 1L -> "Jutro"
        else -> "Za $daysLeft dni"
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(percent = 50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WaterDrop,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(text = text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WateringBadgePreview() {
    PlantCareTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            WateringBadge(plant = MockPlants.plants[0])
            WateringBadge(plant = MockPlants.plants[2])
        }
    }
}