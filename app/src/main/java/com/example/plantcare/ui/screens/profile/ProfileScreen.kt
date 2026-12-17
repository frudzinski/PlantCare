package com.example.plantcare.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcare.BuildConfig
import com.example.plantcare.data.session.AppUser
import com.example.plantcare.ui.components.SectionHeader
import com.example.plantcare.ui.theme.PlantCareTheme

// =====================================================================
//  Wersja stanowa
// =====================================================================

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileContent(
        uiState = uiState,
        onImportLocalPlants = viewModel::importLocalPlants,
        onSignOut = viewModel::signOut,
        onMessageShown = viewModel::onMessageShown
    )
}

// =====================================================================
//  Wersja bezstanowa
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onImportLocalPlants: () -> Unit,
    onSignOut: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showSignOutDialog by rememberSaveable { mutableStateOf(false) }

    // Jednorazowy komunikat → Snackbar → potwierdzenie wyświetlenia.
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Profil") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UserHeader(user = uiState.user)

            StatsRow(
                plantsCount = uiState.plantsCount,
                needsWateringCount = uiState.needsWateringCount
            )

            if (uiState.localPlantsCount > 0) {
                LocalPlantsCard(
                    count = uiState.localPlantsCount,
                    isImporting = uiState.isImporting,
                    onImport = onImportLocalPlants
                )
            }

            SectionHeader("Dane i połączenie")
            DataStatusCard(isOnline = uiState.isOnline)

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showSignOutDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text("Wyloguj się")
            }

            Text(
                text = "PlantCare ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            icon = { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null) },
            title = { Text("Wylogować się?") },
            text = {
                Text(
                    "Twoje rośliny pozostaną zapisane na tym urządzeniu " +
                            "i będą dostępne po ponownym zalogowaniu."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    }
                ) { Text("Wyloguj") }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text("Anuluj") }
            }
        )
    }
}

// =====================================================================
//  Sekcje ekranu
// =====================================================================

@Composable
private fun UserHeader(user: AppUser?) {
    val title = user?.displayName?.takeIf { it.isNotBlank() } ?: "Użytkownik"
    val initial = (user?.displayName?.takeIf { it.isNotBlank() } ?: user?.email ?: "?")
        .first()
        .uppercaseChar()

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            user?.email?.let { email ->
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatsRow(plantsCount: Int, needsWateringCount: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(
            icon = Icons.Outlined.Eco,
            value = plantsCount.toString(),
            label = "Roślin",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = Icons.Outlined.WaterDrop,
            value = needsWateringCount.toString(),
            label = "Do podlania",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null)
            Spacer(Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.headlineSmall)
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun LocalPlantsCard(
    count: Int,
    isImporting: Boolean,
    onImport: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.PhoneAndroid, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Rośliny z wersji bez logowania",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Text(
                text = "Na tym urządzeniu są rośliny dodane przed zalogowaniem (liczba: $count). " +
                        "Możesz przenieść je na swoje konto.",
                style = MaterialTheme.typography.bodyMedium
            )
            FilledTonalButton(
                onClick = onImport,
                enabled = !isImporting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isImporting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Przenieś na moje konto")
                }
            }
        }
    }
}

@Composable
private fun DataStatusCard(isOnline: Boolean) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        ListItem(
            leadingContent = { Icon(Icons.Outlined.Storage, contentDescription = null) },
            headlineContent = { Text("Zapis lokalny") },
            supportingContent = {
                Text("Rośliny są zapisane w bazie na urządzeniu i działają bez internetu.")
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        ListItem(
            leadingContent = {
                Icon(
                    imageVector = if (isOnline) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                    contentDescription = null,
                    tint = if (isOnline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            },
            headlineContent = { Text(if (isOnline) "Online" else "Offline") },
            supportingContent = {
                Text(
                    if (isOnline) "Dane o gatunkach są pobierane z bazy Perenual."
                    else "Korzystasz z danych zapisanych na urządzeniu."
                )
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}

// =====================================================================
//  Podgląd
// =====================================================================

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ProfilePreview() {
    PlantCareTheme {
        ProfileContent(
            uiState = ProfileUiState(
                user = AppUser(uid = "abc", email = "filip@example.com", displayName = "Filip"),
                plantsCount = 9,
                needsWateringCount = 3,
                localPlantsCount = 8,
                isOnline = false
            ),
            onImportLocalPlants = {},
            onSignOut = {},
            onMessageShown = {}
        )
    }
}