package com.example.plantcare.data.remote

import com.example.plantcare.BuildConfig
import com.example.plantcare.data.error.DataError
import com.example.plantcare.data.error.safeApiCall
import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.SpeciesPage
import com.example.plantcare.data.remote.mapper.toPlantCareInfo
import com.example.plantcare.data.remote.mapper.toSpeciesSummary

class PerenualRemoteDataSource(
    private val api: PerenualApi = NetworkModule.perenualApi,
    private val apiKey: String = BuildConfig.PERENUAL_API_KEY
) : SpeciesDataSource {

    override suspend fun searchSpecies(query: String, page: Int): SpeciesPage = call {
        val response = api.searchSpecies(query = query.trim(), page = page)
        SpeciesPage(
            items = response.data.map { it.toSpeciesSummary() },
            currentPage = response.currentPage,
            lastPage = response.lastPage,
            total = response.total
        )
    }

    override suspend fun getSpeciesDetails(speciesId: Int): PlantCareInfo = call {
        api.getSpeciesDetails(speciesId).toPlantCareInfo()
    }

    private suspend fun <T> call(block: suspend () -> T): T {
        if (apiKey.isBlank()) throw DataError.MissingApiKey()
        return safeApiCall(block)
    }
}