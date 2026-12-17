package com.example.plantcare.data.repository

import com.example.plantcare.data.local.dao.PlantDao
import com.example.plantcare.data.local.toEntity
import com.example.plantcare.data.local.toPlant
import com.example.plantcare.data.mock.MockPlants
import com.example.plantcare.data.model.Plant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID
import com.example.plantcare.data.local.LOCAL_USER_ID
import com.example.plantcare.data.local.entity.PlantEntity
import com.example.plantcare.data.model.LocalImportResult

/**
 * Repozytorium roślin oparte na Room.
 *
 * @param currentUserId strumień z identyfikatorem zalogowanego użytkownika.
 *        Na razie stała "local"; w kroku 3.6 – UID z Firebase.
 *        Gdy użytkownik się zmieni, obserwowane listy same przełączą się na jego rośliny.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomPlantRepository(
    private val plantDao: PlantDao,
    private val currentUserId: Flow<String>
) : PlantRepository {

    override fun observePlants(): Flow<List<Plant>> =
        currentUserId.flatMapLatest { ownerId ->
            plantDao.observePlants(ownerId).map { entities -> entities.map { it.toPlant() } }
        }

    override fun observePlant(id: String): Flow<Plant?> =
        currentUserId.flatMapLatest { ownerId ->
            plantDao.observePlant(id, ownerId).map { it?.toPlant() }
        }

    override suspend fun getPlants(): List<Plant> =
        plantDao.getPlants(ownerId()).map { it.toPlant() }

    override suspend fun getPlantById(id: String): Plant? =
        plantDao.getPlant(id, ownerId())?.toPlant()

    override suspend fun searchPlants(query: String): List<Plant> {
        val q = query.trim()
        return if (q.isEmpty()) getPlants()
        else plantDao.search(ownerId(), q).map { it.toPlant() }
    }

    override suspend fun savePlant(plant: Plant) {
        plantDao.upsert(plant.toEntity(ownerId = ownerId()))
    }

    override suspend fun deletePlant(id: String) {
        plantDao.delete(id, ownerId())
    }

    override suspend fun addSamplePlants() {
        val owner = ownerId()
        val existingKeys = plantDao.getPlants(owner).map { it.duplicateKey() }.toSet()
        val samples = MockPlants.plants
            .map { sample -> sample.copy(id = UUID.randomUUID().toString()).toEntity(ownerId = owner) }
            .filterNot { it.duplicateKey() in existingKeys }
        if (samples.isNotEmpty()) plantDao.upsertAll(samples)
    }

    override fun observeLocalPlantsCount(): Flow<Int> =
        plantDao.observeCount(LOCAL_USER_ID)

    override suspend fun importLocalPlants(): LocalImportResult {
        val owner = ownerId()
        if (owner == LOCAL_USER_ID) return LocalImportResult(moved = 0, duplicatesRemoved = 0)

        val now = System.currentTimeMillis()
        val accountPlants = plantDao.getPlants(owner).associateBy { it.duplicateKey() }
        val localPlants = plantDao.getPlants(LOCAL_USER_ID)

        val idsToTransfer = mutableListOf<String>()
        var duplicates = 0

        for (local in localPlants) {
            val existing = accountPlants[local.duplicateKey()]
            if (existing == null) {
                idsToTransfer += local.id
            } else {
                // Duplikat: zostawiamy roślinę z konta, ale zachowujemy nowszą datę podlewania.
                if (local.lastWatered.isAfter(existing.lastWatered)) {
                    plantDao.upsert(existing.copy(lastWatered = local.lastWatered, updatedAt = now))
                }
                plantDao.delete(local.id, LOCAL_USER_ID)
                duplicates++
            }
        }

        val moved = if (idsToTransfer.isEmpty()) 0
        else plantDao.transferPlants(idsToTransfer, owner, now)

        return LocalImportResult(moved = moved, duplicatesRemoved = duplicates)
    }

    /** Aktualny identyfikator użytkownika (pierwsza wartość strumienia). */
    private suspend fun ownerId(): String = currentUserId.first()
}

/**
 * "Ta sama roślina" z punktu widzenia użytkownika: ta sama nazwa, gatunek i miejsce
 * (bez rozróżniania wielkości liter i spacji na brzegach).
 */
private fun PlantEntity.duplicateKey(): Triple<String, String, String> =
    Triple(name.trim().lowercase(), species.trim().lowercase(), location.trim().lowercase())