package com.rapsodo.golftracker.data.mapper

import com.rapsodo.golftracker.data.local.entity.ShotEntity
import com.rapsodo.golftracker.data.remote.dto.ShotDto
import com.rapsodo.golftracker.domain.model.Shot

fun ShotDto.toEntity(playerId: String) = ShotEntity(
    id = id,
    playerId = playerId,
    clubType = clubType ?: "Unknown",
    ballSpeed = ballSpeed ?: 0.0,
    launchAngle = launchAngle ?: 0.0,
    carryDistance = carryDistance ?: 0.0,
    spinRate = spinRate ?: 0.0,
    smashFactor = smashFactor ?: 0.0,
    shotDate = shotDate ?: ""
)

fun ShotEntity.toDomain() = Shot(
    id = id,
    playerId = playerId,
    clubType = clubType,
    ballSpeed = ballSpeed,
    launchAngle = launchAngle,
    carryDistance = carryDistance,
    spinRate = spinRate,
    smashFactor = smashFactor,
    shotDate = shotDate
)