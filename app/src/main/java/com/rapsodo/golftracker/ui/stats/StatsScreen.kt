package com.rapsodo.golftracker.ui.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsGolf
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rapsodo.golftracker.ui.utils.StatColors
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// ── Performance tier ───────────────────────────────────────

enum class PerformanceTier(
    val label: String,
    val description: String,
    val emoji: String
) {
    STRONG(
        label = "Strong Performer",
        description = "Excellent across all metrics. Consistent and powerful shots.",
        emoji = "🏆"
    ),
    MIXED(
        label = "Mixed Performer",
        description = "Good in some areas but room to improve in others.",
        emoji = "📈"
    ),
    WEAK(
        label = "Needs Improvement",
        description = "Several metrics are below average. Focus on fundamentals.",
        emoji = "🎯"
    )
}

// ── Screen ─────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onBackClick: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val shots by viewModel.shots.collectAsStateWithLifecycle()

    // Computed averages
    val avgSpeed = shots.map { it.ballSpeed }.average()
        .takeIf { shots.isNotEmpty() } ?: 0.0
    val avgCarry = shots.map { it.carryDistance }.average()
        .takeIf { shots.isNotEmpty() } ?: 0.0
    val avgLaunch = shots.map { it.launchAngle }.average()
        .takeIf { shots.isNotEmpty() } ?: 0.0
    val avgSpin = shots.map { it.spinRate }.average()
        .takeIf { shots.isNotEmpty() } ?: 0.0
    val avgSmash = shots.map { it.smashFactor }.average()
        .takeIf { shots.isNotEmpty() } ?: 0.0

    // Normalized 0-1
    val normSpeed = (avgSpeed / 200.0).toFloat().coerceIn(0f, 1f)
    val normLaunch = (avgLaunch / 30.0).toFloat().coerceIn(0f, 1f)
    val normCarry = (avgCarry / 350.0).toFloat().coerceIn(0f, 1f)
    val normSpin = (avgSpin / 5000.0).toFloat().coerceIn(0f, 1f)
    val normSmash = (avgSmash / 1.5).toFloat().coerceIn(0f, 1f)

    // Overall score + tier
    val overallScore = (normSpeed + normLaunch + normCarry + normSpin + normSmash) / 5f
    val performanceTier = when {
        overallScore >= 0.75f -> PerformanceTier.STRONG
        overallScore >= 0.45f -> PerformanceTier.MIXED
        else -> PerformanceTier.WEAK
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .border(
                                    width = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onBackClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = uiState.player?.name ?: "Statistics",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Performance Analytics",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) { paddingValues ->

        if (shots.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // ── Summary cards ───────────────────────────
                item {
                    SectionLabel("SUMMARY")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryCard(
                            icon = Icons.Default.Speed,
                            iconTint = StatColors.speedIcon,
                            iconBg = StatColors.speedBg,
                            value = "${avgSpeed.toInt()}",
                            label = "Avg Speed",
                            unit = "mph",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            icon = Icons.Default.GpsFixed,
                            iconTint = StatColors.carryIcon,
                            iconBg = StatColors.carryBg,
                            value = "${avgCarry.toInt()}",
                            label = "Avg Carry",
                            unit = "yds",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            icon = Icons.Default.AutoGraph,
                            iconTint = StatColors.launchIcon,
                            iconBg = StatColors.launchBg,
                            value = String.format("%.1f", avgLaunch),
                            label = "Launch",
                            unit = "°",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            icon = Icons.Default.RotateRight,
                            iconTint = StatColors.spinIcon,
                            iconBg = StatColors.spinBg,
                            value = String.format("%.2f", avgSmash),
                            label = "Smash",
                            unit = "",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ── Performance rating ──────────────────────
                item {
                    SectionLabel("PERFORMANCE RATING")
                    Spacer(modifier = Modifier.height(8.dp))
                    PerformanceRatingCard(
                        tier = performanceTier,
                        overallScore = overallScore,
                        normSpeed = normSpeed,
                        normLaunch = normLaunch,
                        normCarry = normCarry,
                        normSpin = normSpin,
                        normSmash = normSmash
                    )
                }

                // ── performance radar ──────────────────────
                item {
                    SectionLabel("PERFORMANCE RADAR")
                    Spacer(modifier = Modifier.height(8.dp))
                    StatsCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RadarChart(
                                values = listOf(
                                    normSpeed,
                                    normLaunch,
                                    normCarry,
                                    normSpin,
                                    normSmash
                                ),
                                labels = listOf(
                                    "Speed", "Launch",
                                    "Carry", "Spin", "Smash"
                                ),
                                radarColor = StatColors.speedIcon,
                                gridColor = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )

                            // Legend
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RadarLegendItem(
                                    icon = Icons.Default.Speed,
                                    iconTint = StatColors.speedIcon,
                                    iconBg = StatColors.speedBg,
                                    label = "Speed",
                                    raw = "${avgSpeed.toInt()} mph",
                                    pct = "${(normSpeed * 100).toInt()}%"
                                )
                                RadarLegendItem(
                                    icon = Icons.Default.AutoGraph,
                                    iconTint = StatColors.launchIcon,
                                    iconBg = StatColors.launchBg,
                                    label = "Launch",
                                    raw = String.format("%.1f°", avgLaunch),
                                    pct = "${(normLaunch * 100).toInt()}%"
                                )
                                RadarLegendItem(
                                    icon = Icons.Default.GpsFixed,
                                    iconTint = StatColors.carryIcon,
                                    iconBg = StatColors.carryBg,
                                    label = "Carry",
                                    raw = "${avgCarry.toInt()} yds",
                                    pct = "${(normCarry * 100).toInt()}%"
                                )
                                RadarLegendItem(
                                    icon = Icons.Default.RotateRight,
                                    iconTint = StatColors.spinIcon,
                                    iconBg = StatColors.spinBg,
                                    label = "Spin",
                                    raw = "${avgSpin.toInt()} rpm",
                                    pct = "${(normSpin * 100).toInt()}%"
                                )
                                RadarLegendItem(
                                    icon = Icons.Default.SportsGolf,
                                    iconTint = StatColors.launchIcon,
                                    iconBg = StatColors.launchBg,
                                    label = "Smash",
                                    raw = String.format("%.2f", avgSmash),
                                    pct = "${(normSmash * 100).toInt()}%"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Spin warning note
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Higher = better for all metrics except Spin. " +
                                        "Lower spin is preferred for drivers.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // ── Metric breakdown ────────────────────────
                item {
                    SectionLabel("METRIC BREAKDOWN")
                    Spacer(modifier = Modifier.height(8.dp))
                    StatsCard {
                        MetricBreakdownRow(
                            icon = Icons.Default.Speed,
                            iconTint = StatColors.speedIcon,
                            iconBg = StatColors.speedBg,
                            label = "Ball Speed",
                            value = "${avgSpeed.toInt()} mph",
                            progress = normSpeed,
                            color = StatColors.speedIcon,
                            showDivider = true
                        )
                        MetricBreakdownRow(
                            icon = Icons.Default.AutoGraph,
                            iconTint = StatColors.launchIcon,
                            iconBg = StatColors.launchBg,
                            label = "Launch Angle",
                            value = String.format("%.1f°", avgLaunch),
                            progress = normLaunch,
                            color = StatColors.launchIcon,
                            showDivider = true
                        )
                        MetricBreakdownRow(
                            icon = Icons.Default.GpsFixed,
                            iconTint = StatColors.carryIcon,
                            iconBg = StatColors.carryBg,
                            label = "Carry Distance",
                            value = "${avgCarry.toInt()} yds",
                            progress = normCarry,
                            color = StatColors.carryIcon,
                            showDivider = true
                        )
                        MetricBreakdownRow(
                            icon = Icons.Default.RotateRight,
                            iconTint = StatColors.spinIcon,
                            iconBg = StatColors.spinBg,
                            label = "Spin Rate",
                            value = "${avgSpin.toInt()} rpm",
                            progress = normSpin,
                            color = StatColors.spinIcon,
                            showDivider = true
                        )
                        MetricBreakdownRow(
                            icon = Icons.Default.SportsGolf,
                            iconTint = StatColors.launchIcon,
                            iconBg = StatColors.launchBg,
                            label = "Smash Factor",
                            value = String.format("%.2f", avgSmash),
                            progress = normSmash,
                            color = StatColors.launchIcon,
                            showDivider = false
                        )
                    }
                }

                // ── Ball speed trend ────────────────────────
                item {
                    SectionLabel("BALL SPEED TREND")
                    Spacer(modifier = Modifier.height(8.dp))
                    StatsCard {
                        LineChart(
                            values = shots.map { it.ballSpeed.toFloat() },
                            lineColor = StatColors.speedIcon,
                            fillColor = StatColors.speedBg.copy(alpha = 0.3f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Shot 1",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Min ${shots.minOf { it.ballSpeed }.toInt()}" +
                                        " · Max ${shots.maxOf { it.ballSpeed }.toInt()} mph",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Shot ${shots.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // ── Carry distance trend ────────────────────
                item {
                    SectionLabel("CARRY DISTANCE TREND")
                    Spacer(modifier = Modifier.height(8.dp))
                    StatsCard {
                        LineChart(
                            values = shots.map { it.carryDistance.toFloat() },
                            lineColor = StatColors.carryIcon,
                            fillColor = StatColors.carryBg.copy(alpha = 0.3f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Shot 1",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Min ${shots.minOf { it.carryDistance }.toInt()}" +
                                        " · Max ${shots.maxOf { it.carryDistance }.toInt()} yds",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Shot ${shots.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

// ── Components ─────────────────────────────────────────────

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun StatsCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Column { content() }
    }
}

@Composable
private fun SummaryCard(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    value: String,
    label: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp)
            )
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(10.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(iconBg, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp
                )
                if (unit.isNotEmpty()) {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 1.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PerformanceRatingCard(
    tier: PerformanceTier,
    overallScore: Float,
    normSpeed: Float,
    normLaunch: Float,
    normCarry: Float,
    normSpin: Float,
    normSmash: Float
) {
    val animScore = remember { Animatable(0f) }
    LaunchedEffect(overallScore) {
        animScore.animateTo(overallScore, animationSpec = tween(1000))
    }

    val tierColor = when (tier) {
        PerformanceTier.STRONG -> StatColors.launchIcon
        PerformanceTier.MIXED -> StatColors.speedIcon
        PerformanceTier.WEAK -> StatColors.carryIcon
    }

    val tierBg = when (tier) {
        PerformanceTier.STRONG -> StatColors.launchBg
        PerformanceTier.MIXED -> StatColors.speedBg
        PerformanceTier.WEAK -> StatColors.carryBg
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                color = tierBg,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tier.emoji,
                            fontSize = 20.sp
                        )
                    }
                    Column {
                        Text(
                            text = tier.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tier.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(180.dp),
                            lineHeight = 15.sp
                        )
                    }
                }

                // Score circle
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(52.dp)) {
                        // Track
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(
                                width = 5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )
                        // Progress
                        drawArc(
                            color = tierColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animScore.value,
                            useCenter = false,
                            style = Stroke(
                                width = 5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(overallScore * 100).toInt()}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            color = tierColor,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "/ 100",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 8.sp
                        )
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // Per metric mini scores
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Metric scores",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniScoreBadge(
                        label = "Speed",
                        score = normSpeed,
                        color = StatColors.speedIcon,
                        bg = StatColors.speedBg,
                        modifier = Modifier.weight(1f)
                    )
                    MiniScoreBadge(
                        label = "Launch",
                        score = normLaunch,
                        color = StatColors.launchIcon,
                        bg = StatColors.launchBg,
                        modifier = Modifier.weight(1f)
                    )
                    MiniScoreBadge(
                        label = "Carry",
                        score = normCarry,
                        color = StatColors.carryIcon,
                        bg = StatColors.carryBg,
                        modifier = Modifier.weight(1f)
                    )
                    MiniScoreBadge(
                        label = "Spin",
                        score = normSpin,
                        color = StatColors.spinIcon,
                        bg = StatColors.spinBg,
                        modifier = Modifier.weight(1f)
                    )
                    MiniScoreBadge(
                        label = "Smash",
                        score = normSmash,
                        color = StatColors.launchIcon,
                        bg = StatColors.launchBg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniScoreBadge(
    label: String,
    score: Float,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    val starLabel = when {
        score >= 0.75f -> "★★★"
        score >= 0.45f -> "★★"
        else -> "★"
    }

    Column(
        modifier = modifier
            .background(bg, RoundedCornerShape(10.dp))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = starLabel,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontSize = 10.sp
        )
        Text(
            text = "${(score * 100).toInt()}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = color,
            fontSize = 13.sp
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RadarLegendItem(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    raw: String,
    pct: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(iconBg, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = raw,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
        Text(
            text = pct,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = iconTint
        )
    }
}

@Composable
private fun MetricBreakdownRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String,
    progress: Float,
    color: Color,
    showDivider: Boolean
) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(progress) {
        animProgress.animateTo(progress, animationSpec = tween(800))
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(iconBg, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                ) {
                    drawRoundRect(
                        color = trackColor,
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                    drawRoundRect(
                        color = color,
                        size = Size(size.width * animProgress.value, size.height),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun RadarChart(
    values: List<Float>,
    labels: List<String>,
    radarColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier
) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        animProgress.animateTo(1f, animationSpec = tween(1000))
    }

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = min(cx, cy) * 0.65f
        val n = values.size
        val angleStep = (2 * Math.PI / n).toFloat()
        val startAngle = (-Math.PI / 2).toFloat()

        repeat(3) { ring ->
            val r = radius * (ring + 1) / 3f
            val path = Path()
            for (i in 0 until n) {
                val angle = startAngle + i * angleStep
                val x = cx + r * cos(angle)
                val y = cy + r * sin(angle)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, gridColor, style = Stroke(width = 0.5.dp.toPx()))
        }

        for (i in 0 until n) {
            val angle = startAngle + i * angleStep
            drawLine(
                color = gridColor,
                start = Offset(cx, cy),
                end = Offset(cx + radius * cos(angle), cy + radius * sin(angle)),
                strokeWidth = 0.5.dp.toPx()
            )
        }

        val dataPath = Path()
        values.forEachIndexed { i, v ->
            val angle = startAngle + i * angleStep
            val r = radius * v * animProgress.value
            val x = cx + r * cos(angle)
            val y = cy + r * sin(angle)
            if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
        }
        dataPath.close()
        drawPath(dataPath, radarColor.copy(alpha = 0.15f))
        drawPath(
            dataPath, radarColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        values.forEachIndexed { i, v ->
            val angle = startAngle + i * angleStep
            val r = radius * v * animProgress.value
            drawCircle(
                radarColor, 3.dp.toPx(),
                Offset(cx + r * cos(angle), cy + r * sin(angle))
            )
            drawCircle(
                Color.White, 1.5.dp.toPx(),
                Offset(cx + r * cos(angle), cy + r * sin(angle))
            )
        }
    }
}

@Composable
private fun LineChart(
    values: List<Float>,
    lineColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier
) {
    if (values.size < 2) return

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        animProgress.animateTo(1f, animationSpec = tween(1000))
    }

    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier) {
        val minVal = values.min()
        val maxVal = values.max()
        val range = (maxVal - minVal).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (values.size - 1)

        fun xAt(i: Int) = i * stepX
        fun yAt(v: Float) =
            size.height - ((v - minVal) / range) * size.height * 0.85f - size.height * 0.075f

        repeat(4) { i ->
            val y = size.height * (i + 1) / 5f
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.5.dp.toPx()
            )
        }

        val animCount = (values.size * animProgress.value)
            .toInt().coerceAtLeast(2).coerceAtMost(values.size)
        val animValues = values.take(animCount)

        val fillPath = Path().apply {
            moveTo(xAt(0), yAt(animValues[0]))
            animValues.forEachIndexed { i, v ->
                if (i > 0) {
                    val cpX = (xAt(i - 1) + xAt(i)) / 2f
                    cubicTo(cpX, yAt(animValues[i - 1]), cpX, yAt(v), xAt(i), yAt(v))
                }
            }
            lineTo(xAt(animValues.size - 1), size.height)
            lineTo(xAt(0), size.height)
            close()
        }
        drawPath(fillPath, fillColor)

        val linePath = Path().apply {
            moveTo(xAt(0), yAt(animValues[0]))
            animValues.forEachIndexed { i, v ->
                if (i > 0) {
                    val cpX = (xAt(i - 1) + xAt(i)) / 2f
                    cubicTo(cpX, yAt(animValues[i - 1]), cpX, yAt(v), xAt(i), yAt(v))
                }
            }
        }
        drawPath(
            linePath, lineColor,
            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        animValues.forEachIndexed { i, v ->
            drawCircle(lineColor, 3.dp.toPx(), Offset(xAt(i), yAt(v)))
            drawCircle(Color.White, 1.5.dp.toPx(), Offset(xAt(i), yAt(v)))
        }
    }
}