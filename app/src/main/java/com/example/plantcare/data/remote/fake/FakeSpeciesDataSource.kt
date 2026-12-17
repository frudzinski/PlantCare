package com.example.plantcare.data.remote.fake

import com.example.plantcare.data.error.DataError
import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.SpeciesPage
import com.example.plantcare.data.remote.SpeciesDataSource
import kotlinx.coroutines.delay

class FakeSpeciesDataSource(
    private val delayMs: Long = 800,
    private val simulatedError: (() -> DataError)? = null,
    private val isOnline: () -> Boolean = { true },
    private val pageSize: Int = 4
) : SpeciesDataSource {

    override suspend fun searchSpecies(query: String, page: Int): SpeciesPage {
        simulateNetwork()
        val q = query.trim()
        val found = SampleSpecies.all
            .map { it.summary }
            .filter { species ->
                q.isEmpty() ||
                        species.commonName.contains(q, ignoreCase = true) ||
                        species.scientificName.contains(q, ignoreCase = true) ||
                        species.otherNames.any { it.contains(q, ignoreCase = true) }
            }
        val lastPage = ((found.size + pageSize - 1) / pageSize).coerceAtLeast(1)
        val pageItems = found.drop((page - 1) * pageSize).take(pageSize)
        return SpeciesPage(
            items = pageItems,
            currentPage = page,
            lastPage = lastPage,
            total = found.size
        )
    }

    override suspend fun getSpeciesDetails(speciesId: Int): PlantCareInfo {
        simulateNetwork()
        val entry = SampleSpecies.all.find { it.summary.id == speciesId }
            ?: throw DataError.NotFound()
        if (entry.summary.isPremiumOnly) throw DataError.PremiumOnly()
        return entry.details
    }

    private suspend fun simulateNetwork() {
        delay(delayMs)
        if (!isOnline()) throw DataError.NoNetwork()
        simulatedError?.let { createError -> throw createError() }
    }
}