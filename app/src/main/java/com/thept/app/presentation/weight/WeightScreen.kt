package com.thept.app.presentation.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingFlat
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.thept.app.core.theme.*
import com.thept.app.core.util.DateUtils
import com.thept.app.core.util.toOneDecimal
import com.thept.app.domain.model.WeightPrediction
import com.thept.app.presentation.components.EmptyStateView
import com.thept.app.presentation.components.GlassmorphicCard
import com.thept.app.presentation.components.ScreenTitle
import androidx.compose.ui.geometry.Offset
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightScreen(
    viewModel: WeightViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<com.thept.app.domain.model.Weight?>(null) }
    val recentWeights = remember(state.weightHistory) { state.weightHistory.asReversed() }

    Scaffold(
        containerColor = DarkBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddWeightSheet() },
                containerColor = NeonLime,
                contentColor = TextOnAccent,
                shape = CircleShape
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Log Weight")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
//                .padding(padding)
            ,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            state.error?.let { message ->
                item { Text(message, color = ErrorCoral, style = MaterialTheme.typography.bodySmall) }
            }
            // Title
            item {
                ScreenTitle("Weight", "A steady view of your progress")
            }

            // Current weight card
            item {
                GlassmorphicCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current Weight", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.currentWeight?.let { "${it.toOneDecimal()} kg" } ?: "No data",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Icon(
                            Icons.Outlined.Scale,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }

            // History range selector
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeightPeriod.entries.forEach { period ->
                        val isSelected = state.selectedPeriod == period
                        FilterChip(selected = isSelected, onClick = { viewModel.selectPeriod(period) },
                            label = { Text(period.label) })
                    }
                }
            }

            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeightFrequency.entries.forEach { frequency ->
                        val selected = state.selectedFrequency == frequency
                        FilterChip(selected = selected, onClick = { viewModel.selectFrequency(frequency) },
                            label = { Text(frequency.label) })
                    }
                }
            }

            if (state.weightHistory.isNotEmpty()) item {
                GlassmorphicCard {
                    Column {
                        Text("Progress", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("${state.weightHistory.first().date} — ${java.time.LocalDate.now()}",
                            style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                        Text("Last measurement: ${state.weightHistory.last().date}",
                            style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("${state.weightHistory.size} logs · ${state.selectedFrequency.label.lowercase()} view",
                            style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                        Spacer(Modifier.height(16.dp))
                        Text("${state.weightHistory.minOf { it.weightKg }.toOneDecimal()}–${state.weightHistory.maxOf { it.weightKg }.toOneDecimal()} kg",
                            style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        WeightHistoryChart(state.weightHistory, state.selectedFrequency,
                            Modifier.fillMaxWidth().height(190.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(state.weightHistory.first().date.toString(), style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                            Text("Today", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                        }
                        Text("Scale trend only. Predictions are estimates based on recent entries, not medical advice.",
                            style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                    }
                }
            }

            // Prediction card
            state.prediction?.let { prediction ->
                item {
                    GlassmorphicCard(
                        backgroundColor = ElectricBlue.copy(alpha = 0.06f),
                        borderColor = ElectricBlue.copy(alpha = 0.15f)
                    ) {
                        Column {
                            Text("Weight Prediction", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val icon = when (prediction.trendDirection) {
                                    WeightPrediction.TrendDirection.LOSING -> Icons.Outlined.TrendingDown
                                    WeightPrediction.TrendDirection.GAINING -> Icons.Outlined.TrendingUp
                                    WeightPrediction.TrendDirection.STABLE -> Icons.Outlined.TrendingFlat
                                }
                                Icon(icon, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        "${prediction.targetWeight.toOneDecimal()} kg by ${DateUtils.formatShortDate(prediction.targetDate)}",
                                        style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        "Trend estimate: ${if (prediction.dailyChangeRate >= 0) "+" else ""}${(prediction.dailyChangeRate * 7).toOneDecimal()} kg/week",
                                        style = MaterialTheme.typography.bodySmall, color = TextSecondary
                                    )
                                    Text(
                                        "${prediction.confidenceLevel} confidence · short-range estimate from recent logs",
                                        style = MaterialTheme.typography.bodySmall, color = TextTertiary, fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Weight history
            item {
                Text("History", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            }

            if (state.weightHistory.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Outlined.Scale,
                        title = "No weight entries yet",
                        subtitle = "Tap + to log your first weight"
                    )
                }
            } else {
                items(recentWeights, key = { it.id }) { weight ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(GlassBackground)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "${weight.weightKg.toOneDecimal()} kg",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold, color = TextPrimary
                            )
                            if (weight.note.isNotBlank()) {
                                Text(weight.note, style = MaterialTheme.typography.bodySmall, color = TextTertiary, fontSize = 11.sp)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(DateUtils.getRelativeDateString(weight.date),
                                style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            IconButton(onClick = { pendingDelete = weight }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete weight entry from ${weight.date}", tint = TextTertiary)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    pendingDelete?.let { weight ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete weight entry?") },
            text = { Text("Remove ${weight.weightKg.toOneDecimal()} kg recorded on ${weight.date}?") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteWeight(weight.id); pendingDelete = null }) {
                    Text("Delete", color = ErrorCoral)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    // ─── Add Weight Bottom Sheet ────────────────────────────────────────
    if (state.showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.hideAddWeightSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DarkSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Text("Log Weight", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = state.addWeightValue,
                    onValueChange = { viewModel.updateAddWeightValue(it) },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime,
                        focusedLabelColor = NeonLime,
                        cursorColor = NeonLime,
                        unfocusedBorderColor = GlassBorder,
                        unfocusedLabelColor = TextSecondary
                    ),
                    isError = state.addWeightError != null
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.addWeightNote,
                    onValueChange = { viewModel.updateAddWeightNote(it) },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime,
                        focusedLabelColor = NeonLime,
                        cursorColor = NeonLime,
                        unfocusedBorderColor = GlassBorder,
                        unfocusedLabelColor = TextSecondary
                    )
                )

                state.addWeightError?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(error, color = ErrorCoral, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { viewModel.hideAddWeightSheet() }) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(enabled = !state.isSaving, onClick = { viewModel.saveWeight() }) {
                        Text(if (state.isSaving) "Saving…" else "Save", color = NeonLime, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun WeightHistoryChart(history: List<com.thept.app.domain.model.Weight>, frequency: WeightFrequency, modifier: Modifier = Modifier) {
    val ordered = remember(history) {
        history.sortedWith(compareBy<com.thept.app.domain.model.Weight>({ it.date }, { it.id }))
    }
    val firstDate = ordered.firstOrNull()?.date ?: return
    val today = java.time.LocalDate.now()
    val daysSpan = remember(firstDate, today) { java.time.temporal.ChronoUnit.DAYS.between(firstDate, today).coerceAtLeast(1) }
    val points = remember(ordered, firstDate, frequency) {
        ordered.groupBy {
            if (frequency == WeightFrequency.MONTHLY) {
                java.time.temporal.ChronoUnit.MONTHS.between(firstDate.withDayOfMonth(1), it.date.withDayOfMonth(1))
            } else {
                java.time.temporal.ChronoUnit.DAYS.between(firstDate, it.date) / frequency.stepDays.coerceAtLeast(1)
            }
        }.values.map { it.last() }.sortedBy { it.date }
    }
    val values = remember(points) { points.map { it.weightKg } }
    val minWeight = remember(values) { (values.minOrNull() ?: 0.0) - 1.0 }
    val maxWeight = remember(values) { (values.maxOrNull() ?: 1.0) + 1.0 }
    val rangeDescription = "Weight trend from ${ordered.first().date} to $today; last measurement ${ordered.last().date}; " +
        "${ordered.size} records, ranging from ${ordered.minOf { it.weightKg }.toOneDecimal()} to ${ordered.maxOf { it.weightKg }.toOneDecimal()} kilograms."
    Canvas(modifier.semantics { contentDescription = rangeDescription }) {
        if (points.isEmpty()) return@Canvas
        val min = minWeight.coerceAtLeast(0.0)
        val max = maxWeight
        val left = 12f; val right = size.width - 12f; val top = 12f; val bottom = size.height - 12f
        repeat(3) { i ->
            val y = top + (bottom - top) * i / 2f
            drawLine(GlassBorder, Offset(left, y), Offset(right, y), 1f)
        }
        val path = Path()
        points.forEachIndexed { i, point ->
            val x = left + (right - left) * (java.time.temporal.ChronoUnit.DAYS.between(firstDate, point.date).toFloat() / daysSpan)
            val y = bottom - ((point.weightKg - min) / (max - min) * (bottom - top)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, ElectricBlue, style = Stroke(width = 4f))
        points.forEachIndexed { i, point ->
            val x = left + (right - left) * (java.time.temporal.ChronoUnit.DAYS.between(firstDate, point.date).toFloat() / daysSpan)
            val y = bottom - ((point.weightKg - min) / (max - min) * (bottom - top)).toFloat()
            drawCircle(NeonLime, radius = 4f, center = Offset(x, y))
        }
    }
}
