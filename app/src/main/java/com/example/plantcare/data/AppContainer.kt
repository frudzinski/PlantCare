package com.example.plantcare.data

import android.content.Context
import com.example.plantcare.data.connectivity.AndroidConnectivityObserver
import com.example.plantcare.data.connectivity.ConnectivityObserver
import com.example.plantcare.data.remote.PerenualRemoteDataSource
import com.example.plantcare.data.remote.SpeciesDataSource
import com.example.plantcare.data.remote.fake.FakeSpeciesDataSource
import com.example.plantcare.data.repository.DefaultSpeciesRepository
import com.example.plantcare.data.repository.PlantRepository
import com.example.plantcare.data.repository.SpeciesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import com.example.plantcare.data.local.PlantCareDatabase
import com.example.plantcare.data.repository.RoomPlantRepository
import com.example.plantcare.data.session.SessionManager
import com.example.plantcare.data.session.currentUserId
import com.example.plantcare.data.auth.AuthRepository
import com.example.plantcare.data.auth.FirebaseAuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.example.plantcare.data.local.ImageStorage

/**
 * Prosty kontener zależności (ręczne Dependency Injection).
 * Jedyne miejsce, w którym wybieramy konkretne implementacje.
 */
object AppContainer {

    /**
     * true  – przykładowe dane gatunków (bez zużywania limitu API),
     * false – prawdziwe Perenual API.
     */
    private const val USE_FAKE_SPECIES_API = false

    private lateinit var appContext: Context

    /** Zakres korutyn żyjący tak długo jak aplikacja. */
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Wywoływane raz, w PlantCareApplication.onCreate(). */
    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    /** Stan połączenia z internetem (obserwowany w całej aplikacji). */
    val connectivityObserver: ConnectivityObserver by lazy {
        AndroidConnectivityObserver(appContext, applicationScope)
    }

    /** Logowanie Firebase – jeden obiekt w dwóch rolach. */
    private val firebaseAuthRepository: FirebaseAuthRepository by lazy {
        FirebaseAuthRepository(FirebaseAuth.getInstance())
    }

    /** Operacje na koncie (ekran logowania). */
    val authRepository: AuthRepository
        get() = firebaseAuthRepository

    /** Globalny stan sesji (reszta aplikacji). */
    val sessionManager: SessionManager
        get() = firebaseAuthRepository

    /** Rośliny użytkownika (w kolejnym etapie: Room). */
    val database: PlantCareDatabase by lazy {
        PlantCareDatabase.create(appContext)
    }

    /** Zdjęcia roślin w prywatnym katalogu aplikacji. */
    val imageStorage: ImageStorage by lazy {
        ImageStorage(appContext)
    }

    /** Rośliny użytkownika – zapisywane w Room (działają offline). */
    val plantRepository: PlantRepository by lazy {
        RoomPlantRepository(
            plantDao = database.plantDao(),
            currentUserId = sessionManager.currentUserId
        )
    }

    /** Baza wiedzy o gatunkach (Perenual API lub dane przykładowe) z cache. */
    val speciesRepository: SpeciesRepository by lazy {
        val dataSource: SpeciesDataSource =
            if (USE_FAKE_SPECIES_API) {
                // Fałszywe źródło reaguje na prawdziwy stan sieci telefonu.
                FakeSpeciesDataSource(isOnline = { connectivityObserver.isOnline.value })
                // Test innych błędów, np.:
                // FakeSpeciesDataSource(simulatedError = { DataError.RateLimited() })
            } else {
                PerenualRemoteDataSource()
            }
        DefaultSpeciesRepository(
            dataSource = dataSource,
            speciesDao = database.speciesDao()
        )
    }
}