package com.example.util

import platform.Foundation.NSCalendar
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.dateByAddingUnit
import platform.Foundation.NSCalendarUnitMinute

actual fun formatTime(millis: Long): String {
    val date = NSDate.dateWithTimeIntervalSince1970(millis / 1000.0)
    val formatter = NSDateFormatter().apply {
        dateFormat = "hh:mm a"
        locale = NSLocale.currentLocale
    }
    return formatter.stringFromDate(date)
}

actual fun getMinutesOffset(millis: Long, minutes: Int): Long {
    val date = NSDate.dateWithTimeIntervalSince1970(millis / 1000.0)
    val calendar = NSCalendar.currentCalendar
    val newDate = calendar.dateByAddingUnit(
        unit = NSCalendarUnitMinute,
        value = minutes.toLong(),
        toDate = date,
        options = 0UL
    ) ?: date
    return (newDate.timeIntervalSince1970 * 1000.0).toLong()
}

actual fun getCurrentTimeMillis(): Long {
    return (NSDate().timeIntervalSince1970 * 1000.0).toLong()
}
