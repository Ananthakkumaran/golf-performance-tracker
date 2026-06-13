package com.rapsodo.golftracker.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rapsodo.golftracker.domain.model.Player
import com.rapsodo.golftracker.domain.model.Shot
import com.rapsodo.golftracker.domain.repository.GolfRepository
import com.rapsodo.golftracker.ui.utils.NetworkConnectivityObserver
import com.rapsodo.golftracker.ui.utils.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class PlayerDetailUiState(
    val player: Player? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PlayerDetailViewModel @Inject constructor(
    private val repository: GolfRepository,
    private val networkObserver: NetworkConnectivityObserver,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val playerId: String = checkNotNull(savedStateHandle["playerId"])
    val rank: Int = savedStateHandle["rank"] ?: 0

    private val _uiState = MutableStateFlow(PlayerDetailUiState())
    val uiState: StateFlow<PlayerDetailUiState> = _uiState.asStateFlow()

    // Shots flow directly here — no separate ViewModel needed
    val shots: StateFlow<List<Shot>> = repository
        .getShotsForPlayer(playerId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        observePlayer()
        observeNetwork()
        syncShots()
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            networkObserver.networkStatus.collect { status ->
                if (status == NetworkStatus.Available) {
                    syncShots() // ← auto sync when connected
                }
            }
        }
    }

    private fun observePlayer() {
        viewModelScope.launch {
            repository.getPlayerById(playerId).collect { player ->
                _uiState.update { it.copy(player = player) }
            }
        }
    }

    fun syncShots() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.syncShotsForPlayer(playerId)
            } catch (e: Exception) {
                Timber.e(e, "Failed to sync shots")
                _uiState.update { it.copy(error = "Failed to refresh shots.") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}