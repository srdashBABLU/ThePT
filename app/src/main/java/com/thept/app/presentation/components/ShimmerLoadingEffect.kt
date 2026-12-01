package com.thept.app.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.thept.app.core.theme.DarkSurfaceVariant
import com.thept.app.core.theme.GlassHighlight

/**
 * Shimmer loading placeholder with animated gradient sweep.
 */
@Composable
fun ShimmerLoadingEffect(
    modifier: Modifier = Modifier,
    widthFraction: Float = 1f,
    height: Dp = 16.dp,
    cornerRadius: Dp = 8.dp
) {
    val shimmerColors = listOf(
        DarkSurfaceVariant,
        GlassHighlight,
        DarkSurfaceVariant
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 200f, 0f),
        end = Offset(translateAnim + 200f, 0f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
    )
}

/**
 * A shimmer placeholder for a KPI card.
 */
@Composable
fun ShimmerKpiCard(modifier: Modifier = Modifier) {
    GlassmorphicCard(modifier = modifier, contentPadding = 16.dp) {
        Column {
            ShimmerLoadingEffect(height = 24.dp, widthFraction = 0.3f, cornerRadius = 12.dp)
            Spacer(modifier = Modifier.height(10.dp))
            ShimmerLoadingEffect(height = 28.dp, widthFraction = 0.6f)
            Spacer(modifier = Modifier.height(6.dp))
            ShimmerLoadingEffect(height = 14.dp, widthFraction = 0.4f)
            Spacer(modifier = Modifier.height(6.dp))
            ShimmerLoadingEffect(height = 12.dp, widthFraction = 0.35f)
        }
    }
}

/**
 * A shimmer placeholder for a list item.
 */
@Composable
fun ShimmerListItem(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        ShimmerLoadingEffect(
            modifier = Modifier.size(40.dp),
            height = 40.dp,
            widthFraction = 1f,
            cornerRadius = 20.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerLoadingEffect(height = 16.dp, widthFraction = 0.7f)
            Spacer(modifier = Modifier.height(6.dp))
            ShimmerLoadingEffect(height = 12.dp, widthFraction = 0.4f)
        }
    }
}
