package com.example.plantcare.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.plantcare.ui.screens.detail.DetailScreen
import com.example.plantcare.ui.screens.form.AddEditScreen
import com.example.plantcare.ui.screens.home.HomeScreen
import com.example.plantcare.ui.screens.search.SearchScreen
import com.example.plantcare.ui.screens.species.SpeciesDetailScreen
import com.example.plantcare.ui.screens.profile.ProfileScreen
import com.example.plantcare.ui.screens.camera.CameraScreen
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PlantNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        // ---------- Home ----------
        composable(route = Screen.Home.route) {
            HomeScreen(
                onPlantClick = { plantId ->
                    navController.navigate(Screen.Detail.createRoute(plantId))
                },
                onAddPlantClick = {
                    navController.navigate(Screen.AddEdit.createRoute())
                }
            )
        }

        // ---------- Search ----------
        composable(route = Screen.Search.route) {
            SearchScreen(
                onPlantClick = { plantId ->
                    navController.navigate(Screen.Detail.createRoute(plantId))
                },
                onSpeciesClick = { speciesId ->
                    navController.navigate(Screen.SpeciesDetail.createRoute(speciesId))
                }
            )
        }

        // ---------- Profile ----------
        composable(route = Screen.Profile.route) {
            ProfileScreen()
        }

        // ---------- Detail ----------
        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument(ARG_PLANT_ID) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getString(ARG_PLANT_ID).orEmpty()
            DetailScreen(
                onBack = { navController.popBackStack() },
                onEditClick = {
                    navController.navigate(Screen.AddEdit.createRoute(plantId))
                }
            )
        }

        // ---------- Add / Edit ----------
        composable(
            route = Screen.AddEdit.route,
            arguments = listOf(
                navArgument(ARG_PLANT_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument(ARG_SPECIES_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            // Wynik z ekranu aparatu – zapisany w SavedStateHandle TEGO wpisu nawigacji.
            val returnedPhotoUri by backStackEntry.savedStateHandle
                .getStateFlow<String?>(KEY_PHOTO_URI, null)
                .collectAsStateWithLifecycle()

            AddEditScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onTakePhotoClick = { navController.navigate(Screen.Camera.route) },
                returnedPhotoUri = returnedPhotoUri,
                onReturnedPhotoConsumed = {
                    backStackEntry.savedStateHandle[KEY_PHOTO_URI] = null
                }
            )
        }

        // ---------- Camera ----------
        composable(route = Screen.Camera.route) {
            CameraScreen(
                onPhotoTaken = { uri ->
                    // Wynik dla poprzedniego ekranu (formularza) – odbierze go AddEditViewModel.
                    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_PHOTO_URI, uri)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SpeciesDetail.route,
            arguments = listOf(
                navArgument(ARG_SPECIES_ID) { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val speciesId = backStackEntry.arguments?.getInt(ARG_SPECIES_ID) ?: -1
            SpeciesDetailScreen(
                onBack = { navController.popBackStack() },
                onAddToMyPlants = {
                    navController.navigate(Screen.AddEdit.createRoute(speciesId = speciesId))
                }
            )
        }
    }
}