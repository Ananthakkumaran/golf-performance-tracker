package com.rapsodo.golftracker.domain.model

data class Shot(
    val id: String,
    val playerId: String,
    val clubType: String,
    val ballSpeed: Double,
    val launchAngle: Double,
    val carryDistance: Double,
    val spinRate: Double,
    val smashFactor: Double,
    val shotDate: String
)