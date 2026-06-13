package com.rapsodo.golftracker.data.remote.dto


import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ShotDto(
    @Json(name = "id") val id: String,
    @Json(name = "playerId") val playerId: String?,
    @Json(name = "clubType") val clubType: String?,
    @Json(name = "ballSpeed") val ballSpeed: Double?,
    @Json(name = "launchAngle") val launchAngle: Double?,
    @Json(name = "carryDistance") val carryDistance: Double?,
    @Json(name = "spinRate") val spinRate: Double?,
    @Json(name = "smashFactor") val smashFactor: Double?,
    @Json(name = "shotDate") val shotDate: String?
)