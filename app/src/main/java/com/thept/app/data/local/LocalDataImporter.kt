package com.thept.app.data.local

import android.database.Cursor
import androidx.room.withTransaction
import com.thept.app.data.local.entity.ExerciseEntity
import com.thept.app.data.local.entity.FoodEntryEntity
import com.thept.app.data.local.entity.UserProfileEntity
import com.thept.app.data.local.entity.WeightEntity
import com.thept.app.domain.model.ExerciseCategory
import com.thept.app.domain.model.FitnessGoal
import com.thept.app.domain.model.Gender
import com.thept.app.domain.model.MealType
import com.thept.app.domain.model.ActivityLevel
import com.thept.app.domain.model.DeficitPace
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.net.URI

data class DataImportPreview(
    val weightCount: Int,
    val foodCount: Int,
    val exerciseCount: Int,
    val includesProfile: Boolean
)

internal data class ImportRecord<T>(val entity: T, val fingerprint: String)

class PreparedDataImport internal constructor(
    internal val weights: List<ImportRecord<WeightEntity>>,
    internal val foods: List<ImportRecord<FoodEntryEntity>>,
    internal val exercises: List<ImportRecord<ExerciseEntity>>,
    internal val profile: UserProfileEntity?
) {
    val preview = DataImportPreview(weights.size, foods.size, exercises.size, profile != null)
}

data class DataImportResult(val weights: Int, val foods: Int, val exercises: Int, val profileUpdated: Boolean, val duplicatesSkipped: Int)

/** Validates and merges versioned ThePT exports without overwriting existing log IDs. */
object LocalDataImporter {
    const val MAX_IMPORT_BYTES = 10 * 1024 * 1024
    private const val MAX_IMPORT_RECORDS = 50_000

    fun prepare(json: String): PreparedDataImport {
        val root = JSONObject(json)
        require(root.optString("format") == "thept-local-data") { "This is not a ThePT export file." }
        require(root.optInt("format_version") == 1) { "This export version is not supported." }
        val data = root.getJSONObject("data")

        val profiles = data.getJSONArray("user_profile")
        val profile = if (profiles.length() == 0) null else parseProfile(profiles.getJSONObject(0))
        require(profiles.length() <= 1) { "The export contains more than one profile." }

        val weightRows = data.getJSONArray("weight_entries")
        val foodRows = data.getJSONArray("food_entries")
        val exerciseRows = data.getJSONArray("exercise_entries")
        require(weightRows.length().toLong() + foodRows.length() + exerciseRows.length() <= MAX_IMPORT_RECORDS) {
            "This export contains too many entries to import at once."
        }

        val weights = weightRows.records { row ->
            val kg = row.getDouble("weightKg")
            require(kg.isFinite() && kg in 20.0..500.0) { "An exported weight is outside the supported range." }
            val date = row.getString("date").also { LocalDate.parse(it) }
            val note = row.getString("note")
            val createdAt = row.getLong("createdAt")
            ImportRecord(WeightEntity(weightKg = kg, date = date, note = note, createdAt = createdAt), row.recordFingerprint())
        }
        val foods = foodRows.records { row ->
            val name = row.getString("name").trim()
            require(name.isNotEmpty()) { "An exported food or supplement has no name." }
            val meal = MealType.valueOf(row.getString("mealType"))
            val calories = row.getInt("calories")
            require(calories in 0..10_000) { "An exported food entry has invalid calories." }
            val protein = row.getDouble("proteinGrams")
            val carbs = row.getDouble("carbsGrams")
            val fat = row.getDouble("fatGrams")
            require(listOf(protein, carbs, fat).all { it.isFinite() && it in 0.0..10_000.0 }) { "An exported food entry has invalid macros." }
            val date = row.getString("date").also { LocalDate.parse(it) }
            val photoUrl = row.optString("photoUrl")
                .takeIf { it.isNotBlank() && it != JSONObject.NULL.toString() }
                ?.trim()
                ?.takeIf { value ->
                    value.length <= 2048 && runCatching {
                        URI(value).let { it.scheme.equals("https", ignoreCase = true) && !it.host.isNullOrBlank() && it.rawUserInfo == null }
                    }.getOrDefault(false)
                }
            ImportRecord(FoodEntryEntity(name = name, calories = calories, proteinGrams = protein,
                carbsGrams = carbs, fatGrams = fat, servingSize = row.getString("servingSize"),
                photoUrl = photoUrl, mealType = meal.name, date = date, createdAt = row.getLong("createdAt")), row.recordFingerprint())
        }
        val exercises = exerciseRows.records { row ->
            val name = row.getString("name").trim()
            require(name.isNotEmpty()) { "An exported activity has no name." }
            val category = ExerciseCategory.valueOf(row.getString("category"))
            val duration = row.getInt("durationMinutes")
            val calories = row.getInt("caloriesBurned")
            require(duration in 1..600 && calories in 0..10_000) { "An exported activity has invalid values." }
            val date = row.getString("date").also { LocalDate.parse(it) }
            val sets = if (row.isNull("sets")) null else row.getInt("sets")
            val reps = if (row.isNull("reps")) null else row.getInt("reps")
            ImportRecord(ExerciseEntity(name = name, category = category.name, durationMinutes = duration,
                caloriesBurned = calories, sets = sets, reps = reps, date = date,
                createdAt = row.getLong("createdAt")), row.recordFingerprint())
        }
        return PreparedDataImport(weights, foods, exercises, profile)
    }

    suspend fun apply(database: ThePTDatabase, prepared: PreparedDataImport, updateProfile: Boolean): DataImportResult {
        var weightCount = 0
        var foodCount = 0
        var exerciseCount = 0
        var skipped = 0
        val update = updateProfile && prepared.profile != null
        database.withTransaction {
            val sqlite = database.openHelper.writableDatabase
            val knownWeights = fingerprints(sqlite.query("SELECT * FROM `weight_entries`"))
            val newWeights = prepared.weights.filter { knownWeights.add(it.fingerprint) }
            weightCount = newWeights.size
            skipped += prepared.weights.size - newWeights.size
            database.weightDao().insertAll(newWeights.map { it.entity })

            val knownFoods = fingerprints(sqlite.query("SELECT * FROM `food_entries`"))
            val newFoods = prepared.foods.filter { knownFoods.add(it.fingerprint) }
            foodCount = newFoods.size
            skipped += prepared.foods.size - newFoods.size
            database.foodDao().insertAll(newFoods.map { it.entity })

            val knownExercises = fingerprints(sqlite.query("SELECT * FROM `exercise_entries`"))
            val newExercises = prepared.exercises.filter { knownExercises.add(it.fingerprint) }
            exerciseCount = newExercises.size
            skipped += prepared.exercises.size - newExercises.size
            database.exerciseDao().insertAll(newExercises.map { it.entity })
            if (update) database.userProfileDao().insertOrUpdate(prepared.profile!!)
        }
        return DataImportResult(weightCount, foodCount, exerciseCount, update, skipped)
    }

    private fun parseProfile(row: JSONObject): UserProfileEntity {
        val age = row.getInt("age")
        val height = row.getDouble("heightCm")
        val current = row.getDouble("currentWeightKg")
        val target = row.getDouble("targetWeightKg")
        require(age in 13..120 && height.isFinite() && height in 80.0..260.0 &&
            current.isFinite() && current in 20.0..500.0 && target.isFinite() && target in 20.0..500.0) {
            "The exported profile contains values outside supported ranges."
        }
        val gender = Gender.valueOf(row.getString("gender"))
        val activity = ActivityLevel.valueOf(row.getString("activityLevel"))
        val goal = FitnessGoal.valueOf(row.getString("fitnessGoal"))
        val pace = DeficitPace.valueOf(row.getString("deficitPace"))
        val deficit = row.getInt("customDeficitCalories")
        val weeklyGoal = row.getInt("weeklyExerciseGoalMinutes")
        require(deficit in 0..5000 && weeklyGoal in 0..3000) { "The exported profile has invalid activity targets." }
        val name = row.getString("name").trim()
        require(name.isNotEmpty()) { "The exported profile has no name." }
        return UserProfileEntity(id = 1, name = name, age = age, gender = gender.name, heightCm = height,
            currentWeightKg = current, targetWeightKg = target, activityLevel = activity.name,
            fitnessGoal = goal.name, deficitPace = pace.name,
            customDeficitCalories = deficit,
            weeklyExerciseGoalMinutes = weeklyGoal,
            useMetric = row.getInt("useMetric") != 0)
    }

    private inline fun <T> JSONArray.records(parse: (JSONObject) -> T): List<T> =
        (0 until length()).map { parse(getJSONObject(it)) }

    private fun fingerprints(cursor: Cursor): MutableSet<String> = cursor.use { rows ->
        buildSet {
            while (rows.moveToNext()) add(rows.toJsonObject().recordFingerprint())
        }.toMutableSet()
    }
}

internal fun Cursor.toJsonObject(): JSONObject = JSONObject().also { row ->
    for (column in 0 until columnCount) {
        val value: Any = when (getType(column)) {
            Cursor.FIELD_TYPE_INTEGER -> getLong(column)
            Cursor.FIELD_TYPE_FLOAT -> getDouble(column)
            Cursor.FIELD_TYPE_STRING -> getString(column)
            Cursor.FIELD_TYPE_BLOB -> android.util.Base64.encodeToString(getBlob(column), android.util.Base64.NO_WRAP)
            else -> JSONObject.NULL
        }
        row.put(getColumnName(column), value)
    }
}

internal fun JSONObject.recordFingerprint(): String {
    val keys = names() ?: return ""
    return (0 until keys.length()).map { keys.getString(it) }
        .filter { it != "id" }
        .sorted()
        .joinToString("|") { key -> "$key=${opt(key)}" }
}
