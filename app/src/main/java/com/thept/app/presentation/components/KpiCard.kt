package com.thept.app.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thept.app.core.theme.ErrorCoral
import com.thept.app.core.theme.SuccessMint

/**
 * Premium KPI card with icon, value, label, and trend indicator.
 * Features a subtle glow effect on the accent color.
 */
@Composable
fun KpiCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    trendText: String = "",
    trendPositive: Boolean? = null, // null = neutral, true = positive, false = negative
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null
) {
    val glowAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        glowAlpha.animateTo(
            targetValue = 0.15f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    GlassmorphicCard(
        modifier = modifier
            .drawBehind {
                // Subtle glow effect at the top
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = glowAlpha.value),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.6f
                    ),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
            },
        contentPadding = 14.dp
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Icon
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Value
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 22.sp
            )

            // Label
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )

            // Trend indicator
            if (trendText.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                val trendColor = when (trendPositive) {
                    true -> SuccessMint
                    false -> ErrorCoral
                    null -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = trendText,
                    style = MaterialTheme.typography.labelSmall,
                    color = trendColor,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                )
            }
        }
    }
}
