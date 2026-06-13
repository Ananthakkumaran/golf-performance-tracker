package com.rapsodo.golftracker.data.mapper

import com.rapsodo.golftracker.data.local.entity.PlayerEntity
import com.rapsodo.golftracker.data.remote.dto.PlayerDto
import com.rapsodo.golftracker.domain.model.Player

fun PlayerDto.toEntity() = PlayerEntity(
    id = id,
    name = name,
    avatarUrl = avatarUrl ?: "",
    country = country ?: "Unknown",
    handicap = handicap ?: 0.0,
    clubType = clubType ?: "Driver",
    avgBallSpeed = avgBallSpeed ?: 0.0,
    avgLaunchAngle = avgLaunchAngle ?: 0.0,
    avgCarryDistance = avgCarryDistance ?: 0.0,
    avgSpinRate = avgSpinRate ?: 0.0
)

fun PlayerEntity.toDomain() = Player(
    id = id,
    name = name,
    avatarUrl = avatarUrl,
    country = country,
    handicap = handicap,
    clubType = clubType,
    avgBallSpeed = avgBallSpeed,
    avgLaunchAngle = avgLaunchAngle,
    avgCarryDistance = avgCarryDistance,
    avgSpinRate = avgSpinRate,
    rank = 0
)