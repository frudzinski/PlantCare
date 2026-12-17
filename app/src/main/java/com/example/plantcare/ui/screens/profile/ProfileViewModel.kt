package com.example.plantcare.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcare.data.AppContainer
import com.example.plantcare.data.auth.AuthRepository
import com.example.plantcare.data.connectivity.ConnectivityObserver
import com.example.plantcare.data.repository.PlantRepository
import com.example.plantcare.data.session.SessionManager
import com.example.plantcare.data.session.SessionState
import com.example.plantcare.ui.common.toUiError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel profilu – łączy kilka źródło globalnego stanu w jeden widok:
 * sesję, rośliny użytkownika, rośliny lokalne i stan sieci.
 */
class ProfileViewModel(
    sessionManager: SessionManager = AppContainer.sessionManager,
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val plantRepository: PlantRepository = AppContainer.plantRepository,
    connectivityObserver: ConnectivityObserver = AppContainer.connectivityObserver
) : ViewModel() {

    /** Stan akcji wykonywanych na tym ekranie (przenoszenie roślin, komunikaty). */
    private data class ActionState(
        val isImporting: Boolean = false,
        val message: String? = null
    )

    private val actionState = MutableStateFlow(ActionState())

    val uiState: StateFlow<ProfileUiState> =
        combine(
            sessionManager.sessionState,
            plantRepository.observePlants(),
            plantRepository.observeLocalPlantsCount(),
            connectivityObserver.isOnline,
            actionState
        ) { session, plants, localCount, isOnline, action ->
            ProfileUiState(
                user = (session as? SessionState.SignedIn)?.user,
                plantsCount = plants.size,
                needsWateringCount = plants.count { it.needsWatering },
                localPlantsCount = localCount,
                isOnline = isOnline,
                isImporting = action.isImporting,
                message = action.message
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState()
        )

    fun importLocalPlants() {
        if (actionState.value.isImporting) return
        viewModelScope.launch {
            actionState.update { it.copy(isImporting = true, message = null) }
            val message = try {
                val result = plantRepository.importLocalPlants()
                buildString {
                    append("Przeniesiono rośliny na Twoje konto (liczba: ${result.moved}).")
                    if (result.duplicatesRemoved > 0) {
                        append(" Pominięto duplikaty: ${result.duplicatesRemoved}.")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "Nie udało się przenieść roślin. ${e.toUiError().message}"
            }
            actionState.update { ActionState(isImporting = false, message = message) }
        }
    }

    /** UI potwierdza, że wyświetlił komunikat – usuwamy go ze stanu. */
    fun onMessageShown() {
        actionState.update { it.copy(message = null) }
    }

    /** Wylogowanie – PlantCareApp sam pokaże ekran logowania. */
    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}