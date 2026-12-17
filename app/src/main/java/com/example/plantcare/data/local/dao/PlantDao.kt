package com.example.plantcare.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.plantcare.data.local.entity.PlantEntity
import kotlinx.coroutines.flow.Flow

/**
 * Zapytania do tabeli "plants".
 * Każde zapytanie filtruje po ownerId – użytkownik widzi tylko swoje rośliny.
 */
@Dao
interface PlantDao {

    /** Obserwowanie listy – Flow emituje nową listę po KAŻDEJ zmianie w tabeli. */
    @Query("SELECT * FROM plants WHERE ownerId = :ownerId ORDER BY name COLLATE NOCASE")
    fun observePlants(ownerId: String): Flow<List<PlantEntity>>

    @Query("SELECT * FROM plants WHERE ownerId = :ownerId ORDER BY name COLLATE NOCASE")
    suspend fun getPlants(ownerId: String): List<PlantEntity>

    @Query("SELECT * FROM plants WHERE id = :id AND ownerId = :ownerId")
    fun observePlant(id: String, ownerId: String): Flow<PlantEntity?>

    @Query("SELECT * FROM plants WHERE id = :id AND ownerId = :ownerId")
    suspend fun getPlant(id: String, ownerId: String): PlantEntity?

    /** Wyszukiwanie po nazwie, gatunku i miejscu (LIKE '%fraza%'). */
    @Query(
        """
        SELECT * FROM plants
        WHERE ownerId = :ownerId
          AND (name LIKE '%' || :query || '%'
               OR species LIKE '%' || :query || '%'
               OR location LIKE '%' || :query || '%')
        ORDER BY name COLLATE NOCASE
        """
    )
    suspend fun search(ownerId: String, query: String): List<PlantEntity>

    /** Wstaw nową lub zaktualizuj istniejącą (po kluczu głównym). */
    @Upsert
    suspend fun upsert(plant: PlantEntity)

    @Upsert
    suspend fun upsertAll(plants: List<PlantEntity>)

    @Query("DELETE FROM plants WHERE id = :id AND ownerId = :ownerId")
    suspend fun delete(id: String, ownerId: String)

    /** Liczba roślin danego właściciela – obserwowana (Flow). */
    @Query("SELECT COUNT(*) FROM plants WHERE ownerId = :ownerId")
    fun observeCount(ownerId: String): Flow<Int>

    /** Przepisanie wskazanych roślin na innego właściciela. Zwraca liczbę zmienionych wierszy. */
    @Query("UPDATE plants SET ownerId = :newOwnerId, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun transferPlants(ids: List<String>, newOwnerId: String, updatedAt: Long): Int
}