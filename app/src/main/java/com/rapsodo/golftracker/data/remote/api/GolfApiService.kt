package com.rapsodo.golftracker.data.remote.api

import com.rapsodo.golftracker.data.remote.dto.PlayerDto
import com.rapsodo.golftracker.data.remote.dto.ShotDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GolfApiService {

    @GET("players")
    suspend fun getPlayers(): List<PlayerDto>

    @GET("players/{id}")
    suspend fun getPlayerById(
        @Path("id") id: String
    ): PlayerDto

    @GET("players/{id}/shots")
    suspend fun getShotsForPlayer(
        @Path("id") playerId: String
    ): List<ShotDto>

    @GET("players")
    suspend fun getPlayersPaged(
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): List<PlayerDto>
}