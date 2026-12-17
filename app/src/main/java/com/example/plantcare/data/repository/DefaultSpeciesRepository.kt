package com.example.plantcare.data.repository

import com.example.plantcare.data.error.DataError
import com.example.plantcare.data.local.dao.SpeciesDao
import com.example.plantcare.data.local.entity.SpeciesCacheEntity
import com.example.plantcare.data.local.entity.SpeciesLookupEntity
import com.example.plantcare.data.model.PlantCareInfo
import com.example.plantcare.data.model.SpeciesPage
import com.example.plantcare.data.remote.SpeciesDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/**
 * Repozytorium gatunków – strategia offline-first z trzema poziomami pamięci:
 *  1. RAM (najszybciej, do zamknięcia aplikacji),
 *  2. baza Room (przetrwa restart, działa bez internetu),
 *  3. API (tylko gdy danych nie ma lokalnie albo są przeterminowane).
 *
 * @param now zegar – w testach można go podmienić, żeby sprawdzić przeterminowanie danych.
 */
class DefaultSpeciesRepository(
    private val dataSource: SpeciesDataSource,
    private val speciesDao: SpeciesDao,
    private val now: () -> Long = System::currentTimeMillis
) : SpeciesRepository {

    private data class SearchKey(val query: String, val page: Int)

    // ---- poziom 1: pamięć RAM ----
    private val mutex = Mutex()
    private val searchCache = mutableMapOf<SearchKey, SpeciesPage>()
    private val detailsCache = mutableMapOf<Int, PlantCareInfo>()
    private val speciesIdByName = mutableMapOf<String, Int>()
    private val unknownNames = mutableSetOf<String>()

    /** Parser do zapisu PlantCareInfo w bazie; ignoreUnknownKeys – odporność na zmiany modelu. */
    private val json = Json { ignoreUnknownKeys = true }

    // ------------------------------------------------------------------
    //  Wyszukiwanie (wymaga internetu; wyniki tylko w RAM)
    // ------------------------------------------------------------------

    override suspend fun searchSpecies(query: String, page: Int): SpeciesPage {
        val key = SearchKey(query.trim().lowercase(), page)
        mutex.withLock { searchCache[key] }?.let { cached -> return cached }

        val result = dataSource.searchSpecies(query.trim(), page)
        mutex.withLock { searchCache[key] = result }
        return result
    }

    // ------------------------------------------------------------------
    //  Szczegóły gatunku: RAM → baza → API
    // ------------------------------------------------------------------

    override suspend fun getSpeciesDetails(speciesId: Int, forceRefresh: Boolean): PlantCareInfo {
        if (!forceRefresh) {
            // ① RAM
            mutex.withLock { detailsCache[speciesId] }?.let { cached -> return cached }

            // ② Baza
            val stored = speciesDao.getDetails(speciesId)
            val storedInfo = stored?.let { decode(it.json) }
            if (stored != null && storedInfo != null) {
                val isFresh = now() - stored.fetchedAt < DETAILS_TTL_MS
                if (isFresh) {
                    rememberInMemory(speciesId, storedInfo)
                    return storedInfo
                }
                // Przeterminowane → próbujemy odświeżyć; gdy się nie uda, zwracamy stare dane.
                return try {
                    fetchAndStore(speciesId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: DataError) {
                    rememberInMemory(speciesId, storedInfo)
                    storedInfo
                }
            }
        }

        // ③ API
        return fetchAndStore(speciesId)
    }

    // ------------------------------------------------------------------
    //  Gatunek po nazwie łacińskiej: RAM → baza → API
    // ------------------------------------------------------------------

    override suspend fun findCareInfo(scientificName: String): PlantCareInfo? {
        val name = scientificName.trim()
        if (name.isEmpty()) return null
        val key = name.lowercase()

        // ① RAM
        mutex.withLock { speciesIdByName[key] }?.let { id -> return getSpeciesDetails(id) }
        if (mutex.withLock { key in unknownNames }) return null

        // ② Baza – zapamiętany wynik wcześniejszego wyszukiwania
        speciesDao.getLookup(key)?.let { lookup ->
            val id = lookup.speciesId
            if (id != null) {
                mutex.withLock { speciesIdByName[key] = id }
                return getSpeciesDetails(id)
            }
            // "Brak w bazie" ufamy przez 7 dni, potem sprawdzamy ponownie
            // (do bazy Perenual mogły w międzyczasie dojść nowe gatunki).
            if (now() - lookup.checkedAt < UNKNOWN_TTL_MS) {
                mutex.withLock { unknownNames += key }
                return null
            }
        }

        // ③ API – wyszukiwanie po pełnej nazwie, a potem po rodzaju
        var candidates = searchSpecies(name).items
            .filter { it.scientificName.startsWith(name, ignoreCase = true) }

        if (candidates.isEmpty()) {
            val genus = name.substringBefore(' ')
            if (genus != name) {
                candidates = searchSpecies(genus).items
                    .filter {
                        it.scientificName.startsWith("$genus ", ignoreCase = true) ||
                                it.scientificName.equals(genus, ignoreCase = true)
                    }
            }
        }

        if (candidates.isEmpty()) {
            rememberUnknown(key)
            return null
        }

        val best = candidates.firstOrNull { !it.isPremiumOnly && it.scientificName.equals(name, ignoreCase = true) }
            ?: candidates.firstOrNull { !it.isPremiumOnly }
            ?: throw DataError.PremiumOnly()

        rememberLookup(key, best.id)
        return getSpeciesDetails(best.id)
    }

    // ------------------------------------------------------------------
    //  Funkcje pomocnicze
    // ------------------------------------------------------------------

    /** Pobiera z API i zapisuje na obu poziomach (baza + RAM). */
    private suspend fun fetchAndStore(speciesId: Int): PlantCareInfo {
        val info = dataSource.getSpeciesDetails(speciesId)
        speciesDao.upsertDetails(
            SpeciesCacheEntity(
                speciesId = speciesId,
                json = json.encodeToString(PlantCareInfo.serializer(), info),
                fetchedAt = now()
            )
        )
        rememberInMemory(speciesId, info)
        return info
    }

    private suspend fun rememberInMemory(speciesId: Int, info: PlantCareInfo) {
        mutex.withLock { detailsCache[speciesId] = info }
    }

    private suspend fun rememberLookup(key: String, speciesId: Int) {
        mutex.withLock { speciesIdByName[key] = speciesId }
        speciesDao.upsertLookup(SpeciesLookupEntity(nameKey = key, speciesId = speciesId, checkedAt = now()))
    }

    private suspend fun rememberUnknown(key: String) {
        mutex.withLock { unknownNames += key }
        speciesDao.upsertLookup(SpeciesLookupEntity(nameKey = key, speciesId = null, checkedAt = now()))
    }

    /** JSON z bazy → model. Uszkodzony wpis traktujemy jak brak danych. */
    private fun decode(text: String): PlantCareInfo? =
        runCatching { json.decodeFromString(PlantCareInfo.serializer(), text) }.getOrNull()

    private companion object {
        const val DAY_MS = 24L * 60 * 60 * 1000
        const val DETAILS_TTL_MS = 30 * DAY_MS    // szczegóły gatunku "świeże" przez 30 dni
        const val UNKNOWN_TTL_MS = 7 * DAY_MS     // "brak w bazie" sprawdzamy ponownie po 7 dniach
    }
}