package com.thept.app.core.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JavaTextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Utility functions for date formatting and manipulation.
 */
object DateUtils {

    private val fullDateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
    private val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
    private val monthDayFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    private val chartDateFormatter = DateTimeFormatter.ofPattern("M/d", Locale.getDefault())

    fun formatFullDate(date: LocalDate): String = date.format(fullDateFormatter)

    fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)

    fun formatMonthDay(date: LocalDate): String = date.format(monthDayFormatter)

    fun formatChartDate(date: LocalDate): String = date.format(chartDateFormatter)

    /**
     * Returns a human-readable relative date string.
     * "Today", "Yesterday", "3 days ago", or the formatted date.
     */
    fun getRelativeDateString(date: LocalDate): String {
        val today = LocalDate.now()
        val daysBetween = ChronoUnit.DAYS.between(date, today)

        return when {
            daysBetween == 0L -> "Today"
            daysBetween == 1L -> "Yesterday"
            daysBetween in 2..6 -> "$daysBetween days ago"
            daysBetween == 7L -> "1 week ago"
            else -> formatShortDate(date)
        }
    }

    /**
     * Returns a greeting based on the current time of day.
     */
    fun getGreeting(): String {
        val hour = LocalTime.now().hour
        return when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    /**
     * Returns the start of the current week (Monday).
     */
    fun getStartOfWeek(date: LocalDate = LocalDate.now()): LocalDate {
        return date.with(DayOfWeek.MONDAY)
    }

    /**
     * Returns the end of the current week (Sunday).
     */
    fun getEndOfWeek(date: LocalDate = LocalDate.now()): LocalDate {
        return date.with(DayOfWeek.SUNDAY)
    }

    /**
     * Generates a list of dates between start and end (inclusive).
     */
    fun dateRange(start: LocalDate, end: LocalDate): List<LocalDate> {
        val dates = mutableListOf<LocalDate>()
        var current = start
        while (!current.isAfter(end)) {
            dates.add(current)
            current = current.plusDays(1)
        }
        return dates
    }

    /**
     * Returns the day of week abbreviation ("Mon", "Tue", etc.)
     */
    fun getDayAbbreviation(date: LocalDate): String {
        return date.dayOfWeek.getDisplayName(JavaTextStyle.SHORT, Locale.getDefault())
    }

    /**
     * Returns the number of days from a date until today.
     */
    fun daysFromToday(date: LocalDate): Long {
        return ChronoUnit.DAYS.between(LocalDate.now(), date)
    }
}
