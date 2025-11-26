package com.example.fitquest.module6and7.functions

import android.icu.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun getStartOfWeekMillis(): Long {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return calendar.timeInMillis
}

fun getEndOfWeekMillis(): Long {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        add(Calendar.DAY_OF_WEEK, 6)
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }
    return calendar.timeInMillis
}

fun millisToDayOfWeek(millis: Long): String {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = millis
    }
    return SimpleDateFormat("EEEE", Locale.getDefault()).format(calendar.time)
}

fun getCurrentWeekBounds(): Pair<Long, Long> {
    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.SUNDAY
        timeZone = TimeZone.getTimeZone("Asia/Manila")

        // Start of week (Sunday 00:00:00)
        set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val startOfWeek = calendar.timeInMillis

    // End of week (Saturday 23:59:59)
    calendar.add(Calendar.DAY_OF_WEEK, 6)
    calendar.set(Calendar.HOUR_OF_DAY, 23)
    calendar.set(Calendar.MINUTE, 59)
    calendar.set(Calendar.SECOND, 59)
    calendar.set(Calendar.MILLISECOND, 999)
    val endOfWeek = calendar.timeInMillis

    return Pair(startOfWeek, endOfWeek)
}

fun getDayOfWeekFromTimestamp(millis: Long): String {
    return SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(millis))
}

fun getCurrentWeekId(): String {
    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.SUNDAY
    }
    val year = calendar.get(Calendar.YEAR)
    val week = calendar.get(Calendar.WEEK_OF_YEAR)
    return "$year-W$week"
}

fun isEndOfWeek(): Boolean {
    val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    return currentDay == Calendar.SUNDAY || currentDay == Calendar.MONDAY
}
