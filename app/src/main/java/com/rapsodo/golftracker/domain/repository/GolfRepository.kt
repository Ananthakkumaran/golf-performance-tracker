package com.rapsodo.golftracker.domain.repository

import androidx.paging.PagingData
import com.rapsodo.golftracker.domain.model.Player
import com.rapsodo.golftracker.domain.model.Shot
import kotlinx.coroutines.flow.Flow

interface GolfRepository {

    fun getPlayers(): Flow<List<Player>>

    fun getPlayerById(id: String): Flow<Player?>

    fun searchPlayers(query: String): Flow<List<Player>>

    fun getShotsForPlayer(playerId: String): Flow<List<Shot>>

    suspend fun syncPlayers()

    suspend fun syncShotsForPlayer(playerId: String)


    fun getPagedPlayers(
        searchQuery: String = "",
        clubFilter: String? = null
    ): Flow<PagingData<Player>>
}