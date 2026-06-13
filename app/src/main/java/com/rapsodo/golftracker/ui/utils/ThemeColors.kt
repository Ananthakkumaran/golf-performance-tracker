package com.rapsodo.golftracker.ui.utils


import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object StatColors {
    // Ball speed — Blue
    val speedIcon
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF85B7EB) else Color(
            0xFF185FA5
        )
    val speedBg
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF0C447C) else Color(
            0xFFE3F0FC
        )

    // Launch angle — Green
    val launchIcon
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF97C459) else Color(
            0xFF3B6D11
        )
    val launchBg
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF27500A) else Color(
            0xFFEAF3DE
        )

    // Carry distance — Coral
    val carryIcon
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFFF0997B) else Color(
            0xFF993C1D
        )
    val carryBg
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF712B13) else Color(
            0xFFFAECE7
        )

    // Spin rate — Purple
    val spinIcon
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFFAFA9EC) else Color(
            0xFF534AB7
        )
    val spinBg
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF3C3489) else Color(
            0xFFEEEDFE
        )

    // Handicap — Amber
    val hcpIcon
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFFFAC775) else Color(
            0xFF854F0B
        )
    val hcpBg @Composable get() = if (isSystemInDarkTheme()) Color(0xFF633806) else Color(0xFFFAEEDA)
    val hcpText
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFFFAC775) else Color(
            0xFF854F0B
        )
}