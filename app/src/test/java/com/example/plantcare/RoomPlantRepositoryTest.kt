package com.example.plantcare

import com.example.plantcare.data.local.LOCAL_USER_ID
import com.example.plantcare.data.local.dao.PlantDao
import com.example.plantcare.data.local.entity.PlantEntity
import com.example.plantcare.data.mock.MockPlants
import com.example.plantcare.data.repository.RoomPlantRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RoomPlantRepositoryTest {

    /** Tabela "plants" w pamięci – zachowuje się jak DAO Room, łącznie z Flow. */
    private class InMemoryPlantDao : PlantDao {
        private val table = MutableStateFlow<Map<String, PlantEntity>>(emptyMap())

        private fun ofOwner(rows: Map<String, PlantEntity>, ownerId: String) =
            rows.values.filter { it.ownerId == ownerId }.sortedBy { it.name.lowercase() }

        override fun observePlants(ownerId: String): Flow<List<PlantEntity>> =
            table.map { ofOwner(it, ownerId) }

        override suspend fun getPlants(ownerId: String) = ofOwner(table.value, ownerId)

        override fun observePlant(id: String, ownerId: String): Flow<PlantEntity?> =
            table.map { rows -> rows[id]?.takeIf { it.ownerId == ownerId } }

        override suspend fun getPlant(id: String, ownerId: String) =
            table.value[id]?.takeIf { it.ownerId == ownerId }

        override suspend fun search(ownerId: String, query: String) =
            getPlants(ownerId).filter {
                it.name.contains(query, true) || it.species.contains(query, true) || it.location.contains(query, true)
            }

        override suspend fun upsert(plant: PlantEntity) {
            table.value = table.value + (plant.id to plant)
        }

        override suspend fun upsertAll(plants: List<PlantEntity>) {
            table.value = table.value + plants.associateBy { it.id }
        }

        override suspend fun delete(id: String, ownerId: String) {
            if (table.value[id]?.ownerId == ownerId) table.value = table.value - id
        }

        override fun observeCount(ownerId: String): Flow<Int> =
            table.map { rows -> rows.values.count { it.ownerId == ownerId } }

        override suspend fun transferPlants(ids: List<String>, newOwnerId: String, updatedAt: Long): Int {
            val current = table.value
            val toChange = current.filterKeys { it in ids }
            table.value = current + toChange.mapValues { (_, p) -> p.copy(ownerId = newOwnerId, updatedAt = updatedAt) }
            return toChange.size
        }
    }

    /** Globalny stan "kto jest zalogowany" – w teście sterujemy nim ręcznie. */
    private val currentUser = MutableStateFlow(LOCAL_USER_ID)
    private val repository = RoomPlantRepository(InMemoryPlantDao(), currentUser)

    private val sampleCount = MockPlants.plants.size

    @Test
    fun uzytkownicyWidzaTylkoSwojeRosliny() = runBlocking {
        currentUser.value = "user-A"
        repository.addSamplePlants()

        currentUser.value = "user-B"

        assertTrue(repository.getPlants().isEmpty())
        assertTrue(repository.observePlants().first().isEmpty())
    }

    @Test
    fun obserwowanaListaPrzelaczaSiePoZmianieKonta() = runBlocking {
        currentUser.value = "user-A"
        repository.addSamplePlants()
        assertEquals(sampleCount, repository.observePlants().first().size)

        currentUser.value = "user-B"
        assertEquals(0, repository.observePlants().first().size)

        currentUser.value = "user-A"
        assertEquals(sampleCount, repository.observePlants().first().size)
    }

    @Test
    fun przykladoweRoslinyNieDublujaSie() = runBlocking {
        currentUser.value = "user-A"
        repository.addSamplePlants()
        repository.addSamplePlants()

        assertEquals(sampleCount, repository.getPlants().size)
    }

    @Test
    fun importPrzenosiRoslinyLokalneNaKonto() = runBlocking {
        repository.addSamplePlants()                 // jako "local"

        currentUser.value = "user-A"
        assertEquals(sampleCount, repository.observeLocalPlantsCount().first())

        val result = repository.importLocalPlants()

        assertEquals(sampleCount, result.moved)
        assertEquals(0, result.duplicatesRemoved)
        assertEquals(sampleCount, repository.getPlants().size)
        assertEquals(0, repository.observeLocalPlantsCount().first())
    }

    @Test
    fun importPomijaDuplikatyIZachowujeNowszaDatePodlewania() = runBlocking {
        // Lokalnie: przykłady, a Aloes podlany dzisiaj.
        repository.addSamplePlants()
        val localAloe = repository.getPlants().first { it.name == "Aloes" }
        repository.savePlant(localAloe.copy(lastWatered = LocalDate.now()))

        // Na koncie: te same przykłady (Aloes podlany wcześniej – data z mocków).
        currentUser.value = "user-A"
        repository.addSamplePlants()

        val result = repository.importLocalPlants()

        assertEquals(0, result.moved)
        assertEquals(sampleCount, result.duplicatesRemoved)
        assertEquals(sampleCount, repository.getPlants().size)   // brak podwójnych roślin
        assertEquals(LocalDate.now(), repository.getPlants().first { it.name == "Aloes" }.lastWatered)
    }

    @Test
    fun importDlaUzytkownikaLokalnegoNicNieRobi() = runBlocking {
        repository.addSamplePlants()

        val result = repository.importLocalPlants()   // nadal "local"

        assertEquals(0, result.moved)
        assertEquals(sampleCount, repository.getPlants().size)
    }
}