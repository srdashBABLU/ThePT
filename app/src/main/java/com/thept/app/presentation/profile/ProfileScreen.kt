package com.thept.app.presentation.profile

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thept.app.core.theme.*
import com.thept.app.core.util.formatted
import com.thept.app.core.util.toOneDecimal
import com.thept.app.domain.model.ActivityLevel
import com.thept.app.domain.model.DeficitPace
import com.thept.app.domain.model.FitnessGoal
import com.thept.app.domain.model.Gender
import com.thept.app.presentation.components.GlassmorphicCard
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    onReplayOnboarding: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val p = state.profile

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ─── Header with Avatar & Edit Action ─────────────────────────────
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(ElectricBlue.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        p.name.take(2).uppercase().ifBlank { "PT" },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElectricBlue
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    p.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    "${p.age} yrs • ${p.gender.name.lowercase().replaceFirstChar { it.uppercase() }} • ${p.heightCm.toInt()} cm • ${p.currentWeightKg.toOneDecimal()} kg",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.openEditSheet() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = null,
                        tint = TextOnAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Edit Details & Targets",
                        color = TextOnAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // ─── Metabolic & Energy Calculations Card ─────────────────────────
        item {
            Text(
                "Calculated Energy & Deficit",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }

        item {
            GlassmorphicCard(
                borderColor = NeonLime.copy(alpha = 0.2f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Daily Calorie Target", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(
                                "${p.targetDailyCalories.formatted()} kcal",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeonLime
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NeonLime.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                if (p.effectiveDeficit > 0) "-${p.effectiveDeficit} kcal Deficit"
                                else if (p.effectiveDeficit < 0) "+${-p.effectiveDeficit} kcal Surplus"
                                else "Maintenance",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonLime,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider(color = GlassBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CalcStatItem(
                            label = "BMR (Mifflin)",
                            value = "${p.bmr.formatted()} kcal",
                            subtitle = "Base metabolism"
                        )
                        CalcStatItem(
                            label = "TDEE (Maintain)",
                            value = "${p.tdee.formatted()} kcal",
                            subtitle = p.activityLevel.label
                        )
                        CalcStatItem(
                            label = "BMI",
                            value = p.bmi.toOneDecimal(),
                            subtitle = p.bmiCategory
                        )
                    }

                    p.estimatedWeeksToGoal?.let { weeks ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ElectricBlue.copy(alpha = 0.08f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.Timer,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Target ${p.targetWeightKg.toOneDecimal()} kg in ~${weeks.toInt()} weeks at this pace",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // ─── Macro Targets ────────────────────────────────────────────────
        item {
            Text(
                "Daily Macro Targets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }

        item {
            GlassmorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MacroTargetItem("Protein", "${p.targetProteinGrams.toInt()}g", "${(p.targetProteinGrams * 4).toInt()} kcal", ChartProtein)
                    MacroTargetItem("Carbs", "${p.targetCarbsGrams.toInt()}g", "${(p.targetCarbsGrams * 4).toInt()} kcal", ChartCarbs)
                    MacroTargetItem("Fats", "${p.targetFatGrams.toInt()}g", "${(p.targetFatGrams * 9).toInt()} kcal", ChartFat)
                }
            }
        }

        // ─── Physical Profile Summary ─────────────────────────────────────
        item {
            Text(
                "Personal Parameters",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }

        item {
            GlassmorphicCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ParamRow(Icons.Outlined.AccessibilityNew, "Age & Gender", "${p.age} years, ${p.gender.name.lowercase().replaceFirstChar { it.uppercase() }}", ElectricBlue)
                    ParamRow(Icons.Outlined.Straighten, "Height", "${p.heightCm.toOneDecimal()} cm", InfoCyan)
                    ParamRow(Icons.Outlined.MonitorWeight, "Current Weight", "${p.currentWeightKg.toOneDecimal()} kg", NeonLime)
                    ParamRow(Icons.Outlined.TrendingDown, "Target Goal Weight", "${p.targetWeightKg.toOneDecimal()} kg", WarmAmber)
                    ParamRow(Icons.Outlined.DirectionsRun, "Activity Level", p.activityLevel.label, SuccessMint)
                    ParamRow(Icons.Outlined.FitnessCenter, "Fitness Goal", p.fitnessGoal.label, ElectricBlue)
                }
            }
        }

        // ─── Settings ─────────────────────────────────────────────────────
        item {
            Text(
                "Settings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }

        item {
            WellbeingSettingsCard()
        }

        item {
            GlassmorphicCard {
                Column {
                    Text("Need a refresher?", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text("Replay the short guide to weight, nutrition and activity tracking.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = onReplayOnboarding) { Text("Replay the guided tour", color = NeonLimeVariant) }
                }
            }
        }

        item {
            Text("Your data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        }
        item {
            LocalDataExportCard()
        }

        item {
            GlassmorphicCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.padding(start = 12.dp))
                        Text("Use Metric Units (kg, cm)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    Switch(
                        checked = p.useMetric,
                        onCheckedChange = { viewModel.toggleUnits() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonLime,
                            checkedTrackColor = NeonLime.copy(alpha = 0.3f),
                            uncheckedThumbColor = TextTertiary,
                            uncheckedTrackColor = GlassBackground
                        )
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    // ─── Edit Personal Details & Calculations Sheet ─────────────────────
    if (state.isEditing) {
        val preview = state.previewProfile

        ModalBottomSheet(
            onDismissRequest = { viewModel.closeEditSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DarkSurface,
            contentColor = TextPrimary
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        "Edit Profile & Calorie Target",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        "Updates your BMR, TDEE, and daily calorie target automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                // Live Preview Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonLime.copy(alpha = 0.1f))
                            .padding(14.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Live Target: ${preview.targetDailyCalories} kcal/day", color = NeonLime, fontWeight = FontWeight.Bold)
                                Text("TDEE: ${preview.tdee} kcal", color = TextSecondary, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Deficit: -${preview.effectiveDeficit} kcal/day • Protein: ${preview.targetProteinGrams.toInt()}g • Carbs: ${preview.targetCarbsGrams.toInt()}g • Fat: ${preview.targetFatGrams.toInt()}g",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Name & Age
                item {
                    val tfColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime, focusedLabelColor = NeonLime, cursorColor = NeonLime,
                        unfocusedBorderColor = GlassBorder, unfocusedLabelColor = TextSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = state.editName,
                            onValueChange = { viewModel.updateName(it) },
                            label = { Text("Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                            colors = tfColors
                        )
                        OutlinedTextField(
                            value = state.editAge,
                            onValueChange = { viewModel.updateAge(it) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f),
                            colors = tfColors
                        )
                    }
                }

                // Gender Chips
                item {
                    Text("Gender", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Gender.entries.forEach { g ->
                            FilterChip(
                                selected = state.editGender == g,
                                onClick = { viewModel.updateGender(g) },
                                label = { Text(g.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonLime.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonLime
                                )
                            )
                        }
                    }
                }

                // Height & Current Weight & Target Weight
                item {
                    val tfColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime, focusedLabelColor = NeonLime, cursorColor = NeonLime,
                        unfocusedBorderColor = GlassBorder, unfocusedLabelColor = TextSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = state.editHeight,
                            onValueChange = { viewModel.updateHeight(it) },
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = tfColors
                        )
                        OutlinedTextField(
                            value = state.editCurrentWeight,
                            onValueChange = { viewModel.updateCurrentWeight(it) },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = tfColors
                        )
                        OutlinedTextField(
                            value = state.editTargetWeight,
                            onValueChange = { viewModel.updateTargetWeight(it) },
                            label = { Text("Goal (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = tfColors
                        )
                    }
                }

                // Fitness Goal
                item {
                    Text("Fitness Goal", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FitnessGoal.entries.forEach { goal ->
                            FilterChip(
                                selected = state.editFitnessGoal == goal,
                                onClick = { viewModel.updateFitnessGoal(goal) },
                                label = { Text(goal.label) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonLime.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonLime
                                )
                            )
                        }
                    }
                }

                // Activity Level
                item {
                    Text("Activity Level", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ActivityLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = state.editActivityLevel == lvl,
                                onClick = { viewModel.updateActivityLevel(lvl) },
                                label = {
                                    Column {
                                        Text(lvl.label, fontWeight = FontWeight.SemiBold)
                                        Text(lvl.description, fontSize = 10.sp, color = TextTertiary)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue.copy(alpha = 0.2f),
                                    selectedLabelColor = ElectricBlue
                                )
                            )
                        }
                    }
                }

                // Calorie Deficit Pace (if lose weight)
                if (state.editFitnessGoal == FitnessGoal.LOSE_WEIGHT) {
                    item {
                        Text("Suggested Calorie Deficit", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DeficitPace.entries.forEach { pace ->
                                FilterChip(
                                    selected = state.editDeficitPace == pace,
                                    onClick = { viewModel.updateDeficitPace(pace) },
                                    label = { Text(pace.label) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonLime.copy(alpha = 0.2f),
                                        selectedLabelColor = NeonLime
                                    )
                                )
                            }
                        }
                    }
                }

                state.errorMessage?.let { err ->
                    item {
                        Text(err, color = ErrorCoral, style = MaterialTheme.typography.bodySmall)
                    }
                }

                // Action Buttons
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { viewModel.closeEditSheet() }) {
                            Text("Cancel", color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.saveProfile() },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime)
                        ) {
                            Text("Save & Apply Targets", color = TextOnAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

// ─── Sub-composables ────────────────────────────────────────────────────────

@Composable
private fun CalcStatItem(label: String, value: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 11.sp)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextTertiary, fontSize = 9.sp)
    }
}

@Composable
private fun MacroTargetItem(label: String, grams: String, calories: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.height(4.dp))
        Text(grams, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 11.sp)
        Text(calories, style = MaterialTheme.typography.labelSmall, color = TextTertiary, fontSize = 10.sp)
    }
}

@Composable
private fun ParamRow(icon: ImageVector, label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
        Text(value, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, fontWeight = FontWeight.Medium)
    }
}
