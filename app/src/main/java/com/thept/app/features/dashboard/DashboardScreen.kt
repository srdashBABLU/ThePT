package com.thept.app.features.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.FreeBreakfast
import androidx.compose.material.icons.outlined.LunchDining
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingFlat
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thept.app.core.theme.*
import com.thept.app.core.util.formatDuration
import com.thept.app.core.util.formatted
import com.thept.app.core.util.toOneDecimal
import com.thept.app.domain.model.MealType
import com.thept.app.domain.model.WeightPrediction
import com.thept.app.core.ui.components.GlassmorphicCard
import com.thept.app.core.ui.components.KpiCard
import com.thept.app.core.ui.components.ShimmerKpiCard
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = koinViewModel(),
    onNavigateToProfile: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) {
            delay(100.milliseconds)
            showContent = true
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ─── Header ─────────────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = state.greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = state.todayFormatted,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                IconButton(onClick = onNavigateToProfile) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(NeonLime.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Profile",
                            tint = NeonLime,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = showContent, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 5 })) {
                HomeCalorieHero(state.todayCalories, state.calorieGoal, state.todayProtein, state.todayCarbs, state.todayFat)
            }
        }

        // ─── KPI Cards Row ──────────────────────────────────────────────
        item {
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
            ) {
                if (state.isLoading) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ShimmerKpiCard(modifier = Modifier.weight(1f))
                        ShimmerKpiCard(modifier = Modifier.weight(1f))
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Weight KPI
                        KpiCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Filled.Scale,
                            value = state.currentWeight?.toOneDecimal() ?: "—",
                            label = "kg",
                            trendText = state.previousWeight?.let { prev ->
                                state.currentWeight?.let { curr ->
                                    val diff = curr - prev
                                    "${if (diff >= 0) "+" else ""}${diff.toOneDecimal()} kg"
                                }
                            } ?: "",
                            trendPositive = state.previousWeight?.let { prev ->
                                state.currentWeight?.let { curr -> curr < prev }
                            },
                            accentColor = ElectricBlue
                        )

                        // Exercise KPI
                        KpiCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Filled.DirectionsRun,
                            value = state.todayExerciseMinutes.formatDuration(),
                            label = "Exercise",
                            trendText = if (state.todayCaloriesBurned > 0) {
                                "-${state.todayCaloriesBurned.formatted()} kcal"
                            } else "",
                            trendPositive = if (state.todayExerciseMinutes > 0) true else null,
                            accentColor = WarmAmber
                        )
                    }
                }
            }
        }

        // ─── Weight Trend Section ───────────────────────────────────────
        item {
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
            ) {
                GlassmorphicCard {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Weight Trend",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Last 30 Days",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextTertiary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // Simple weight visualization
                        if (state.weightHistory.isNotEmpty()) {
                            WeightMiniChart(
                                weights = state.weightHistory.map { it.weightKg },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Start logging weight to see trends",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextTertiary
                                )
                            }
                        }

                        // Prediction
                        state.weightPrediction?.let { prediction ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NeonLime.copy(alpha = 0.08f))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val trendIcon = when (prediction.trendDirection) {
                                    WeightPrediction.TrendDirection.LOSING -> Icons.Outlined.TrendingDown
                                    WeightPrediction.TrendDirection.GAINING -> Icons.Outlined.TrendingUp
                                    WeightPrediction.TrendDirection.STABLE -> Icons.Outlined.TrendingFlat
                                }
                                Icon(
                                    imageVector = trendIcon,
                                    contentDescription = null,
                                    tint = NeonLime,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Predicted: ${prediction.targetWeight.toOneDecimal()} kg by ${com.thept.app.core.util.DateUtils.formatShortDate(prediction.targetDate)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonLime,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "${prediction.confidenceLevel} confidence",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextTertiary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // ─── Today's Meals ──────────────────────────────────────────────
        item {
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
            ) {
                GlassmorphicCard {
                    Column {
                        Text(
                            text = "Today's Meals",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val mealTypes = listOf(
                            Triple(MealType.BREAKFAST, "Breakfast", Icons.Outlined.FreeBreakfast),
                            Triple(MealType.LUNCH, "Lunch", Icons.Outlined.LunchDining),
                            Triple(MealType.DINNER, "Dinner", Icons.Outlined.Bedtime),
                            Triple(MealType.SNACK, "Snacks", Icons.Outlined.Fastfood)
                        )

                        mealTypes.forEach { (type, label, icon) ->
                            val calories = state.mealCalories[type] ?: 0
                            val mealColor = when (type) {
                                MealType.BREAKFAST -> BreakfastColor
                                MealType.LUNCH -> LunchColor
                                MealType.DINNER -> DinnerColor
                                MealType.SNACK -> SnackColor
                                MealType.SUPPLEMENT -> ElectricBlue
                            }

                            MealRow(
                                icon = icon,
                                label = label,
                                calories = if (calories > 0) "$calories kcal" else "— tap to add",
                                color = mealColor,
                                hasData = calories > 0
                            )
                            if (type != MealType.SNACK) {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }

        // ─── Today's Exercises ──────────────────────────────────────────
        item {
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
            ) {
                GlassmorphicCard {
                    Column {
                        Text(
                            text = "Today's Exercises",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (state.todayExercises.isEmpty()) {
                            Text(
                                text = "No exercises logged yet today",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextTertiary,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            state.todayExercises.take(5).forEach { exercise ->
                                val catColor = when (exercise.category) {
                                    com.thept.app.domain.model.ExerciseCategory.CARDIO -> CardioColor
                                    com.thept.app.domain.model.ExerciseCategory.STRENGTH -> StrengthColor
                                    com.thept.app.domain.model.ExerciseCategory.FLEXIBILITY -> FlexibilityColor
                                    com.thept.app.domain.model.ExerciseCategory.SPORTS -> SportsColor
                                }
                                ExerciseMiniRow(
                                    name = exercise.name,
                                    duration = exercise.durationMinutes.formatDuration(),
                                    calories = "${exercise.caloriesBurned} kcal",
                                    color = catColor,
                                    setsReps = if (exercise.sets != null && exercise.reps != null) {
                                        "${exercise.sets}x${exercise.reps}"
                                    } else null
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }

        // ─── Weekly Summary Bar ─────────────────────────────────────────
        item {
            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
            ) {
                GlassmorphicCard(
                    backgroundColor = NeonLime.copy(alpha = 0.06f),
                    borderColor = NeonLime.copy(alpha = 0.15f)
                ) {
                    Column {
                        Text(
                            text = "Weekly Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SummaryStatItem(
                                label = "Avg Calories",
                                value = if (state.weeklyAvgCalories > 0) {
                                    state.weeklyAvgCalories.formatted()
                                } else "—"
                            )
                            SummaryStatItem(
                                label = "Avg Exercise",
                                value = state.weeklySummary?.averageMinutesPerDay?.toInt()?.formatDuration()
                                    ?: "—"
                            )
                            SummaryStatItem(
                                label = "Weight Δ",
                                value = state.weeklyWeightChange?.let {
                                    "${if (it >= 0) "+" else ""}${it.toOneDecimal()} kg"
                                } ?: "—"
                            )
                        }
                    }
                }
            }
        }

        // Bottom spacing for nav bar
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

// ─── Sub-composables ────────────────────────────────────────────────────────

@Composable
private fun HomeCalorieHero(calories: Int, goal: Int, protein: Double, carbs: Double, fat: Double) {
    val progress = if (goal > 0) (calories.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val remaining = goal - calories
    GlassmorphicCard(backgroundColor = NeonLime, borderColor = NeonLime, contentPadding = 20.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("TODAY'S NUTRITION", style = MaterialTheme.typography.labelSmall, color = TextOnAccent.copy(alpha = .76f), letterSpacing = 1.1.sp)
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(calories.formatted(), style = MaterialTheme.typography.displaySmall, color = TextOnAccent, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(7.dp))
                        Text("/ ${goal.formatted()} kcal", style = MaterialTheme.typography.bodyMedium, color = TextOnAccent.copy(alpha = .78f), modifier = Modifier.padding(bottom = 6.dp))
                    }
                }
                Box(Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = TextOnAccent, modifier = Modifier.size(23.dp))
                }
            }
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = .2f))) {
                Box(Modifier.fillMaxWidth(progress).height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = .92f)))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    when {
                        remaining > 0 -> "${remaining.formatted()} kcal remaining"
                        remaining == 0 -> "Daily goal reached"
                        else -> "${(-remaining).formatted()} kcal over goal"
                    },
                    style = MaterialTheme.typography.labelMedium, color = TextOnAccent
                )
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TextOnAccent.copy(alpha = .8f))
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .10f)).padding(horizontal = 12.dp, vertical = 10.dp)) {
                HeroMacro("Protein", "${protein.toInt()}g", Modifier.weight(1f))
                HeroMacro("Carbs", "${carbs.toInt()}g", Modifier.weight(1f))
                HeroMacro("Fat", "${fat.toInt()}g", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroMacro(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = TextOnAccent, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextOnAccent.copy(alpha = .72f))
    }
}

@Composable
private fun MealRow(
    icon: ImageVector,
    label: String,
    calories: String,
    color: Color,
    hasData: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.06f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = calories,
            style = MaterialTheme.typography.bodySmall,
            color = if (hasData) TextSecondary else TextTertiary,
            fontWeight = if (hasData) FontWeight.Medium else FontWeight.Normal,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun ExerciseMiniRow(
    name: String,
    duration: String,
    calories: String,
    color: Color,
    setsReps: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.06f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        setsReps?.let { sr ->
            Text(
                text = sr,
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = duration,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = calories,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun SummaryStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            fontSize = 11.sp
        )
    }
}

/**
 * Simple Canvas-based weight mini chart for the dashboard.
 */
@Composable
private fun WeightMiniChart(
    weights: List<Double>,
    modifier: Modifier = Modifier
) {
    if (weights.isEmpty()) return

    val minW = weights.min() - 1.0
    val maxW = weights.max() + 1.0
    val range = (maxW - minW).coerceAtLeast(1.0)

    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padding = 8f

        if (weights.size == 1) {
            drawCircle(
                color = Color(0xFF00B4D8),
                radius = 4f,
                center = androidx.compose.ui.geometry.Offset(w / 2, h / 2)
            )
            return@Canvas
        }

        val stepX = (w - padding * 2) / (weights.size - 1)

        // Draw line
        for (i in 0 until weights.size - 1) {
            val x1 = padding + i * stepX
            val y1 = padding + ((maxW - weights[i]) / range * (h - padding * 2)).toFloat()
            val x2 = padding + (i + 1) * stepX
            val y2 = padding + ((maxW - weights[i + 1]) / range * (h - padding * 2)).toFloat()

            drawLine(
                color = Color(0xFF00B4D8),
                start = androidx.compose.ui.geometry.Offset(x1, y1),
                end = androidx.compose.ui.geometry.Offset(x2, y2),
                strokeWidth = 2.5f
            )
        }

        // Draw points
        weights.forEachIndexed { i, weight ->
            val x = padding + i * stepX
            val y = padding + ((maxW - weight) / range * (h - padding * 2)).toFloat()
            drawCircle(
                color = Color(0xFF00B4D8),
                radius = 3.5f,
                center = androidx.compose.ui.geometry.Offset(x, y)
            )
        }
    }
}
