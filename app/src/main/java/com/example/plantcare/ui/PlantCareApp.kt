package com.example.plantcare.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.plantcare.data.session.SessionState
import com.example.plantcare.ui.components.ConnectivityBanner
import com.example.plantcare.ui.components.LoadingState
import com.example.plantcare.ui.navigation.PlantNavHost
import com.example.plantcare.ui.navigation.TopLevelDestination
import com.example.plantcare.ui.screens.auth.AuthScreen

/**
 * Korzeń interfejsu – wybiera widok na podstawie GLOBALNEGO stanu sesji:
 *  Unknown   → ekran startowy,
 *  SignedOut → logowanie/rejestracja,
 *  SignedIn  → aplikacja (osobna nawigacja dla każdego użytkownika).
 */
@Composable
fun PlantCareApp(
    mainViewModel: MainViewModel = viewModel()
) {
    val appState by mainViewModel.uiState.collectAsStateWithLifecycle()

    when (val session = appState.session) {
        SessionState.Unknown -> Surface(modifier = Modifier.fillMaxSize()) {
            LoadingState(message = "Uruchamianie…")
        }

        SessionState.SignedOut -> AuthScreen(isOnline = appState.isOnline)

        is SessionState.SignedIn ->
            // key(uid): zmiana konta = nowa nawigacja i nowe ViewModele
            // (żadne dane poprzedniego użytkownika nie zostają w pamięci ekranów).
            key(session.user.uid) {
                MainApp(isOnline = appState.isOnline)
            }
    }
}

/** Właściwa aplikacja dla zalogowanego użytkownika. */
@Composable
private fun MainApp(isOnline: Boolean) {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = TopLevelDestination.entries.any { it.route == currentRoute }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Column {
                ConnectivityBanner(
                    isOnline = isOnline,
                    applyNavigationBarPadding = !showBottomBar
                )
                if (showBottomBar) {
                    PlantBottomBar(
                        navController = navController,
                        currentRoute = currentRoute
                    )
                }
            }
        }
    ) { innerPadding ->
        PlantNavHost(
            navController = navController,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}

@Composable
private fun PlantBottomBar(
    navController: NavHostController,
    currentRoute: String?
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = null
                    )
                },
                label = { Text(destination.label) }
            )
        }
    }
}