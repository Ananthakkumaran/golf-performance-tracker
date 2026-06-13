package com.rapsodo.golftracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarUrl: String,
    val country: String,
    val handicap: Double,
    val clubType: String,
    val avgBallSpeed: Double,
    val avgLaunchAngle: Double,
    val avgCarryDistance: Double,
    val avgSpinRate: Double
)