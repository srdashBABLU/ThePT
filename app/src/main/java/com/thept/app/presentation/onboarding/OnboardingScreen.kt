package com.thept.app.presentation.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thept.app.core.theme.*
import com.thept.app.domain.model.ActivityLevel
import com.thept.app.domain.model.FitnessGoal
import com.thept.app.domain.model.Gender
import com.thept.app.domain.model.UserProfile
import com.thept.app.domain.usecase.profile.SaveUserProfileUseCase
import com.thept.app.presentation.components.GlassmorphicCard
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun OnboardingScreen(
    isFirstRun: Boolean,
    onFinish: () -> Unit,
    saveProfile: SaveUserProfileUseCase = koinInject()
) {
    val scope = rememberCoroutineScope()
    val pageCount = if (isFirstRun) 4 else 3
    var page by remember(isFirstRun) { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var targetWeight by remember { mutableStateOf("") }
    var weeklyGoal by remember { mutableStateOf("150") }
    var gender by remember { mutableStateOf(Gender.MALE) }
    var fitnessGoal by remember { mutableStateOf(FitnessGoal.LOSE_WEIGHT) }
    var activity by remember { mutableStateOf(ActivityLevel.MODERATELY_ACTIVE) }
    var formError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonLime,
        focusedLabelColor = NeonLime,
        cursorColor = NeonLime,
        unfocusedBorderColor = GlassBorder,
        unfocusedLabelColor = TextSecondary,
        focusedContainerColor = DarkSurface.copy(alpha = .72f),
        unfocusedContainerColor = DarkSurface.copy(alpha = .42f)
    )

    val pageScrollState = remember(page) { ScrollState(0) }
    BackHandler(enabled = page > 0) {
        page--
        formError = null
    }
    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).imePadding().background(DarkBackground)
            .padding(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(NeonLime), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = TextOnAccent, modifier = Modifier.size(17.dp))
                }
                Text("thePT", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onFinish) { Text(if (isFirstRun) "Skip setup" else "Close tour", color = TextSecondary) }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(pageCount) { index ->
                Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(if (index <= page) NeonLime else GlassBorder))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                when {
                    isFirstRun -> listOf("Welcome", "Your baseline", "Your goals", "Ready to begin")[page]
                    else -> listOf("Welcome", "Weight trends", "Food & movement")[page]
                },
                style = MaterialTheme.typography.labelMedium, color = TextSecondary
            )
            Text("${page + 1} of $pageCount", style = MaterialTheme.typography.labelMedium, color = NeonLimeVariant)
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(pageScrollState),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Crossfade(targetState = page, label = "onboarding-step") { step ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when {
                        step == 0 -> IntroStep()
                        isFirstRun && step == 1 -> BasicsStep(
                            name, { name = it }, age, { age = it }, height, { height = it },
                            weight, { weight = it }, gender, { gender = it }, inputColors
                        )
                        isFirstRun && step == 2 -> GoalsStep(
                            targetWeight, { targetWeight = it }, weeklyGoal, { weeklyGoal = it },
                            fitnessGoal, { fitnessGoal = it }, activity, { activity = it }, inputColors
                        )
                        isFirstRun -> ReadyStep(name, weight, targetWeight, fitnessGoal, activity)
                        step == 1 -> TourStep(
                            icon = Icons.Outlined.MonitorWeight,
                            eyebrow = "TRACK WHAT MATTERS",
                            title = "See the trend, not just the number.",
                            description = "Log weight as often as you like, compare weeks or years, and use a measured short-range estimate to understand your direction."
                        )
                        else -> TourStep(
                            icon = Icons.Outlined.Restaurant,
                            eyebrow = "EVERYDAY HABITS",
                            title = "Food, movement and mindful breaks.",
                            description = "Keep meals and supplements together, record your activity, and opt into gentle movement or evening check-in reminders when you’re ready."
                        )
            }
                }
            }
            formError?.let { Text(it, color = ErrorCoral, style = MaterialTheme.typography.bodySmall) }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (page > 0) TextButton(onClick = { page--; formError = null }) {
                Text("Back", color = TextSecondary)
            }
            Button(
            onClick = {
                formError = null
                if (page < pageCount - 1) {
                    val error = when {
                        isFirstRun && page == 1 && ((age.toIntOrNull() ?: 0) !in 13..120) -> "Enter an age from 13 to 120 to continue."
                        isFirstRun && page == 1 && (height.toDoubleOrNull()?.let { it !in 80.0..260.0 } != false) -> "Enter a height between 80 and 260 cm."
                        isFirstRun && page == 1 && (weight.toDoubleOrNull()?.let { it !in 20.0..500.0 } != false) -> "Enter a weight between 20 and 500 kg."
                        isFirstRun && page == 2 && (targetWeight.toDoubleOrNull()?.let { it !in 20.0..500.0 } != false) -> "Enter a target weight between 20 and 500 kg."
                        isFirstRun && page == 2 && (weeklyGoal.toIntOrNull()?.let { it !in 0..3000 } != false) -> "Enter a weekly target from 0 to 3,000 minutes."
                        else -> null
                    }
                    if (error != null) formError = error else page++
                } else if (isFirstRun) {
                    val profile = UserProfile(
                        name = name.trim().ifBlank { "User" },
                        age = age.toIntOrNull() ?: 26,
                        gender = gender,
                        heightCm = height.toDoubleOrNull() ?: 175.0,
                        currentWeightKg = weight.toDoubleOrNull() ?: 78.0,
                        targetWeightKg = targetWeight.toDoubleOrNull() ?: 72.0,
                        fitnessGoal = fitnessGoal,
                        activityLevel = activity,
                        weeklyExerciseGoalMinutes = weeklyGoal.toIntOrNull()?.coerceIn(0, 3000) ?: 150
                    )
                    saving = true
                    scope.launch {
                        saveProfile(profile).fold(
                            onSuccess = { onFinish() },
                            onFailure = { formError = it.message ?: "Could not save your setup." }
                        )
                        saving = false
                    }
                } else onFinish()
            },
            enabled = !saving,
            modifier = (if (page > 0) Modifier.weight(1f) else Modifier.fillMaxWidth()).height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = TextOnAccent)
            ) {
                Text(
                    when {
                        saving -> "Saving…"
                        page < pageCount - 1 -> "Continue"
                        isFirstRun -> "Create my plan"
                        else -> "Finish tour"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun IntroStep() {
    OnboardingIllustration(Icons.Outlined.FitnessCenter)
    Text("A calmer way to build healthy habits", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
    Text("Your weight, meals and movement in one thoughtful space. No account needed; your health records stay on this device.", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
    GlassmorphicCard(contentPadding = 14.dp) {
        Text("Private by default  ·  Made for everyday progress", style = MaterialTheme.typography.labelMedium, color = NeonLimeVariant)
    }
}

@Composable
private fun BasicsStep(
    name: String, onName: (String) -> Unit,
    age: String, onAge: (String) -> Unit,
    height: String, onHeight: (String) -> Unit,
    weight: String, onWeight: (String) -> Unit,
    gender: Gender, onGender: (Gender) -> Unit,
    colors: androidx.compose.material3.TextFieldColors
) {
    OnboardingIllustration(Icons.Outlined.MonitorWeight)
    Text("Start with your baseline", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
    Text("These details personalize your calorie estimates. You can change them any time in Profile.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    OutlinedTextField(name, onName, modifier = Modifier.fillMaxWidth(), label = { Text("Name (optional)") }, singleLine = true, shape = RoundedCornerShape(16.dp), colors = colors)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(age, onAge, modifier = Modifier.weight(1f), label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(16.dp), colors = colors)
        OutlinedTextField(height, onHeight, modifier = Modifier.weight(1f), label = { Text("Height (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(16.dp), colors = colors)
    }
    OutlinedTextField(weight, onWeight, modifier = Modifier.fillMaxWidth(), label = { Text("Current weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(16.dp), colors = colors)
    Text("Gender for BMR estimate", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Gender.entries.forEach { option ->
            FilterChip(selected = gender == option, onClick = { onGender(option) }, label = { Text(option.name.lowercase().replaceFirstChar { it.uppercase() }) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonLime.copy(alpha = .16f), selectedLabelColor = NeonLime))
        }
    }
}

@Composable
private fun GoalsStep(
    targetWeight: String, onTargetWeight: (String) -> Unit,
    weeklyGoal: String, onWeeklyGoal: (String) -> Unit,
    goal: FitnessGoal, onGoal: (FitnessGoal) -> Unit,
    activity: ActivityLevel, onActivity: (ActivityLevel) -> Unit,
    colors: androidx.compose.material3.TextFieldColors
) {
    OnboardingIllustration(Icons.Outlined.TrendingUp)
    Text("Choose a direction that feels right", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
    Text("Targets are starting points, not rules. You can adjust them later.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    OutlinedTextField(targetWeight, onTargetWeight, modifier = Modifier.fillMaxWidth(), label = { Text("Target weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(16.dp), colors = colors)
    Text("Your focus", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FitnessGoal.entries.forEach { option ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(if (goal == option) NeonLime.copy(alpha = .10f) else DarkSurface)
                    .clickable { onGoal(option) }.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(option.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = if (goal == option) NeonLimeVariant else TextPrimary)
                if (goal == option) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = NeonLime, modifier = Modifier.size(18.dp))
            }
        }
    }
    Text("Usual activity", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        ActivityLevel.entries.forEach { option ->
            FilterChip(selected = activity == option, onClick = { onActivity(option) }, label = { Text(option.label) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonLime.copy(alpha = .16f), selectedLabelColor = NeonLime))
        }
    }
    OutlinedTextField(weeklyGoal, onWeeklyGoal, modifier = Modifier.fillMaxWidth(), label = { Text("Weekly exercise target (minutes)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(16.dp), colors = colors)
}

@Composable
private fun ReadyStep(name: String, weight: String, target: String, goal: FitnessGoal, activity: ActivityLevel) {
    OnboardingIllustration(Icons.Filled.Check)
    Text("Your plan is ready${name.trim().takeIf { it.isNotEmpty() }?.let { ", $it" } ?: ""}.", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
    Text("You can update any of these details later. Your daily targets are calculated from your profile and activity level.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    GlassmorphicCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryLine("Starting weight", "${weight.ifBlank { "78" }} kg")
            SummaryLine("Target weight", "${target.ifBlank { weight.ifBlank { "78" } }} kg")
            SummaryLine("Focus", goal.label)
            SummaryLine("Activity", activity.label)
        }
    }
}

@Composable
private fun TourStep(icon: ImageVector, eyebrow: String, title: String, description: String) {
    OnboardingIllustration(icon)
    Text(eyebrow, style = MaterialTheme.typography.labelSmall, color = NeonLime, letterSpacing = 1.1.sp)
    Text(title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
    Text(description, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
    GlassmorphicCard(contentPadding = 14.dp) {
        Text("Your data stays on your device. Screen-time access and reminders are optional.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun OnboardingIllustration(icon: ImageVector) {
    Box(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 3.dp), contentAlignment = Alignment.CenterStart) {
        Box(Modifier.size(78.dp).clip(RoundedCornerShape(24.dp)).background(NeonLime.copy(alpha = .11f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = NeonLime, modifier = Modifier.size(38.dp))
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    }
}
