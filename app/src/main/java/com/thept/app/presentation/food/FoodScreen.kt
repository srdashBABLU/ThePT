package com.thept.app.presentation.food

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.thept.app.core.theme.*
import com.thept.app.core.util.formatted
import com.thept.app.domain.model.MealType
import com.thept.app.domain.model.FoodEntry
import com.thept.app.presentation.components.GlassmorphicCard
import com.thept.app.presentation.components.ScreenTitle
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScreen(
    viewModel: FoodViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<FoodEntry?>(null) }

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
//                .padding(padding)
            ,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            state.error?.let { message ->
                item { Text(message, color = ErrorCoral, style = MaterialTheme.typography.bodySmall) }
            }
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScreenTitle("Nutrition", "Meals, supplements and daily balance", modifier = Modifier.weight(1f))
                    IconButton(onClick = { viewModel.showSearchSheet() }) {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = TextSecondary)
                    }
                }
            }

            item {
                FoodCalorieHero(state.totalCalories, state.calorieGoal, state.totalProtein, state.totalCarbs, state.totalFat)
            }

            item {
                GlassmorphicCard {
                    Column {
                        Text("Calorie trend", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("Last 7 days", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            ChartLegend(color = NeonLime, label = "Daily intake")
                            ChartLegend(color = WarmAmber, label = "Daily goal")
                        }
                        Spacer(Modifier.height(12.dp))
                        val dates = (6L downTo 0L).map { java.time.LocalDate.now().minusDays(it) }
                        Canvas(Modifier.fillMaxWidth().height(104.dp)) {
                            val maxCalories = (state.weeklyCalories.values.maxOrNull() ?: state.calorieGoal).coerceAtLeast(state.calorieGoal).coerceAtLeast(1)
                            val slot = size.width / dates.size
                            val barWidth = slot * .48f
                            dates.forEachIndexed { index, date ->
                                val value = state.weeklyCalories[date] ?: 0
                                val barHeight = size.height * (value.toFloat() / maxCalories).coerceIn(0f, 1f)
                                drawRoundRect(color = NeonLime,
                                    topLeft = Offset(index * slot + (slot - barWidth) / 2f, size.height - barHeight),
                                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight.coerceAtLeast(if (value > 0) 3f else 0f)),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f))
                            }
                            val goalY = size.height - size.height * (state.calorieGoal.toFloat() / maxCalories).coerceIn(0f, 1f)
                            drawLine(WarmAmber, Offset(0f, goalY), Offset(size.width, goalY), 2.5f)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            dates.forEach { date -> Text(date.dayOfWeek.name.take(3).lowercase(), style = MaterialTheme.typography.labelSmall, color = TextSecondary) }
                        }
                    }
                }
            }

            // Meal sections
            val mealConfigs = listOf(
                Triple(MealType.BREAKFAST, "Breakfast", BreakfastColor),
                Triple(MealType.LUNCH, "Lunch", LunchColor),
                Triple(MealType.DINNER, "Dinner", DinnerColor),
                Triple(MealType.SNACK, "Snacks", SnackColor),
                Triple(MealType.SUPPLEMENT, "Supplements", ElectricBlue)
            )

            item {
                GlassmorphicCard {
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Meals & supplements", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Text("${state.todayEntries.size} items logged today", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Icon(Icons.Outlined.Restaurant, contentDescription = null, tint = NeonLime, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        mealConfigs.forEachIndexed { index, (mealType, label, color) ->
                            val entries = state.groupedByMeal[mealType] ?: emptyList()
                            val mealCalories = entries.sumOf { it.calories }
                            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(9.dp).clip(CircleShape).background(color))
                                Spacer(Modifier.width(10.dp))
                                Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    when {
                                        mealType == MealType.SUPPLEMENT && entries.isNotEmpty() -> "${entries.size} logged"
                                        mealCalories > 0 -> "$mealCalories kcal"
                                        else -> ""
                                    },
                                    style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.width(8.dp))
                                IconButton(onClick = { viewModel.showAddFoodSheet(mealType) }) {
                                    Icon(Icons.Filled.Add, contentDescription = "Add $label", tint = color, modifier = Modifier.size(20.dp))
                                }
                            }
                            if (entries.isNotEmpty()) {
                                entries.forEach { entry ->
                                    Row(Modifier.fillMaxWidth().padding(start = 19.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        FoodThumbnail(entry.photoUrl, entry.name, Modifier.size(42.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(entry.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
                                            if (entry.servingSize.isNotBlank()) Text(entry.servingSize, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        }
                                        if (mealType != MealType.SUPPLEMENT) Text("${entry.calories} kcal", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                        IconButton(onClick = { pendingDelete = entry }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete ${entry.name}", tint = TextTertiary)
                                        }
                                    }
                                }
                            }
                            if (index < mealConfigs.lastIndex) HorizontalDivider(color = GlassBorder.copy(alpha = .7f))
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete log entry?") },
            text = { Text("Remove ${entry.name} from today’s log?") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteFoodEntry(entry.id); pendingDelete = null }) {
                    Text("Delete", color = ErrorCoral)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    // ─── Add Food Bottom Sheet ──────────────────────────────────────────
    if (state.showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.hideAddFoodSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DarkSurface, contentColor = TextPrimary
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text(if (state.selectedMealType == MealType.SUPPLEMENT) "Log Supplement" else "Log Food", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                state.addFoodPhotoUrl?.let { photoUrl ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FoodThumbnail(photoUrl, state.addFoodName, Modifier.size(64.dp))
                        Text("Food image will be kept with this local log.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Meal type chips
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                OutlinedTextField(value = state.addFoodName, onValueChange = { viewModel.updateFoodName(it) }, label = { Text(if (state.selectedMealType == MealType.SUPPLEMENT) "Supplement name" else "Food name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
                if (state.selectedMealType == MealType.SUPPLEMENT) {
                    OutlinedTextField(value = state.addFoodServingSize, onValueChange = { viewModel.updateFoodServingSize(it) }, label = { Text("Dose / notes (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = textFieldColors)
                    Text("Supplement use is logged separately from meals. Follow the product label or your clinician’s advice.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = state.addFoodCalories, onValueChange = { viewModel.updateFoodCalories(it) }, label = { Text("Calories") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth(), colors = textFieldColors, isError = state.addFoodError != null)
                    Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state.addFoodProtein, onValueChange = { viewModel.updateFoodProtein(it) }, label = { Text("Protein (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), colors = textFieldColors)
                    OutlinedTextField(value = state.addFoodCarbs, onValueChange = { viewModel.updateFoodCarbs(it) }, label = { Text("Carbs (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), colors = textFieldColors)
                    OutlinedTextField(value = state.addFoodFat, onValueChange = { viewModel.updateFoodFat(it) }, label = { Text("Fat (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f), colors = textFieldColors)
                }
                }

                state.addFoodError?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(error, color = ErrorCoral, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { viewModel.hideAddFoodSheet() }) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(enabled = !state.isSaving, onClick = { viewModel.saveFoodEntry() }) {
                        Text(if (state.isSaving) "Saving…" else "Save", color = NeonLime, fontWeight = FontWeight.Bold)
                    }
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
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp).verticalScroll(rememberScrollState())) {
                Text("Search Foods", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("Find an item and add it straight to today’s log.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    label = { Text("Search foods…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime, focusedLabelColor = NeonLime, cursorColor = NeonLime,
                        unfocusedBorderColor = GlassBorder, unfocusedLabelColor = TextSecondary,
                        focusedContainerColor = DarkSurface.copy(alpha = .72f), unfocusedContainerColor = DarkSurface.copy(alpha = .42f)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Add to", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealType.entries.filter { it != MealType.SUPPLEMENT }.forEach { meal ->
                        FilterChip(
                            selected = state.searchMealType == meal,
                            onClick = { viewModel.selectSearchMealType(meal) },
                            label = { Text(meal.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonLime.copy(alpha = .16f),
                                selectedLabelColor = NeonLime
                            )
                        )
                    }
                }
                state.quickAddMessage?.let { message ->
                    Text(message, style = MaterialTheme.typography.bodySmall, color = SuccessMint)
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (state.searchQuery.length < 2) {
                    Text("Recent foods", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    if (state.recentFoodEntries.isEmpty()) {
                        Text("Search the food list to log your first meal.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    state.recentFoodEntries.forEach { recent ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp))
                                .background(DarkSurface.copy(alpha = .45f)).padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FoodThumbnail(recent.photoUrl, recent.name, Modifier.size(44.dp))
                            Column(Modifier.weight(1f)) {
                                Text(recent.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
                                Text("${recent.calories} kcal · ${recent.servingSize.ifBlank { "1 serving" }}", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                            }
                            IconButton(enabled = !state.isQuickAdding, onClick = { viewModel.quickAddRecentFood(recent) }) {
                                Icon(Icons.Filled.Add, contentDescription = "Add ${recent.name} to ${state.searchMealType.name.lowercase()}", tint = NeonLime)
                            }
                        }
                    }
                    if (state.recentSupplements.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Recent supplements", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        state.recentSupplements.forEach { supplement ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp))
                                    .background(DarkSurface.copy(alpha = .45f)).padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(supplement.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    if (supplement.servingSize.isNotBlank()) Text(supplement.servingSize, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                                }
                                IconButton(enabled = !state.isQuickAdding, onClick = { viewModel.quickAddRecentSupplement(supplement) }) {
                                    Icon(Icons.Filled.Add, contentDescription = "Repeat ${supplement.name}", tint = ElectricBlue)
                                }
                            }
                        }
                    }
                }
                if (state.isSearching) Text("Searching…", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                state.searchResults.forEach { result ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(DarkSurface.copy(alpha = .5f))
                            .clickable { viewModel.selectSearchResult(result) }
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FoodThumbnail(result.photoUrl, result.foodName, Modifier.size(48.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(result.foodName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium, maxLines = 1)
                            Text(result.servingSize, style = MaterialTheme.typography.bodySmall, color = TextTertiary, fontSize = 11.sp, maxLines = 1)
                        }
                        Text("${result.calories} kcal", style = MaterialTheme.typography.bodySmall, color = NeonLime, fontWeight = FontWeight.Bold)
                        IconButton(enabled = !state.isQuickAdding, onClick = { viewModel.quickAddSearchResult(result) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Add ${result.foodName} to ${state.searchMealType.name.lowercase()}", tint = NeonLime)
                        }
                    }
                }

                if (state.searchQuery.length >= 2 && state.searchResults.isEmpty() && !state.isSearching) {
                    Text("No match found. You can add this food with custom details.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    TextButton(onClick = {
                        val query = state.searchQuery
                        val meal = state.searchMealType
                        viewModel.hideSearchSheet()
                        viewModel.showAddFoodSheet(meal)
                        viewModel.updateFoodName(query)
                    }) { Text("Enter details manually", color = NeonLime) }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FoodThumbnail(imageUrl: String?, label: String, modifier: Modifier = Modifier.size(48.dp)) {
    val context = LocalContext.current
    val safeUrl = imageUrl?.trim()?.takeIf { it.length <= 2048 && it.startsWith("https://", ignoreCase = true) }
    Box(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).background(DarkSurfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.Restaurant, contentDescription = null, tint = NeonLimeVariant, modifier = Modifier.size(20.dp))
        if (!safeUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(safeUrl)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .networkCachePolicy(CachePolicy.ENABLED)
                    .build(),
                contentDescription = "$label image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun FoodCalorieHero(calories: Int, goal: Int, protein: Double, carbs: Double, fat: Double) {
    val progress = if (goal > 0) (calories.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val remaining = goal - calories
    GlassmorphicCard(backgroundColor = NeonLime, borderColor = NeonLime, contentPadding = 20.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column {
                    Text("DAILY INTAKE", style = MaterialTheme.typography.labelSmall, color = TextOnAccent.copy(alpha = .76f), letterSpacing = 1.1.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(calories.formatted(), style = MaterialTheme.typography.displaySmall, color = TextOnAccent, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(7.dp))
                        Text("kcal", style = MaterialTheme.typography.bodyMedium, color = TextOnAccent.copy(alpha = .78f), modifier = Modifier.padding(bottom = 6.dp))
                    }
                }
                Text("GOAL  ${goal.formatted()}", style = MaterialTheme.typography.labelSmall, color = TextOnAccent, modifier = Modifier.padding(top = 5.dp))
            }
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = .20f))) {
                Box(Modifier.fillMaxWidth(progress).height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = .94f)))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(when {
                    remaining > 0 -> "${remaining.formatted()} kcal left today"
                    remaining == 0 -> "Daily goal reached"
                    else -> "${(-remaining).formatted()} kcal over goal"
                }, style = MaterialTheme.typography.labelMedium, color = TextOnAccent)
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TextOnAccent.copy(alpha = .82f))
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .10f)).padding(horizontal = 12.dp, vertical = 10.dp)) {
                FoodMacro("Protein", "${protein.toInt()}g", Modifier.weight(1f))
                FoodMacro("Carbs", "${carbs.toInt()}g", Modifier.weight(1f))
                FoodMacro("Fat", "${fat.toInt()}g", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FoodMacro(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = TextOnAccent, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextOnAccent.copy(alpha = .72f))
    }
}

@Composable
private fun ChartLegend(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
