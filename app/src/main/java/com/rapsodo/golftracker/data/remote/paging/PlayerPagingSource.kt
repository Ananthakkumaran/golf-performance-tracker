package com.rapsodo.golftracker.data.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.rapsodo.golftracker.data.local.dao.PlayerDao
import com.rapsodo.golftracker.data.mapper.toDomain
import com.rapsodo.golftracker.data.mapper.toEntity
import com.rapsodo.golftracker.data.remote.api.GolfApiService
import com.rapsodo.golftracker.domain.model.Player
import timber.log.Timber

class PlayerPagingSource(
    private val api: GolfApiService,
    private val playerDao: PlayerDao,
    private val searchQuery: String = "",
    private val clubFilter: String? = null
) : PagingSource<Int, Player>() {

    private val seenIds = mutableSetOf<String>()

    override fun getRefreshKey(state: PagingState<Int, Player>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Player> {
        return try {
            if (params.key != null && params.key != 1) {
                return LoadResult.Page(
                    data = emptyList(),
                    prevKey = null,
                    nextKey = null
                )
            }

            // Step 1 — try API first
            val apiPlayers = try {
                api.getPlayers()
                    .map { it.toEntity().toDomain() }
                    .also {
                        // Save to Room for offline use
                        if (it.isNotEmpty()) {
                            playerDao.upsertPlayers(
                                it.map { player ->
                                    player.toEntity()
                                }
                            )
                            Timber.d("Saved ${it.size} players to Room")
                        }
                    }
            } catch (e: Exception) {
                Timber.w("API failed — loading from Room cache: ${e.message}")
                null // ← fall through to Room
            }

            // Step 2 — use API data or fall back to Room
            val allPlayers = apiPlayers
                ?: playerDao.getAllPlayersOnce()
                    .map { it.toDomain() }
                    .also {
                        Timber.d("Loaded ${it.size} players from Room cache")
                    }

            // Step 3 — sort by performance
            val sorted = allPlayers.sortedByDescending { player ->
                val normSpeed = (player.avgBallSpeed / 200.0).coerceIn(0.0, 1.0)
                val normCarry = (player.avgCarryDistance / 350.0).coerceIn(0.0, 1.0)
                (normCarry * 0.6) + (normSpeed * 0.4)
            }

            // Step 4 — assign rank
            val ranked = sorted.mapIndexed { index, player ->
                player.copy(rank = index + 1)
            }

            // Step 5 — filter
            val filtered = ranked.filter { player ->
                val isNew = !seenIds.contains(player.id)
                if (isNew) seenIds.add(player.id)
                isNew
            }.filter { player ->
                val matchesSearch = searchQuery.isBlank() ||
                        player.name.contains(searchQuery, ignoreCase = true) ||
                        player.clubType.contains(searchQuery, ignoreCase = true)
                val matchesClub = clubFilter == null ||
                        clubFilter == "All" ||
                        player.clubType == clubFilter
                matchesSearch && matchesClub
            }

            LoadResult.Page(
                data = filtered,
                prevKey = null,
                nextKey = null
            )
        } catch (e: Exception) {
            Timber.e(e, "Paging load failed completely")
            LoadResult.Error(e)
        }
    }
}

// Extension to convert Player domain back to entity for saving
private fun Player.toEntity() =
    com.rapsodo.golftracker.data.local.entity.PlayerEntity(
        id = id,
        name = name,
        avatarUrl = avatarUrl,
        country = country,
        handicap = handicap,
        clubType = clubType,
        avgBallSpeed = avgBallSpeed,
        avgLaunchAngle = avgLaunchAngle,
        avgCarryDistance = avgCarryDistance,
        avgSpinRate = avgSpinRate
    )