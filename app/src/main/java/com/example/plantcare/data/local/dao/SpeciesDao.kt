package com.example.plantcare.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.plantcare.data.local.entity.SpeciesCacheEntity
import com.example.plantcare.data.local.entity.SpeciesLookupEntity

/** Zapytania do trwałego cache gatunków (wykorzystamy w kroku 3.3). */
@Dao
interface SpeciesDao {

    @Query("SELECT * FROM species_cache WHERE speciesId = :speciesId")
    suspend fun getDetails(speciesId: Int): SpeciesCacheEntity?

    @Upsert
    suspend fun upsertDetails(entity: SpeciesCacheEntity)

    @Query("SELECT * FROM species_lookup WHERE nameKey = :nameKey")
    suspend fun getLookup(nameKey: String): SpeciesLookupEntity?

    @Upsert
    suspend fun upsertLookup(entity: SpeciesLookupEntity)

    /** Sprzątanie – usuwa wpisy starsze niż podany moment. */
    @Query("DELETE FROM species_cache WHERE fetchedAt < :olderThan")
    suspend fun deleteDetailsOlderThan(olderThan: Long)
}