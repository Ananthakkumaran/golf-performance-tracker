package com.rapsodo.golftracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.rapsodo.golftracker.data.local.entity.PlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {

    // ── Flow queries (reactive) ───────────────────────────

    @Query("SELECT * FROM players ORDER BY avgCarryDistance DESC")
    fun getAllPlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE id = :id")
    fun getPlayerById(id: String): Flow<PlayerEntity?>

    @Query(
        """
        SELECT * FROM players 
        WHERE name LIKE '%' || :query || '%' 
        OR clubType LIKE '%' || :query || '%'
        ORDER BY avgCarryDistance DESC
    """
    )
    fun searchPlayers(query: String): Flow<List<PlayerEntity>>

    // ── Suspend queries (one-shot) ────────────────────────

    @Query("SELECT * FROM players ORDER BY avgCarryDistance DESC")
    suspend fun getAllPlayersOnce(): List<PlayerEntity>

    @Query(
        """
        SELECT * FROM players 
        WHERE name LIKE '%' || :query || '%' 
        OR clubType LIKE '%' || :query || '%'
        ORDER BY avgCarryDistance DESC
    """
    )
    suspend fun searchPlayersOnce(query: String): List<PlayerEntity>

    @Query(
        """
        SELECT * FROM players
        WHERE clubType = :clubType
        ORDER BY avgCarryDistance DESC
    """
    )
    suspend fun getPlayersByClubOnce(clubType: String): List<PlayerEntity>

    // ── Write operations ──────────────────────────────────

    @Upsert
    suspend fun upsertPlayers(players: List<PlayerEntity>)

    @Upsert
    suspend fun upsertPlayer(player: PlayerEntity)

    @Query("DELETE FROM players")
    suspend fun clearAll()
}