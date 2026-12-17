package com.example.plantcare.ui.navigation

const val ARG_PLANT_ID = "plantId"
const val ARG_SPECIES_ID = "speciesId"
const val KEY_PHOTO_URI = "photo_uri"

sealed class Screen(val route: String) {

    data object Home : Screen("home")

    data object Search : Screen("search")

    data object Profile : Screen("profile")

    data object Detail : Screen("detail/{$ARG_PLANT_ID}") {
        fun createRoute(plantId: String) = "detail/$plantId"
    }
    data object Camera : Screen("camera")

    data object AddEdit : Screen(
        "add_edit?$ARG_PLANT_ID={$ARG_PLANT_ID}&$ARG_SPECIES_ID={$ARG_SPECIES_ID}"
    ) {
        fun createRoute(plantId: String? = null, speciesId: Int? = null): String {
            val params = buildList {
                plantId?.let { add("$ARG_PLANT_ID=$it") }
                speciesId?.let { add("$ARG_SPECIES_ID=$it") }
            }
            return if (params.isEmpty()) "add_edit" else "add_edit?" + params.joinToString("&")
        }
    }

    data object SpeciesDetail : Screen("species/{$ARG_SPECIES_ID}") {
        fun createRoute(speciesId: Int) = "species/$speciesId"
    }
}