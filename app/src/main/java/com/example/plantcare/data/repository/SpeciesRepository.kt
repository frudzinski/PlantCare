package com.example.plantcare.data.repository

import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.SpeciesPage

interface SpeciesRepository {

    /** Wyszukiwanie w bazie gatunków (wyniki zapamiętywane w cache). */
    suspend fun searchSpecies(query: String, page: Int = 1): SpeciesPage

    /** Szczegóły gatunku po id. forceRefresh = true pomija cache. */
    suspend fun getSpeciesDetails(speciesId: Int, forceRefresh: Boolean = false): PlantCareInfo

    /**
     * Znajduje informacje o gatunku po nazwie łacińskiej
     * (dla roślin użytkownika, które nie mają jeszcze speciesId).
     * Zwraca null, gdy gatunku nie ma w bazie.
     * Rzuca DataError.PremiumOnly, gdy gatunek istnieje, ale tylko w planie płatnym.
     */
    suspend fun findCareInfo(scientificName: String): PlantCareInfo?
}