package com.rapsodo.golftracker.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsGolf
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class ClubTypeStyle(
    val icon: ImageVector,
    val lightColor: Color,
    val darkColor: Color
) {
    @Composable
    fun color(): Color {
        return if (androidx.compose.foundation.isSystemInDarkTheme()) darkColor
        else lightColor
    }
}

fun getClubTypeStyle(clubType: String): ClubTypeStyle {
    return when (clubType) {
        "Driver" -> ClubTypeStyle(
            icon = Icons.Default.SportsCricket,
            lightColor = Color(0xFF185FA5),
            darkColor = Color(0xFF85B7EB)
        )

        "Wood" -> ClubTypeStyle(
            icon = Icons.Default.Forest,
            lightColor = Color(0xFF2E7D32),
            darkColor = Color(0xFF81C784)
        )

        "Hybrid" -> ClubTypeStyle(
            icon = Icons.Default.MergeType,
            lightColor = Color(0xFF993C1D),
            darkColor = Color(0xFFF0997B)
        )

        "Iron" -> ClubTypeStyle(
            icon = Icons.Default.Hardware,
            lightColor = Color(0xFF534AB7),
            darkColor = Color(0xFFAFA9EC)
        )

        "Wedge" -> ClubTypeStyle(
            icon = Icons.Default.Upgrade,
            lightColor = Color(0xFF3B6D11),
            darkColor = Color(0xFF97C459)
        )

        "Putter" -> ClubTypeStyle(
            icon = Icons.Default.LinearScale,
            lightColor = Color(0xFF854F0B),
            darkColor = Color(0xFFFAC775)
        )

        else -> ClubTypeStyle(
            icon = Icons.Default.SportsGolf,
            lightColor = Color(0xFF534AB7),
            darkColor = Color(0xFFAFA9EC)
        )
    }
}