package com.sai.selavugal.util

import java.time.LocalDate
import java.util.Locale

val MONTH_LABELS = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
val WEEKDAY_LABELS = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")

fun formatRupee(amount: Double): String {
    val rounded = Math.round(amount * 100) / 100.0
    return if (rounded == Math.floor(rounded)) {
        "\u20B9" + String.format(Locale.US, "%,.0f", rounded)
    } else {
        "\u20B9" + String.format(Locale.US, "%,.2f", rounded)
    }
}

fun LocalDate.startOfWeek(): LocalDate {
    val dow = this.dayOfWeek.value // Mon=1..Sun=7
    return this.minusDays((dow - 1).toLong())
}
