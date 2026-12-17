package com.example.plantcare.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.plantcare.ui.theme.PlantCareTheme


@Composable
fun PlantThumbnail(
    name: String,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    cornerRadius: Dp = 12.dp
) {
    val (containerColor, contentColor) = thumbnailColors(name)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Eco,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(size * 0.5f)
        )

        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Zdjęcie rośliny $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun thumbnailColors(key: String): Pair<Color, Color> {
    val colors = MaterialTheme.colorScheme
    return when (key.hashCode().mod(3)) {
        0 -> colors.primaryContainer to colors.onPrimaryContainer
        1 -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.tertiaryContainer to colors.onTertiaryContainer
    }
}

@Preview(showBackground = true)
@Composable
private fun PlantThumbnailPreview() {
    PlantCareTheme {
        Row {
            PlantThumbnail(name = "Monstera", imageUrl = null, modifier = Modifier.padding(4.dp))
            PlantThumbnail(name = "Aloes", imageUrl = null, modifier = Modifier.padding(4.dp))
            PlantThumbnail(name = "Kalatea", imageUrl = null, modifier = Modifier.padding(4.dp))
        }
    }
}