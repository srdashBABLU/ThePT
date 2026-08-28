package com.thept.app.presentation.food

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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thept.app.core.theme.*
import com.thept.app.core.util.formatted
import com.thept.app.domain.model.MealType
import com.thept.app.presentation.components.AnimatedCircularProgress
import com.thept.app.presentation.components.EmptyStateView
import com.thept.app.presentation.components.GlassmorphicCard
import com.thept.app.presentation.components.MultiSegmentCircularProgress
import com.thept.app.presentation.components.ProgressSegment
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScreen(
    viewModel: FoodViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = DarkBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddFoodSheet() },
                containerColor = NeonLime,
                contentColor = TextOnAccent,
                shape = CircleShape
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Log Food")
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
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Food Tracker",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = TextPrimary
                    )
                    IconButton(onClick = { viewModel.showSearchSheet() }) {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = TextSecondary)
                    }
                }
            }

            // Calorie summary card
            item {
                GlassmorphicCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val progress = if (state.calorieGoal > 0) {
                            state.totalCalories.toFloat() / state.calorieGoal
                        } else 0f

                        AnimatedCircularProgress(
                            progress = progress,
                            size = 120.dp,
                            strokeWidth = 12.dp,
                            progressColor = if (progress > 1f) ErrorCoral else NeonLime,
                            centerText = state.totalCalories.formatted(),
                            centerSubText = "/ ${state.calorieGoal.formatted()}"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MacroBar("Protein", "${state.totalProtein.toInt()}g", ChartProtein)
                            MacroBar("Carbs", "${state.totalCarbs.toInt()}g", ChartCarbs)
                            MacroBar("Fat", "${state.totalFat.toInt()}g", ChartFat)
                        }
                    }
                }
            }

            // Meal sections
            val mealConfigs = listOf(
                Triple(MealType.BREAKFAST, "🌅 Breakfast", BreakfastColor),
                Triple(MealType.LUNCH, "🌞 Lunch", LunchColor),
                Triple(MealType.DINNER, "🌙 Dinner", DinnerColor),
                Triple(MealType.SNACK, "🍿 Snacks", SnackColor)
            )

            mealConfigs.forEach { (mealType, label, color) ->
                val entries = state.groupedByMeal[mealType] ?: emptyList()
                val mealCalories = entries.sumOf { it.calories }

                item {
                    GlassmorphicCard(contentPadding = 12.dp) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (mealCalories > 0) {
                                        Text(
                                            "$mealCalories kcal",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = color, fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(color.copy(alpha = 0.15f))
                                            .clickable { viewModel.showAddFoodSheet(mealType) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Add", tint = color, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            if (entries.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                entries.forEach { entry ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(entry.name, style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontWeight = FontWeight.Medium)
                                            if (entry.servingSize.isNotBlank()) {
                                                Text(entry.servingSize, style = MaterialTheme.typography.labelSmall, color = TextTertiary, fontSize = 10.sp)
                                            }
                                        }
                                        Text("${entry.calories} kcal", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    // ─── Add Food Bottom Sheet ──────────────────────────────────────────
    if (state.showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.hideAddFoodSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DarkSurface, contentColor = TextPrimary
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text("Log Food", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                // Meal type chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MealType.entries.forEach { meal ->
                        FilterChip(
                            selected = state.selectedMealType == meal,
                            onClick = { viewModel.selectMealType(meal) },
                            label = { Text(meal.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonLime.copy(alpha = 0.15f),
                                selectedLabelColor = NeonLime
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonLime, focusedLabelColor = NeonLime, cursorColor = NeonLime,
                    unfocusedBorderColor = GlassBorder, unfocusedLabelColor = TextSecondary
                )

                OutlinedTextField(value = state.addFoodName, onValueChange = { viewModel.updateFoodName(it) }, label = { Text("Food name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = state.addFoodCalories, onValueChange = { viewModel.updateFoodCalories(it) }, label = { Text("Calories") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth(), colors = textFieldColors, isError = state.addFoodError != null)
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state.addFoodProtein, onValueChange = { viewModel.updateFoodProtein(it) }, label = { Text("Protein (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), colors = textFieldColors)
                    OutlinedTextField(value = state.addFoodCarbs, onValueChange = { viewModel.updateFoodCarbs(it) }, label = { Text("Carbs (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), colors = textFieldColors)
                    OutlinedTextField(value = state.addFoodFat, onValueChange = { viewModel.updateFoodFat(it) }, label = { Text("Fat (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), colors = textFieldColors)
                }

                state.addFoodError?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(error, color = ErrorCoral, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { viewModel.hideAddFoodSheet() }) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = { viewModel.saveFoodEntry() }) { Text("Save", color = NeonLime, fontWeight = FontWeight.Bold) }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // ─── Search Bottom Sheet ────────────────────────────────────────────
    if (state.showSearchSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.hideSearchSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DarkSurface, contentColor = TextPrimary
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text("Search Foods", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    label = { Text("Search foods…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonLime, focusedLabelColor = NeonLime, cursorColor = NeonLime, unfocusedBorderColor = GlassBorder, unfocusedLabelColor = TextSecondary)
                )
                Spacer(modifier = Modifier.height(12.dp))

                state.searchResults.forEach { result ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.selectSearchResult(result) }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(result.foodName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
                            Text(result.servingSize, style = MaterialTheme.typography.bodySmall, color = TextTertiary, fontSize = 11.sp)
                        }
                        Text("${result.calories} kcal", style = MaterialTheme.typography.bodySmall, color = NeonLime, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MacroBar(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Row(modifier = Modifier.width(120.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontSize = 12.sp)
            Text(value, style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.width(120.dp).height(5.dp).clip(RoundedCornerShape(2.5.dp)).background(color.copy(alpha = 0.15f)))
    }
}
