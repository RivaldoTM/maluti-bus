package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun formatDate(millis: Long): String {
    val date = Date(millis)
    val formatter = SimpleDateFormat("MMM d • hh:mm a", Locale.getDefault())
    return formatter.format(date)
}
