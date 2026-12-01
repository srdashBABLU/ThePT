package com.thept.app.presentation.exercise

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thept.app.core.theme.*
import com.thept.app.core.util.formatDuration
import com.thept.app.core.util.formatted
import com.thept.app.domain.model.ExerciseCategory
import com.thept.app.domain.model.Exercise
import com.thept.app.presentation.components.EmptyStateView
import com.thept.app.presentation.components.GlassmorphicCard
import com.thept.app.presentation.components.KpiCard
import com.thept.app.presentation.components.ScreenTitle
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    viewModel: ExerciseViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<Exercise?>(null) }

    Scaffold(
        containerColor = DarkBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddExerciseSheet() },
                containerColor = NeonLime,
                contentColor = TextOnAccent,
                shape = CircleShape
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Log Exercise")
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
            item {
                ScreenTitle("Movement", "Build a routine that works for you")
            }

            // Stats row
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Timer,
                        value = state.totalMinutes.formatDuration(),
                        label = "Duration",
                        accentColor = WarmAmber
                    )
                    KpiCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.LocalFireDepartment,
                        value = state.totalCaloriesBurned.formatted(),
                        label = "Calories Burned",
                        accentColor = ErrorCoral
                    )
                }
            }

            // Category filter
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.selectedCategory == null,
                            onClick = { viewModel.selectCategory(null) },
                            label = { Text("All", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonLime.copy(alpha = 0.15f),
                                selectedLabelColor = NeonLime
                            )
                        )
                    }
                    items(ExerciseCategory.entries.toList()) { category ->
                        val catColor = when (category) {
                            ExerciseCategory.CARDIO -> CardioColor
                            ExerciseCategory.STRENGTH -> StrengthColor
                            ExerciseCategory.FLEXIBILITY -> FlexibilityColor
                            ExerciseCategory.SPORTS -> SportsColor
                        }
                        FilterChip(
                            selected = state.selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                            label = { Text(category.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = catColor.copy(alpha = 0.15f),
                                selectedLabelColor = catColor
                            )
                        )
                    }
                }
            }

            // Weekly summary
            state.weeklySummary?.let { summary ->
                item {
                    GlassmorphicCard(
                        backgroundColor = WarmAmber.copy(alpha = 0.05f),
                        borderColor = WarmAmber.copy(alpha = 0.12f)
                    ) {
                        Column {
                            Text("Weekly Activity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatColumn("Sessions", summary.totalSessions.toString())
                                StatColumn("Total Time", summary.totalMinutes.formatDuration())
                                StatColumn("Avg/Day", summary.averageMinutesPerDay.toInt().formatDuration())
                                StatColumn("Burned", "${summary.totalCaloriesBurned.formatted()} kcal")
                            }
                        }
                    }
                }
            }

            // Exercise list
            item {
                Text("Today's Exercises", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            }

            if (state.todayExercises.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Outlined.FitnessCenter,
                        title = "No exercises logged today",
                        subtitle = "Tap + to log your workout"
                    )
                }
            } else {
                items(state.todayExercises) { exercise ->
                    val catColor = when (exercise.category) {
                        ExerciseCategory.CARDIO -> CardioColor
                        ExerciseCategory.STRENGTH -> StrengthColor
                        ExerciseCategory.FLEXIBILITY -> FlexibilityColor
                        ExerciseCategory.SPORTS -> SportsColor
                    }
                    GlassmorphicCard(contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(catColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.FitnessCenter, contentDescription = null, tint = catColor, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exercise.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                Row {
                                    Text(exercise.category.name.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = catColor, fontSize = 11.sp)
                                    exercise.sets?.let { sets ->
                                        exercise.reps?.let { reps ->
                                            Text(" • ${sets}x${reps}", style = MaterialTheme.typography.labelSmall, color = TextTertiary, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(exercise.durationMinutes.formatDuration(), style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontWeight = FontWeight.Medium)
                                Text("${exercise.caloriesBurned} kcal", style = MaterialTheme.typography.labelSmall, color = ErrorCoral, fontSize = 11.sp)
                            }
                            IconButton(onClick = { pendingDelete = exercise }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete ${exercise.name}", tint = TextTertiary)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    pendingDelete?.let { exercise ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete activity?") },
            text = { Text("Remove ${exercise.name} from today’s activity log?") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteExercise(exercise.id); pendingDelete = null }) {
                    Text("Delete", color = ErrorCoral)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    // ─── Add Exercise Bottom Sheet ──────────────────────────────────────
    if (state.showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.hideAddExerciseSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DarkSurface, contentColor = TextPrimary
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text("Log Exercise", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                // Category chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExerciseCategory.entries.toList()) { category ->
                        val catColor = when (category) {
                            ExerciseCategory.CARDIO -> CardioColor
                            ExerciseCategory.STRENGTH -> StrengthColor
                            ExerciseCategory.FLEXIBILITY -> FlexibilityColor
                            ExerciseCategory.SPORTS -> SportsColor
                        }
                        FilterChip(
                            selected = state.addExerciseCategory == category,
                            onClick = { viewModel.updateExerciseCategory(category) },
                            label = { Text(category.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = catColor.copy(alpha = 0.15f), selectedLabelColor = catColor)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Text("Quick starts", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val templates = listOf(
                        Triple("Walk · 30 min", "Walking", ExerciseCategory.CARDIO to 30),
                        Triple("Run · 20 min", "Running", ExerciseCategory.CARDIO to 20),
                        Triple("Cycle · 30 min", "Cycling", ExerciseCategory.CARDIO to 30),
                        Triple("Strength · 30 min", "Strength training", ExerciseCategory.STRENGTH to 30),
                        Triple("Yoga · 20 min", "Yoga", ExerciseCategory.FLEXIBILITY to 20)
                    )
                    items(templates) { (label, name, details) ->
                        AssistChip(
                            onClick = { viewModel.applyExerciseTemplate(name, details.first, details.second) },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Choose a quick start, then adjust it. Calorie burn is optional.", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                Spacer(modifier = Modifier.height(10.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonLime, focusedLabelColor = NeonLime, cursorColor = NeonLime, unfocusedBorderColor = GlassBorder, unfocusedLabelColor = TextSecondary)

                OutlinedTextField(value = state.addExerciseName, onValueChange = { viewModel.updateExerciseName(it) }, label = { Text("Exercise name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state.addExerciseDuration, onValueChange = { viewModel.updateExerciseDuration(it) }, label = { Text("Duration (min)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
                    OutlinedTextField(value = state.addExerciseCalories, onValueChange = { viewModel.updateExerciseCalories(it) }, label = { Text("Calories burned") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state.addExerciseSets, onValueChange = { viewModel.updateExerciseSets(it) }, label = { Text("Sets (opt)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
                    OutlinedTextField(value = state.addExerciseReps, onValueChange = { viewModel.updateExerciseReps(it) }, label = { Text("Reps (opt)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), colors = fieldColors)
                }

                state.addExerciseError?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(error, color = ErrorCoral, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { viewModel.hideAddExerciseSheet() }) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(enabled = !state.isSaving, onClick = { viewModel.saveExercise() }) {
                        Text(if (state.isSaving) "Saving…" else "Save", color = NeonLime, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 10.sp)
    }
}
