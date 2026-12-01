package com.thept.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thept.app.core.theme.ErrorCoral
import com.thept.app.core.theme.SuccessMint

/**
 * Compact metric card with one accent, a clear value, and optional context.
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
    val cardModifier = modifier.then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    GlassmorphicCard(
        modifier = cardModifier,
        contentPadding = 16.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(
                modifier = Modifier.clip(RoundedCornerShape(11.dp))
                    .background(accentColor.copy(alpha = 0.10f)).padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Text(text = value, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground,
                fontSize = 19.sp, maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            if (trendText.isNotBlank()) {
                val trendColor = when (trendPositive) {
                    true -> SuccessMint
                    false -> ErrorCoral
                    null -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(text = trendText, style = MaterialTheme.typography.labelSmall,
                    color = trendColor, fontWeight = FontWeight.Medium, fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}
