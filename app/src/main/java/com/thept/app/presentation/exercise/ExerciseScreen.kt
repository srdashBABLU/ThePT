package com.thept.app.presentation.exercise

import android.annotation.SuppressLint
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Button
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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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

private data class ExerciseTemplate(
    val name: String,
    val category: ExerciseCategory,
    val duration: Int,
    val guide: List<String>
)

private val exerciseTemplates = listOf(
    ExerciseTemplate("Walking", ExerciseCategory.CARDIO, 30, listOf("Stand tall, relax your shoulders, and look ahead.", "Walk at a comfortable pace. Let your arms swing naturally.", "Slow down for the final few minutes and finish with a gentle stretch.")),
    ExerciseTemplate("Running", ExerciseCategory.CARDIO, 20, listOf("Start with an easy walk and a few minutes of gentle movement.", "Run at a pace where you can keep steady, controlled breathing.", "Ease back to a walk to cool down. Stop if you feel pain or dizziness.")),
    ExerciseTemplate("Cycling", ExerciseCategory.CARDIO, 30, listOf("Adjust the seat so your knee stays slightly bent at the bottom of the pedal stroke.", "Keep a relaxed grip and pedal smoothly at a sustainable effort.", "Reduce resistance and pedal gently for a few minutes before stopping.")),
    ExerciseTemplate("Strength training", ExerciseCategory.STRENGTH, 30, listOf("Choose a manageable load and clear space around you.", "Move slowly with control, keeping your back comfortable and stable.", "Rest between sets. Stop if you feel sharp pain; technique comes first.")),
    ExerciseTemplate("Yoga", ExerciseCategory.FLEXIBILITY, 20, listOf("Begin with a comfortable standing or seated posture and breathe steadily.", "Move gently into each position without forcing your range of motion.", "Release each pose slowly and finish with a few relaxed breaths."))
)

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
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
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp).verticalScroll(rememberScrollState())) {
                Text("Log Exercise", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("Search a movement, follow its guide, then log your session.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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

                OutlinedTextField(
                    value = state.exerciseSearchQuery,
                    onValueChange = viewModel::updateExerciseSearchQuery,
                    modifier = Modifier.fillMaxWidth(), label = { Text("Find an exercise") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true, shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime, focusedLabelColor = NeonLime, cursorColor = NeonLime,
                        unfocusedBorderColor = GlassBorder, unfocusedLabelColor = TextSecondary,
                        focusedContainerColor = DarkSurface.copy(alpha = .72f), unfocusedContainerColor = DarkSurface.copy(alpha = .42f)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                val matchingRecent = state.recentExercises.filter {
                    state.exerciseSearchQuery.isBlank() || it.name.contains(state.exerciseSearchQuery.trim(), ignoreCase = true)
                }
                if (matchingRecent.isNotEmpty()) {
                    Text("Recently logged", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    matchingRecent.forEach { exercise ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(DarkSurfaceVariant), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.FitnessCenter, contentDescription = null, tint = NeonLime, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(exercise.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
                                Text("${exercise.durationMinutes} min · ${exercise.caloriesBurned} kcal last time", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                            }
                            IconButton(onClick = { viewModel.showExerciseGuide(exercise.name) }, enabled = exerciseTemplates.any { it.name.equals(exercise.name, ignoreCase = true) }) {
                                Icon(Icons.Outlined.Info, contentDescription = "Guide for ${exercise.name}", tint = ElectricBlue)
                            }
                            AssistChip(onClick = { viewModel.repeatExercise(exercise) }, label = { Text("Repeat") })
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                val matchingTemplates = exerciseTemplates.filter { it.name.contains(state.exerciseSearchQuery.trim(), ignoreCase = true) }
                matchingTemplates.forEach { template ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(template.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
                            Text("${template.category.name.lowercase().replaceFirstChar { it.uppercase() }} · ${template.duration} min", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                        }
                        IconButton(onClick = { viewModel.showExerciseGuide(template.name) }) {
                            Icon(Icons.Outlined.Info, contentDescription = "Guide for ${template.name}", tint = ElectricBlue)
                        }
                        AssistChip(onClick = { viewModel.applyExerciseTemplate(template.name, template.category, template.duration) }, label = { Text("Use") })
                    }
                }
                if (matchingTemplates.isEmpty()) Text("No matching exercises. You can enter a custom activity below.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                Text("Select an exercise to fill the form, or enter your own activity below.", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                Spacer(modifier = Modifier.height(10.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonLime, focusedLabelColor = NeonLime, cursorColor = NeonLime,
                    unfocusedBorderColor = GlassBorder, unfocusedLabelColor = TextSecondary,
                    focusedContainerColor = DarkSurface.copy(alpha = .72f), unfocusedContainerColor = DarkSurface.copy(alpha = .42f)
                )

                OutlinedTextField(value = state.addExerciseName, onValueChange = { viewModel.updateExerciseName(it) }, label = { Text("Exercise name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = fieldColors)
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state.addExerciseDuration, onValueChange = { viewModel.updateExerciseDuration(it) }, label = { Text("Duration (min)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = fieldColors)
                    OutlinedTextField(value = state.addExerciseCalories, onValueChange = {}, label = { Text("Estimated kcal") }, readOnly = true, singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = fieldColors)
                }
                Text(
                    state.currentWeightKg?.let { "Based on your ${it.toInt()} kg profile weight, activity and effort." }
                        ?: "Add your weight in Profile to calculate an estimate.",
                    style = MaterialTheme.typography.bodySmall, color = TextTertiary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Effort", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExerciseIntensity.entries.forEach { intensity ->
                        FilterChip(selected = state.addExerciseIntensity == intensity, onClick = { viewModel.updateExerciseIntensity(intensity) }, label = { Text(intensity.label) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonLime.copy(alpha = .16f), selectedLabelColor = NeonLime))
                    }
                }
                Text("Calorie burn is an estimate using standard MET values; actual results vary.", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state.addExerciseSets, onValueChange = { viewModel.updateExerciseSets(it) }, label = { Text("Sets (opt)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = fieldColors)
                    OutlinedTextField(value = state.addExerciseReps, onValueChange = { viewModel.updateExerciseReps(it) }, label = { Text("Reps (opt)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), colors = fieldColors)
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

    state.selectedGuide?.let { selected ->
        exerciseTemplates.firstOrNull { it.name == selected }?.let { template ->
            ExerciseGuideDialog(template, viewModel::hideExerciseGuide)
        }
    }
}

@Composable
private fun ExerciseGuideDialog(template: ExerciseTemplate, onDismiss: () -> Unit) {
    var step by remember(template.name) { mutableStateOf(0) }
    Dialog(onDismissRequest = onDismiss) {
        androidx.compose.material3.Surface(shape = RoundedCornerShape(28.dp), color = DarkSurface, tonalElevation = 8.dp) {
            Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(template.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("Movement guide · ${step + 1} of ${template.guide.size}", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                AnimatedContent(targetState = step, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "exercise guide step") { currentStep ->
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.Blue).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MovementIllustration(template.category)
                        Text(template.guide[currentStep], style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    }
                }
                Text("Keep the movement comfortable. Stop if you feel pain or unwell.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
                    Button(onClick = { if (step < template.guide.lastIndex) step++ else onDismiss() }) {
                        Text(if (step < template.guide.lastIndex) "Next step" else "Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun MovementIllustration(category: ExerciseCategory) {
    val motion = rememberInfiniteTransition(label = "movement demonstration")
    val phase by motion.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), repeatMode = RepeatMode.Reverse),
        label = "movement phase"
    )
    Canvas(Modifier.fillMaxWidth().height(116.dp)) {
        val centerX = size.width / 2f
        val lineWidth = 5.dp.toPx()
        val sway = phase * size.width * .07f
        val head = Offset(centerX, size.height * .16f)
        val shoulder = Offset(centerX, size.height * .33f)
        val hip = Offset(centerX, size.height * .61f)
        drawCircle(NeonLime, radius = size.minDimension * .075f, center = head)
        drawLine(NeonLime, shoulder, hip, lineWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        val arms = if (category == ExerciseCategory.FLEXIBILITY) {
            Pair(Offset(centerX - size.width * .22f, size.height * .08f), Offset(centerX + size.width * .22f, size.height * .08f))
        } else if (category == ExerciseCategory.STRENGTH) {
            Pair(Offset(centerX - size.width * .2f, size.height * .26f), Offset(centerX + size.width * .2f, size.height * .26f))
        } else {
            Pair(Offset(centerX - size.width * .19f - sway, size.height * .5f), Offset(centerX + size.width * .19f + sway, size.height * .5f))
        }
        drawLine(NeonLime, shoulder, arms.first, lineWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(NeonLime, shoulder, arms.second, lineWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        val leftFoot = Offset(centerX - size.width * .2f + sway, size.height * .96f)
        val rightFoot = Offset(centerX + size.width * .2f - sway, size.height * .96f)
        drawLine(NeonLime, hip, leftFoot, lineWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(NeonLime, hip, rightFoot, lineWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 10.sp)
    }
}
