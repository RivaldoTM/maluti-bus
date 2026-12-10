package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

actual fun formatTime(millis: Long): String {
    val date = Date(millis)
    val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return formatter.format(date)
}

actual fun getMinutesOffset(millis: Long, minutes: Int): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis
    calendar.add(Calendar.MINUTE, minutes)
    return calendar.timeInMillis
}

actual fun getCurrentTimeMillis(): Long = System.currentTimeMillis()
