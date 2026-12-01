package com.thept.app.features.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.widget.RemoteViews
import androidx.room.Room
import com.thept.app.MainActivity
import com.thept.app.R
import com.thept.app.data.local.ThePTDatabase
import com.thept.app.data.local.entity.UserProfileEntity
import com.thept.app.data.local.entity.WeightEntity
import com.thept.app.data.local.migration.DatabaseMigrations
import com.thept.app.data.mapper.UserProfileMapper.toDomain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Compact, offline home-screen summary backed by the same Room database as the app. */
class DailyWellnessWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        refresh(context, appWidgetManager, appWidgetIds, goAsync())
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        private fun refresh(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
            pendingResult: android.content.BroadcastReceiver.PendingResult
        ) {
            if (ids.isEmpty()) {
                pendingResult.finish()
                return
            }
            scope.launch {
                try {
                    val model = withContext(Dispatchers.IO) {
                        val db = Room.databaseBuilder(
                            context.applicationContext,
                            ThePTDatabase::class.java,
                            ThePTDatabase.DATABASE_NAME
                        ).addMigrations(
                            DatabaseMigrations.MIGRATION_1_2,
                            DatabaseMigrations.MIGRATION_2_3,
                            DatabaseMigrations.MIGRATION_3_4
                        ).build()
                        try {
                            val today = LocalDate.now()
                            val profile = db.userProfileDao().getUserProfile().first()
                                ?.toDomain() ?: UserProfileEntity().toDomain()
                            WidgetData(
                                weights = db.weightDao().getRecentWeights(7).first()
                                    .asReversed(),
                                calories = db.foodDao().getDailyCalorieTotal(today.toString()).first(),
                                exerciseMinutes = db.exerciseDao().getDailyExerciseMinutes(today.toString()).first(),
                                calorieGoal = profile.targetDailyCalories,
                                activityGoal = (profile.weeklyExerciseGoalMinutes / 7).coerceAtLeast(1),
                                useMetric = profile.useMetric
                            )
                        } finally {
                            db.close()
                        }
                    }
                    ids.forEach { id -> manager.updateAppWidget(id, buildViews(context, id, model)) }
                } catch (_: Exception) {
                    ids.forEach { id -> manager.updateAppWidget(id, buildViews(context, id, WidgetData())) }
                } finally {
                    pendingResult?.finish()
                }
            }
        }

        private fun buildViews(context: Context, widgetId: Int, data: WidgetData): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_daily_wellness)
            val formatter = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
            views.setTextViewText(R.id.widget_date, LocalDate.now().format(formatter).uppercase(Locale.getDefault()))

            val latest = data.weights.lastOrNull()
            if (latest == null) {
                views.setTextViewText(R.id.widget_weight, "Add a weigh-in")
                views.setTextViewText(R.id.widget_weight_change, "Your trend starts here")
            } else {
                val displayedWeight = if (data.useMetric) latest.weightKg else latest.weightKg * 2.2046226218
                val unit = if (data.useMetric) "kg" else "lb"
                views.setTextViewText(R.id.widget_weight, String.format(Locale.getDefault(), "%.1f %s", displayedWeight, unit))
                val first = data.weights.firstOrNull()
                if (first != null && data.weights.size > 1) {
                    val change = displayedWeight - (if (data.useMetric) first.weightKg else first.weightKg * 2.2046226218)
                    val sign = if (change > 0) "+" else ""
                    views.setTextViewText(R.id.widget_weight_change, "$sign${String.format(Locale.getDefault(), "%.1f", change)} $unit recently")
                } else {
                    views.setTextViewText(R.id.widget_weight_change, "Your recent progress")
                }
            }
            views.setImageViewBitmap(R.id.widget_weight_chart, drawWeightTrend(data.weights))

            val calorieGoal = data.calorieGoal.coerceAtLeast(1)
            val activityGoal = data.activityGoal.coerceAtLeast(1)
            views.setTextViewText(R.id.widget_calories, "${data.calories} / $calorieGoal kcal")
            views.setProgressBar(R.id.widget_calorie_progress, 100, (data.calories * 100 / calorieGoal).coerceIn(0, 100), false)
            views.setTextViewText(R.id.widget_activity, "${data.exerciseMinutes} / $activityGoal min movement")
            views.setProgressBar(R.id.widget_activity_progress, 100, (data.exerciseMinutes * 100 / activityGoal).coerceIn(0, 100), false)

            val openIntent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            val click = PendingIntent.getActivity(
                context,
                widgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, click)
            return views
        }

        private fun drawWeightTrend(weights: List<WeightEntity>): Bitmap {
            val width = 480
            val height = 112
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            if (weights.isEmpty()) return bitmap
            val canvas = Canvas(bitmap)
            val values = weights.map { it.weightKg.toFloat() }
            val low = (values.minOrNull() ?: 0f) - 0.6f
            val high = (values.maxOrNull() ?: 1f) + 0.6f
            val usableHeight = height - 24f
            val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(68, 100, 87)
                strokeWidth = 7f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                style = Paint.Style.STROKE
            }
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(210, 154, 91)
                style = Paint.Style.FILL
            }
            val path = Path()
            values.forEachIndexed { index, value ->
                val x = if (values.size == 1) width / 2f else 12f + index * (width - 24f) / (values.size - 1)
                val y = height - 12f - ((value - low) / (high - low).coerceAtLeast(0.01f)) * usableHeight
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            canvas.drawPath(path, line)
            val lastIndex = values.lastIndex
            val lastX = if (values.size == 1) width / 2f else width - 12f
            val lastY = height - 12f - ((values[lastIndex] - low) / (high - low).coerceAtLeast(0.01f)) * usableHeight
            canvas.drawCircle(lastX, lastY, 8f, fill)
            return bitmap
        }
    }

    private data class WidgetData(
        val weights: List<WeightEntity> = emptyList(),
        val calories: Int = 0,
        val exerciseMinutes: Int = 0,
        val calorieGoal: Int = 2000,
        val activityGoal: Int = 21,
        val useMetric: Boolean = true
    )
}
