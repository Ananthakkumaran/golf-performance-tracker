package com.rapsodo.golftracker.ui.players

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.rapsodo.golftracker.domain.model.Player
import com.rapsodo.golftracker.domain.repository.GolfRepository
import com.rapsodo.golftracker.ui.utils.NetworkConnectivityObserver
import com.rapsodo.golftracker.ui.utils.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject


data class PlayerListUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedClubFilter: String? = null,
    val isFilterSheetOpen: Boolean = false
)

data class PagingKey(
    val searchQuery: String = "",
    val clubFilter: String? = null,
    val refreshCount: Int = 0 // ← increment to force new pager
)

@HiltViewModel
class PlayerListViewModel @Inject constructor(
    private val repository: GolfRepository,
    private val networkObserver: NetworkConnectivityObserver
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerListUiState())
    val uiState: StateFlow<PlayerListUiState> = _uiState.asStateFlow()

    private val _pagingKey = MutableStateFlow(PagingKey())

    @OptIn(ExperimentalCoroutinesApi::class)
    val pagedPlayers: Flow<PagingData<Player>> = _pagingKey
        .flatMapLatest { key ->
            repository.getPagedPlayers(
                searchQuery = key.searchQuery,
                clubFilter = key.clubFilter
            )
        }
        .cachedIn(viewModelScope)

    val clubTypes: StateFlow<List<String>> = repository
        .getPlayers()
        .map { playerList ->
            val clubs = playerList.map { it.clubType }.distinct().sorted()
            listOf("All") + clubs
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = listOf("All")
        )

    init {
        observeNetwork()
        syncPlayers()
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            networkObserver.networkStatus.collect { status ->
                Timber.d("Network status: $status")
                if (status == NetworkStatus.Available) {
                    syncPlayers()
                }
            }
        }
    }

    fun syncPlayers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.syncPlayers()
                Timber.d("Sync complete — invalidating pager")
                // Force completely new pager instance
                _pagingKey.update {
                    it.copy(refreshCount = it.refreshCount + 1)
                }
            } catch (e: Exception) {
                Timber.e(e, "Sync failed")
                _uiState.update {
                    it.copy(error = "Failed to refresh. Showing cached data.")
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        _pagingKey.update {
            it.copy(searchQuery = query, refreshCount = it.refreshCount + 1)
        }
    }

    fun onClubFilterSelected(club: String?) {
        _uiState.update {
            it.copy(
                selectedClubFilter = club,
                isFilterSheetOpen = false
            )
        }
        _pagingKey.update {
            it.copy(
                clubFilter = club,
                refreshCount = it.refreshCount + 1
            )
        }
    }

    fun openFilterSheet() {
        _uiState.update { it.copy(isFilterSheetOpen = true) }
    }

    fun closeFilterSheet() {
        _uiState.update { it.copy(isFilterSheetOpen = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun isConnected(): Boolean = networkObserver.isConnected()
}
