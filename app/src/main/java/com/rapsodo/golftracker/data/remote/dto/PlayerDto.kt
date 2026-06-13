package com.rapsodo.golftracker.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PlayerDto(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "avatarUrl") val avatarUrl: String?,
    @Json(name = "country") val country: String?,
    @Json(name = "handicap") val handicap: Double?,
    @Json(name = "clubType") val clubType: String?,
    @Json(name = "avgBallSpeed") val avgBallSpeed: Double?,
    @Json(name = "avgLaunchAngle") val avgLaunchAngle: Double?,
    @Json(name = "avgCarryDistance") val avgCarryDistance: Double?,
    @Json(name = "avgSpinRate") val avgSpinRate: Double?
)