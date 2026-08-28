package com.thept.app.presentation.weight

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingFlat
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thept.app.core.theme.*
import com.thept.app.core.util.DateUtils
import com.thept.app.core.util.toOneDecimal
import com.thept.app.domain.model.WeightPrediction
import com.thept.app.presentation.components.EmptyStateView
import com.thept.app.presentation.components.GlassmorphicCard
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightScreen(
    viewModel: WeightViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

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
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title
            item {
                Text(
                    text = "Weight Tracker",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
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

            // Period selector
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeightPeriod.entries.forEach { period ->
                        val isSelected = state.selectedPeriod == period
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) NeonLime.copy(alpha = 0.15f)
                                    else GlassBackground
                                )
                                .clickable { viewModel.selectPeriod(period) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = period.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) NeonLime else TextSecondary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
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
                                        "${prediction.confidenceLevel} confidence • R²=${String.format("%.2f", prediction.rSquared)}",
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
                items(state.weightHistory.reversed()) { weight ->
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
                        Text(
                            DateUtils.getRelativeDateString(weight.date),
                            style = MaterialTheme.typography.bodySmall, color = TextSecondary
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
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
                    TextButton(onClick = { viewModel.saveWeight() }) {
                        Text("Save", color = NeonLime, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
