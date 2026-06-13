package com.rapsodo.golftracker.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.rapsodo.golftracker.data.local.dao.PlayerDao
import com.rapsodo.golftracker.data.local.dao.ShotDao
import com.rapsodo.golftracker.data.mapper.toDomain
import com.rapsodo.golftracker.data.mapper.toEntity
import com.rapsodo.golftracker.data.remote.api.GolfApiService
import com.rapsodo.golftracker.data.remote.paging.PlayerPagingSource
import com.rapsodo.golftracker.domain.model.Player
import com.rapsodo.golftracker.domain.model.Shot
import com.rapsodo.golftracker.domain.repository.GolfRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject

class GolfRepositoryImpl @Inject constructor(
    private val api: GolfApiService,
    private val playerDao: PlayerDao,
    private val shotDao: ShotDao
) : GolfRepository {

    // --- Players ---

    override fun getPagedPlayers(
        searchQuery: String,
        clubFilter: String?
    ): Flow<PagingData<Player>> {
        return Pager(
            config = PagingConfig(
                pageSize = 8,
                prefetchDistance = 2,
                enablePlaceholders = false,
                initialLoadSize = 8
            ),
            pagingSourceFactory = {
                PlayerPagingSource(
                    api = api,
                    playerDao = playerDao,
                    searchQuery = searchQuery,
                    clubFilter = clubFilter
                )
            }
        ).flow
    }

    // In GolfRepositoryImpl.kt
    override fun getPlayers(): Flow<List<Player>> {
        return playerDao.getAllPlayers().map { entities ->
            entities
                .map { it.toDomain() }
                .sortedByDescending { player ->
                    val normSpeed = player.avgBallSpeed / 200.0
                    val normLaunch = player.avgLaunchAngle / 30.0
                    val normCarry = player.avgCarryDistance / 350.0
                    val normSpin = player.avgSpinRate / 5000.0
                    (normSpeed + normLaunch + normCarry + normSpin) / 4.0
                }
        }
    }

    override fun getPlayerById(id: String): Flow<Player?> {
        return playerDao.getPlayerById(id).map { it?.toDomain() }
    }

    override fun searchPlayers(query: String): Flow<List<Player>> {
        return playerDao.searchPlayers(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // --- Shots ---

    override fun getShotsForPlayer(playerId: String): Flow<List<Shot>> {
        return shotDao.getShotsForPlayer(playerId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // --- Sync (network → local cache) ---

    override suspend fun syncPlayers() {
        try {
            val remote = api.getPlayers()
            val entities = remote.map { it.toEntity() }
            playerDao.upsertPlayers(entities)
            Timber.d("Synced ${entities.size} players")
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync players")
            // Silently fail — Room data will be served from cache
        }
    }

    override suspend fun syncShotsForPlayer(playerId: String) {
        try {
            val remote = api.getShotsForPlayer(playerId)
            val entities = remote.map { it.toEntity(playerId) }
            shotDao.upsertShots(entities)
            Timber.d("Synced ${entities.size} shots for player $playerId")
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync shots for player $playerId")
        }
    }


}