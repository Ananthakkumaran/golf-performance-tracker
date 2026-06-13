package com.rapsodo.golftracker.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.rapsodo.golftracker.domain.model.Player


enum class PlayerTier(
    val label: String,
    val description: String,
    val emoji: String
) {
    GOLD(label = "Elite", description = "Top performer", emoji = "🥇"),
    SILVER(label = "Good", description = "Strong performer", emoji = "🥈"),
    BRONZE(label = "Rising", description = "Improving player", emoji = "🥉"),
    NONE(label = "", description = "", emoji = "")
}

fun getPlayerTier(player: Player, rank: Int): PlayerTier {
    return when (rank) {
        1 -> PlayerTier.GOLD
        2 -> PlayerTier.SILVER
        3 -> PlayerTier.BRONZE
        else -> PlayerTier.NONE
    }
}


@Composable
fun tierBadgeColor(tier: PlayerTier): Color {
    return when (tier) {
        PlayerTier.GOLD -> Color(0xFFFFD700)
        PlayerTier.SILVER -> Color(0xFFC0C0C0)
        PlayerTier.BRONZE -> Color(0xFFCD7F32)
        PlayerTier.NONE -> Color.Transparent
    }
}

@Composable
fun tierTextColor(tier: PlayerTier): Color {
    return when (tier) {
        PlayerTier.GOLD -> Color(0xFFB8860B)
        PlayerTier.SILVER -> Color(0xFF808080)
        PlayerTier.BRONZE -> Color(0xFF8B4513)
        PlayerTier.NONE -> Color.Transparent
    }
}

@Composable
fun tierGradientStart(tier: PlayerTier): Color {
    return when (tier) {
        PlayerTier.GOLD -> Color(0xFFFFD700)
        PlayerTier.SILVER -> Color(0xFFB0BEC5)
        PlayerTier.BRONZE -> Color(0xFFBC8F50)
        PlayerTier.NONE -> Color.Transparent
    }
}

@Composable
fun tierGradientEnd(tier: PlayerTier): Color {
    return when (tier) {
        PlayerTier.GOLD -> Color(0xFFFFA000)
        PlayerTier.SILVER -> Color(0xFF78909C)
        PlayerTier.BRONZE -> Color(0xFF8D6E63)
        PlayerTier.NONE -> Color.Transparent
    }
}

@Composable
fun tierStars(tier: PlayerTier): String {
    return when (tier) {
        PlayerTier.GOLD -> "★★★"
        PlayerTier.SILVER -> "★★"
        PlayerTier.BRONZE -> "★"
        PlayerTier.NONE -> ""
    }
}