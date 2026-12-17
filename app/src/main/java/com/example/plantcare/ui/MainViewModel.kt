package com.example.plantcare.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcare.data.AppContainer
import com.example.plantcare.data.connectivity.ConnectivityObserver
import com.example.plantcare.data.session.SessionManager
import com.example.plantcare.data.session.SessionState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Stan całej aplikacji – to, co dotyczy wszystkich ekranów naraz. */
data class AppUiState(
    val isOnline: Boolean,
    val session: SessionState
)

/**
 * ViewModel poziomu aplikacji (żyje tak długo jak MainActivity).
 * Łączy globalne źródła stanu w jeden obiekt dla PlantCareApp.
 */
class MainViewModel(
    connectivityObserver: ConnectivityObserver = AppContainer.connectivityObserver,
    sessionManager: SessionManager = AppContainer.sessionManager
) : ViewModel() {

    val uiState: StateFlow<AppUiState> =
        combine(
            connectivityObserver.isOnline,
            sessionManager.sessionState
        ) { isOnline, session ->
            AppUiState(isOnline = isOnline, session = session)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppUiState(
                isOnline = connectivityObserver.isOnline.value,
                session = sessionManager.sessionState.value
            )
        )
}