package com.example.plantcare.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Trwały cache szczegółów gatunków z API (wykorzystamy w kroku 3.3).
 * Całe PlantCareInfo zapisujemy jako JSON – nie musimy odwzorowywać
 * kilkunastu pól i list w osobnych kolumnach.
 */
@Entity(tableName = "species_cache")
data class SpeciesCacheEntity(
    @PrimaryKey val speciesId: Int,
    val json: String,
    val fetchedAt: Long          // kiedy pobrano z API (ms)
)

/**
 * Zapamiętane wyniki wyszukiwania gatunku po nazwie łacińskiej:
 * "spathiphyllum wallisii" → id gatunku (albo null = brak w bazie).
 * Dzięki temu szczegóły rośliny działają offline, jeśli były już oglądane.
 */
@Entity(tableName = "species_lookup")
data class SpeciesLookupEntity(
    @PrimaryKey val nameKey: String,
    val speciesId: Int?,
    val checkedAt: Long
)