package com.rapsodo.golftracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.rapsodo.golftracker.data.local.entity.ShotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShotDao {

    @Query("SELECT * FROM shots WHERE playerId = :playerId ORDER BY shotDate DESC")
    fun getShotsForPlayer(playerId: String): Flow<List<ShotEntity>>

    @Upsert
    suspend fun upsertShots(shots: List<ShotEntity>)

    @Query("DELETE FROM shots WHERE playerId = :playerId")
    suspend fun clearShotsForPlayer(playerId: String)

    @Query("DELETE FROM shots")
    suspend fun clearAll()
}