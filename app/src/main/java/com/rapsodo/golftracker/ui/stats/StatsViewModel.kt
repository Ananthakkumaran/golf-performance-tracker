package com.rapsodo.golftracker.ui.stats

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rapsodo.golftracker.domain.model.Player
import com.rapsodo.golftracker.domain.model.Shot
import com.rapsodo.golftracker.domain.repository.GolfRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StatsUiState(
    val player: Player? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: GolfRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val playerId: String = checkNotNull(savedStateHandle["playerId"])

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    val shots: StateFlow<List<Shot>> = repository
        .getShotsForPlayer(playerId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        observePlayer()
    }

    private fun observePlayer() {
        viewModelScope.launch {
            repository.getPlayerById(playerId).collect { player ->
                _uiState.update { it.copy(player = player) }
            }
        }
    }
}