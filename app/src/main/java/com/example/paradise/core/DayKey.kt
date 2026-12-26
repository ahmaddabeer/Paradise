package com.example.paradise.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object DayKey {
    private val zone = TimeZone.getTimeZone("Asia/Kolkata")

    private fun format(c: Calendar): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = zone }.format(c.time)

    fun today(): String = format(Calendar.getInstance(zone))

    fun daysAgo(n: Int): String =
        format(Calendar.getInstance(zone).apply { add(Calendar.DAY_OF_YEAR, -n) })

    fun monthStart(): String =
        format(Calendar.getInstance(zone).apply { set(Calendar.DAY_OF_MONTH, 1) })
}