package com.example.plantcare.data.repository

import com.example.plantcare.data.model.Plant
import kotlinx.coroutines.flow.Flow
import com.example.plantcare.data.model.LocalImportResult

/**
 * Rośliny zalogowanego użytkownika.
 * Implementacja: RoomPlantRepository – lokalna baza jest źródłem prawdy (działa offline).
 */
interface PlantRepository {

    /** Lista roślin – emituje nową wartość po każdej zmianie (krok 3.4). */
    fun observePlants(): Flow<List<Plant>>

    /** Jedna roślina – emituje po każdej zmianie; null = nie istnieje. */
    fun observePlant(id: String): Flow<Plant?>

    suspend fun getPlants(): List<Plant>

    suspend fun getPlantById(id: String): Plant?

    /** Wyszukiwanie po nazwie, gatunku lub lokalizacji. */
    suspend fun searchPlants(query: String): List<Plant>

    /** Dodanie nowej lub aktualizacja istniejącej rośliny. */
    suspend fun savePlant(plant: Plant)

    suspend fun deletePlant(id: String)

    /** Dodaje przykładowe rośliny (do prezentacji i testów). */
    suspend fun addSamplePlants()

    /** Liczba roślin dodanych przed zalogowaniem (właściciel "local"). */
    fun observeLocalPlantsCount(): Flow<Int>

    /** Przenosi rośliny lokalne na konto zalogowanego użytkownika. Zwraca ich liczbę. */
    suspend fun importLocalPlants(): LocalImportResult
}