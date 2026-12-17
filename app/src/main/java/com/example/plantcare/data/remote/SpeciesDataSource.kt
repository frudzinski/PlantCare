package com.example.plantcare.data.remote

import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.SpeciesPage

interface SpeciesDataSource {
    suspend fun searchSpecies(query: String, page: Int = 1): SpeciesPage
    suspend fun getSpeciesDetails(speciesId: Int): PlantCareInfo
}