package com.example.plantcare

import com.example.plantcare.data.error.DataError
import com.example.plantcare.data.local.dao.SpeciesDao
import com.example.plantcare.data.local.entity.SpeciesCacheEntity
import com.example.plantcare.data.local.entity.SpeciesLookupEntity
import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.SpeciesPage
import com.example.plantcare.data.remote.SpeciesDataSource
import com.example.plantcare.data.remote.fake.FakeSpeciesDataSource
import com.example.plantcare.data.repository.DefaultSpeciesRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DefaultSpeciesRepositoryTest {

    // ------------------------------------------------------------------
    //  Dublery testowe
    // ------------------------------------------------------------------

    /** Opakowanie źródła danych, które liczy, ile razy "zapytano API". */
    private class CountingDataSource(
        private val delegate: SpeciesDataSource
    ) : SpeciesDataSource {
        var searchCalls = 0
        var detailsCalls = 0

        override suspend fun searchSpecies(query: String, page: Int): SpeciesPage {
            searchCalls++
            return delegate.searchSpecies(query, page)
        }

        override suspend fun getSpeciesDetails(speciesId: Int): PlantCareInfo {
            detailsCalls++
            return delegate.getSpeciesDetails(speciesId)
        }
    }

    /** DAO w pamięci – zachowuje się jak tabele Room, ale bez Androida. */
    private class InMemorySpeciesDao : SpeciesDao {
        val details = mutableMapOf<Int, SpeciesCacheEntity>()
        val lookups = mutableMapOf<String, SpeciesLookupEntity>()

        override suspend fun getDetails(speciesId: Int) = details[speciesId]
        override suspend fun upsertDetails(entity: SpeciesCacheEntity) {
            details[entity.speciesId] = entity
        }
        override suspend fun getLookup(nameKey: String) = lookups[nameKey]
        override suspend fun upsertLookup(entity: SpeciesLookupEntity) {
            lookups[entity.nameKey] = entity
        }
        override suspend fun deleteDetailsOlderThan(olderThan: Long) {
            details.values.removeAll { it.fetchedAt < olderThan }
        }
    }

    private val dao = InMemorySpeciesDao()
    private val source = CountingDataSource(FakeSpeciesDataSource(delayMs = 0))
    private val repository = DefaultSpeciesRepository(source, dao)

    /** Nowe repozytorium na tej samej "bazie" – symuluje ponowne uruchomienie aplikacji. */
    private fun restartedRepository(
        dataSource: SpeciesDataSource,
        now: () -> Long = System::currentTimeMillis
    ) = DefaultSpeciesRepository(dataSource, dao, now)

    private val offlineSource = CountingDataSource(
        FakeSpeciesDataSource(delayMs = 0, isOnline = { false })
    )

    // ------------------------------------------------------------------
    //  Cache w pamięci (z Etapu 2)
    // ------------------------------------------------------------------

    @Test
    fun szczegolyGatunkuSaPobieraneTylkoRaz() = runBlocking {
        repository.getSpeciesDetails(1)
        repository.getSpeciesDetails(1)
        repository.getSpeciesDetails(1)

        assertEquals(1, source.detailsCalls)
    }

    @Test
    fun forceRefreshPomijaCache() = runBlocking {
        repository.getSpeciesDetails(1)
        repository.getSpeciesDetails(1, forceRefresh = true)

        assertEquals(2, source.detailsCalls)
    }

    @Test
    fun wyszukiwanieIgnorujeWielkoscLiterISpacje() = runBlocking {
        repository.searchSpecies("Monstera")
        repository.searchSpecies("  monstera ")

        assertEquals(1, source.searchCalls)
    }

    @Test
    fun findCareInfoZwracaDaneDlaDarmowegoGatunku() = runBlocking {
        val info = repository.findCareInfo("Abies alba")

        assertEquals("Abies alba", info?.scientificName)
        assertEquals(1, info?.speciesId)
    }

    @Test(expected = DataError.PremiumOnly::class)
    fun findCareInfoRzucaPremiumOnlyDlaGatunkuPremium() = runBlocking {
        repository.findCareInfo("Monstera deliciosa")
        Unit
    }

    @Test
    fun nieznanyGatunekZwracaNullIJestZapamietany() = runBlocking {
        assertNull(repository.findCareInfo("Goeppertia orbifolia"))
        assertNull(repository.findCareInfo("Goeppertia orbifolia"))

        assertEquals(2, source.searchCalls)   // nazwa + rodzaj; drugie wywołanie nie pytało "API"
    }

    @Test
    fun findCareInfoSzukaPoRodzajuGdyBrakDokladnegoGatunku() = runBlocking {
        val info = repository.findCareInfo("Spathiphyllum cochlearispathum")

        assertEquals("Spathiphyllum wallisii", info?.scientificName)
        assertEquals(2, source.searchCalls)
    }

    // ------------------------------------------------------------------
    //  Trwały cache w bazie (Etap 3)
    // ------------------------------------------------------------------

    @Test
    fun szczegolyPrzetrwajaRestartAplikacji() = runBlocking {
        repository.getSpeciesDetails(1)

        val freshSource = CountingDataSource(FakeSpeciesDataSource(delayMs = 0))
        val afterRestart = restartedRepository(freshSource)
        val info = afterRestart.getSpeciesDetails(1)

        assertEquals("Abies alba", info.scientificName)
        assertEquals(0, freshSource.detailsCalls)   // dane z bazy, bez zapytania do API
    }

    @Test
    fun szczegolyDzialajaOfflineZBazy() = runBlocking {
        repository.getSpeciesDetails(9001)          // online: zapis do bazy

        val offline = restartedRepository(offlineSource)
        val info = offline.getSpeciesDetails(9001)  // offline: odczyt z bazy

        assertEquals("Spathiphyllum wallisii", info.scientificName)
    }

    @Test
    fun wyszukiwanieGatunkuPoNazwieDzialaOfflinePoRestarcie() = runBlocking {
        repository.findCareInfo("Ficus elastica")   // online: zapis wyniku wyszukiwania

        val offline = restartedRepository(offlineSource)
        val info = offline.findCareInfo("Ficus elastica")

        assertEquals("Ficus elastica", info?.scientificName)
        assertEquals(0, offlineSource.searchCalls)  // bez wyszukiwania w API
    }

    @Test
    fun przeterminowaneDaneSaOdswiezaneZApi() = runBlocking {
        repository.getSpeciesDetails(1)

        val in31Days = System.currentTimeMillis() + 31L * 24 * 60 * 60 * 1000
        val freshSource = CountingDataSource(FakeSpeciesDataSource(delayMs = 0))
        val later = restartedRepository(freshSource, now = { in31Days })
        later.getSpeciesDetails(1)

        assertEquals(1, freshSource.detailsCalls)   // po 30 dniach – ponowne pobranie
    }

    @Test
    fun przeterminowaneDaneOfflineSaLepszeNizBlad() = runBlocking {
        repository.getSpeciesDetails(1)

        val in31Days = System.currentTimeMillis() + 31L * 24 * 60 * 60 * 1000
        val offlineLater = restartedRepository(offlineSource, now = { in31Days })
        val info = offlineLater.getSpeciesDetails(1)

        assertEquals("Abies alba", info.scientificName)   // stare dane zamiast błędu
    }
}