package com.thept.app.presentation.profile

import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.app.NotificationCompat
import com.thept.app.MainActivity
import com.thept.app.core.theme.*
import com.thept.app.presentation.components.GlassmorphicCard
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Instant
import java.time.ZoneId

private const val PREFS = "thept_wellbeing"
private const val MOVEMENT_ENABLED = "movement_enabled"
private const val MOVEMENT_MINUTES = "movement_minutes"
private const val DAILY_ENABLED = "daily_log_enabled"
private const val ACTION_MOVEMENT = "com.thept.app.MOVEMENT_REMINDER"
private const val ACTION_DAILY = "com.thept.app.DAILY_LOG_REMINDER"
private const val CHANNEL_ID = "wellbeing_reminders"

private object WellbeingPrefs {
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun movement(context: Context) = prefs(context).getBoolean(MOVEMENT_ENABLED, false)
    fun interval(context: Context) = prefs(context).getInt(MOVEMENT_MINUTES, 60)
    fun daily(context: Context) = prefs(context).getBoolean(DAILY_ENABLED, false)
    fun save(context: Context, movement: Boolean = movement(context), interval: Int = interval(context), daily: Boolean = daily(context)) {
        prefs(context).edit().putBoolean(MOVEMENT_ENABLED, movement).putInt(MOVEMENT_MINUTES, interval)
            .putBoolean(DAILY_ENABLED, daily).apply()
        ReminderScheduler.refresh(context)
    }
}

private object ReminderScheduler {
    fun refresh(context: Context) {
        val alarm = context.getSystemService(AlarmManager::class.java)
        val movementIntent = pendingIntent(context, ACTION_MOVEMENT, 101)
        alarm.cancel(movementIntent)
        if (WellbeingPrefs.movement(context)) {
            val interval = WellbeingPrefs.interval(context) * 60_000L
            alarm.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                android.os.SystemClock.elapsedRealtime() + interval, interval, movementIntent)
        }

        val dailyIntent = pendingIntent(context, ACTION_DAILY, 102)
        alarm.cancel(dailyIntent)
        if (WellbeingPrefs.daily(context)) {
            val now = LocalDateTime.now()
            var next = now.toLocalDate().atTime(20, 0)
            if (!next.isAfter(now)) next = next.plusDays(1)
            val firstTrigger = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            alarm.setInexactRepeating(AlarmManager.RTC_WAKEUP, firstTrigger, AlarmManager.INTERVAL_DAY, dailyIntent)
        }
    }

    private fun pendingIntent(context: Context, action: String, requestCode: Int) = PendingIntent.getBroadcast(
        context, requestCode, Intent(context, WellbeingReminderReceiver::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

class WellbeingReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.refresh(context)
            return
        }
        val movement = intent.action == ACTION_MOVEMENT
        if ((movement && !WellbeingPrefs.movement(context)) || (!movement && !WellbeingPrefs.daily(context))) return
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return

        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Wellbeing reminders", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val title = if (movement) "Time for a short reset" else "A quick daily check-in"
        val body = if (movement) "Step away from your phone and move for a couple of minutes." else "Log today’s workout and activity when you have a moment."
        val openApp = PendingIntent.getActivity(context, 103, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        manager.notify(if (movement) 201 else 202,
            NotificationCompat.Builder(context, CHANNEL_ID).setSmallIcon(com.thept.app.R.drawable.ic_launcher_foreground)
                .setContentTitle(title).setContentText(body).setContentIntent(openApp).setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT).build())
    }
}

@Composable
fun WellbeingSettingsCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasUsageAccess by remember { mutableStateOf(hasUsageAccess(context)) }
    var screenTimeMillis by remember { mutableStateOf(0L) }
    var screenTimeWeek by remember { mutableStateOf<Map<LocalDate, Long>>(emptyMap()) }
    var isLoadingUsage by remember { mutableStateOf(false) }
    var usageError by remember { mutableStateOf<String?>(null) }
    var movementEnabled by remember { mutableStateOf(WellbeingPrefs.movement(context)) }
    var interval by remember { mutableStateOf(WellbeingPrefs.interval(context)) }
    var dailyEnabled by remember { mutableStateOf(WellbeingPrefs.daily(context)) }
    var notificationAllowed by remember {
        mutableStateOf(Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED)
    }
    suspend fun refreshUsage() {
        isLoadingUsage = true
        usageError = null
        hasUsageAccess = hasUsageAccess(context)
        notificationAllowed = Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        try {
            if (hasUsageAccess) {
                val usage = withContext(Dispatchers.IO) {
                    todayScreenTime(context) to screenTimeHistory(context)
                }
                screenTimeMillis = usage.first
                screenTimeWeek = usage.second
            } else {
                screenTimeMillis = 0L
                screenTimeWeek = emptyMap()
            }
        } catch (error: Exception) {
            usageError = "Could not read screen time. Check Usage Access and try again."
        } finally {
            isLoadingUsage = false
        }
    }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationAllowed = granted
        if (granted) ReminderScheduler.refresh(context)
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) scope.launch { refreshUsage() }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) { refreshUsage() }

    GlassmorphicCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Screen time", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            if (isLoadingUsage) Text("Updating this week’s totals…", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            usageError?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = ErrorCoral) }
            if (hasUsageAccess) {
                Text("Today · ${formatScreenTime(screenTimeMillis)}", style = MaterialTheme.typography.headlineSmall, color = ElectricBlue)
                Text("A private total from this device. The app does not read or store which apps you use.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                val dates = (6L downTo 0L).map { LocalDate.now().minusDays(it) }
                Spacer(Modifier.height(4.dp))
                Canvas(Modifier.fillMaxWidth().height(62.dp)) {
                    val maximum = dates.maxOfOrNull { screenTimeWeek[it] ?: 0L }?.coerceAtLeast(1L) ?: 1L
                    val slot = size.width / dates.size
                    val barWidth = slot * .5f
                    dates.forEachIndexed { index, date ->
                        val minutes = (screenTimeWeek[date] ?: 0L) / 60_000L
                        val barHeight = size.height * (minutes.toFloat() / maximum.toFloat()).coerceIn(0f, 1f)
                        drawRoundRect(ElectricBlue.copy(alpha = .8f),
                            topLeft = Offset(index * slot + (slot - barWidth) / 2f, size.height - barHeight),
                            size = Size(barWidth, barHeight), cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    dates.forEach { date -> Text(date.dayOfWeek.name.take(3).lowercase(), style = MaterialTheme.typography.labelSmall, color = TextTertiary) }
                }
            } else {
                Text("Enable Usage Access to see your daily device screen time. This permission is optional.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Button(onClick = {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }, colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)) { Text("Enable screen-time access") }
            }

            Spacer(Modifier.height(4.dp))
            Text("Movement reminders", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text("A gentle prompt to pause and move. Choose how often it appears.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(30, 45, 60, 90).forEach { minutes ->
                    FilterChip(selected = interval == minutes, onClick = {
                        interval = minutes
                        WellbeingPrefs.save(context, interval = minutes)
                    }, label = { Text("${minutes}m") })
                }
            }
            ReminderToggle("Movement reminders", movementEnabled) { enabled ->
                movementEnabled = enabled
                WellbeingPrefs.save(context, movement = enabled)
                if (enabled && Build.VERSION.SDK_INT >= 33 && !notificationAllowed) {
                    notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            ReminderToggle("Daily workout and activity check-in · 8:00 PM", dailyEnabled) { enabled ->
                dailyEnabled = enabled
                WellbeingPrefs.save(context, daily = enabled)
                if (enabled && Build.VERSION.SDK_INT >= 33 && !notificationAllowed) {
                    notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            if (!notificationAllowed) {
                Text("Allow notifications in Android settings to receive reminders.", style = MaterialTheme.typography.bodySmall, color = WarmAmber)
                TextButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }) { Text("Open notification settings") }
            }
            Text("Reminders are scheduled on this device and may be delayed by Android battery controls.", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
        }
    }
}

@Composable
private fun ReminderToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.weight(1f).padding(end = 12.dp), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Switch(checked = checked, onCheckedChange = null)
    }
}

private fun hasUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(AppOpsManager::class.java)
    return appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName) == AppOpsManager.MODE_ALLOWED
}

private fun todayScreenTime(context: Context): Long {
    val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val end = System.currentTimeMillis()
    val manager = context.getSystemService(UsageStatsManager::class.java)
    return manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end).orEmpty().sumOf { it.totalTimeInForeground }
}

private fun screenTimeHistory(context: Context): Map<LocalDate, Long> {
    val today = LocalDate.now()
    val firstDay = today.minusDays(6)
    val zone = ZoneId.systemDefault()
    val start = firstDay.atStartOfDay(zone).toInstant().toEpochMilli()
    val end = System.currentTimeMillis()
    return context.getSystemService(UsageStatsManager::class.java)
        .queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end).orEmpty()
        .filter { it.totalTimeInForeground > 0 }
        .groupBy { Instant.ofEpochMilli(it.lastTimeUsed).atZone(zone).toLocalDate() }
        .mapValues { (_, rows) -> rows.sumOf { it.totalTimeInForeground } }
}

private fun formatScreenTime(millis: Long): String {
    val minutes = millis / 60_000
    val hours = minutes / 60
    return if (hours > 0) "${hours}h ${minutes % 60}m" else "${minutes}m"
}
