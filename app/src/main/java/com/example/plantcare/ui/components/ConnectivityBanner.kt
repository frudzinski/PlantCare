package com.example.plantcare.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.plantcare.ui.theme.PlantCareTheme
import kotlinx.coroutines.delay

private enum class BannerState { Hidden, Offline, Restored }

private const val RESTORED_VISIBLE_MS = 2_500L

@Composable
fun ConnectivityBanner(
    isOnline: Boolean,
    modifier: Modifier = Modifier,
    applyNavigationBarPadding: Boolean = false
) {
    var state by remember {
        mutableStateOf(if (isOnline) BannerState.Hidden else BannerState.Offline)
    }

    LaunchedEffect(isOnline) {
        if (!isOnline) {
            state = BannerState.Offline
        } else if (state == BannerState.Offline) {
            state = BannerState.Restored
            delay(RESTORED_VISIBLE_MS)
            state = BannerState.Hidden
        }
    }

    AnimatedContent(
        targetState = state,
        transitionSpec = { fadeIn() togetherWith fadeOut() using SizeTransform(clip = true) },
        label = "connectivityBanner",
        modifier = modifier
    ) { target ->
        when (target) {
            BannerState.Hidden -> Box(Modifier.fillMaxWidth())

            BannerState.Offline -> BannerRow(
                icon = Icons.Filled.WifiOff,
                text = "Brak połączenia z internetem",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                applyNavigationBarPadding = applyNavigationBarPadding
            )

            BannerState.Restored -> BannerRow(
                icon = Icons.Filled.Wifi,
                text = "Połączenie przywrócone",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                applyNavigationBarPadding = applyNavigationBarPadding
            )
        }
    }
}

@Composable
private fun BannerRow(
    icon: ImageVector,
    text: String,
    containerColor: Color,
    contentColor: Color,
    applyNavigationBarPadding: Boolean
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Row(
            modifier = Modifier
                .then(if (applyNavigationBarPadding) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ConnectivityBannerPreview() {
    PlantCareTheme {
        Column {
            ConnectivityBanner(isOnline = false)
            Spacer(Modifier.size(8.dp))
            BannerRow(
                icon = Icons.Filled.Wifi,
                text = "Połączenie przywrócone",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                applyNavigationBarPadding = false
            )
        }
    }
}