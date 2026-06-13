package com.rapsodo.golftracker.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PremiumLoader(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    message: String = "Loading..."
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loader")

    // Main rotation
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing)
        ),
        label = "rotation"
    )

    // Secondary rotation — opposite direction, slower
    val rotation2 by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing)
        ),
        label = "rotation2"
    )

    // Pulse alpha
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.primaryContainer
    val tertiaryColor = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {

            Canvas(modifier = Modifier.size(size)) {
                val strokeWidth = size.toPx() * 0.08f
                val padding = strokeWidth * 1.5f

                // Outer track
                drawArc(
                    color = tertiaryColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(
                        width = strokeWidth,
                        cap = StrokeCap.Round
                    )
                )

                // Outer arc — primary color
                drawArc(
                    color = primaryColor,
                    startAngle = rotation,
                    sweepAngle = 240f,
                    useCenter = false,
                    style = Stroke(
                        width = strokeWidth,
                        cap = StrokeCap.Round
                    )
                )

                // Middle track
                drawArc(
                    color = tertiaryColor.copy(alpha = 0.5f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(
                        padding * 2, padding * 2
                    ),
                    size = androidx.compose.ui.geometry.Size(
                        this.size.width - padding * 4,
                        this.size.height - padding * 4
                    ),
                    style = Stroke(
                        width = strokeWidth * 0.7f,
                        cap = StrokeCap.Round
                    )
                )

                // Middle arc — secondary color opposite direction
                drawArc(
                    color = secondaryColor,
                    startAngle = rotation2,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(
                        padding * 2, padding * 2
                    ),
                    size = androidx.compose.ui.geometry.Size(
                        this.size.width - padding * 4,
                        this.size.height - padding * 4
                    ),
                    style = Stroke(
                        width = strokeWidth * 0.7f,
                        cap = StrokeCap.Round
                    )
                )

                // Center dot — pulsing
                drawCircle(
                    color = primaryColor.copy(alpha = alpha),
                    radius = strokeWidth * 0.8f
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp
        )
    }
}

@Composable
fun FullScreenLoader(message: String = "Loading...") {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
        contentAlignment = Alignment.Center
    ) {
        PremiumLoader(message = message)
    }
}