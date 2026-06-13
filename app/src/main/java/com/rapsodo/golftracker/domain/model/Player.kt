package com.rapsodo.golftracker.domain.model


data class Player(
    val id: String,
    val name: String,
    val avatarUrl: String,
    val country: String,
    val handicap: Double,
    val clubType: String,
    val avgBallSpeed: Double,
    val avgLaunchAngle: Double,
    val avgCarryDistance: Double,
    val avgSpinRate: Double,
    val rank: Int = 0
)