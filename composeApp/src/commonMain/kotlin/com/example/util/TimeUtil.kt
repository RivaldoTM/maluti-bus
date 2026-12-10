package com.example.util

expect fun formatTime(millis: Long): String
expect fun getMinutesOffset(millis: Long, minutes: Int): Long
expect fun getCurrentTimeMillis(): Long
