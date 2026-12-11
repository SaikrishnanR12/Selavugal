package com.sai.selavugal.util

import com.sai.selavugal.data.Expense
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class ReportPeriod(val label: String) {
    DAY("Day"), WEEK("Week"), MONTH("Month"), YEAR("Year")
}

/** Slices [all] down to the given [period] around [refDate], and builds a human title for it. */
fun periodLabelAndExpenses(
    period: ReportPeriod,
    refDate: LocalDate,
    all: List<Expense>
): Pair<String, List<Expense>> = when (period) {
    ReportPeriod.DAY -> {
        val label = refDate.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))
        label to all.filter { it.epochDay == refDate.toEpochDay() }
    }
    ReportPeriod.WEEK -> {
        val weekStart = refDate.startOfWeek()
        val weekEnd = weekStart.plusDays(6)
        val label = "Week of ${weekStart.format(DateTimeFormatter.ofPattern("d MMM"))} \u2013 " +
            weekEnd.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
        label to all.filter { it.epochDay in weekStart.toEpochDay()..weekEnd.toEpochDay() }
    }
    ReportPeriod.MONTH -> {
        val label = refDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        label to all.filter {
            val d = LocalDate.ofEpochDay(it.epochDay)
            d.year == refDate.year && d.monthValue == refDate.monthValue
        }
    }
    ReportPeriod.YEAR -> {
        val label = refDate.year.toString()
        label to all.filter { LocalDate.ofEpochDay(it.epochDay).year == refDate.year }
    }
}

/** Subfolder name under Downloads/Selavugal/Reports/ that a report of this period is saved into. */
fun reportFolderName(period: ReportPeriod): String = when (period) {
    ReportPeriod.DAY -> "Daily Reports"
    ReportPeriod.WEEK -> "Weekly Reports"
    ReportPeriod.MONTH -> "Monthly Reports"
    ReportPeriod.YEAR -> "Yearly Reports"
}

/** File name (without extension) for a report of this period, e.g. "14.09.2026 (Monday) - Daily Report". */
fun reportFileBaseName(period: ReportPeriod, refDate: LocalDate): String = when (period) {
    ReportPeriod.DAY -> {
        val datePart = refDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        val dayPart = refDate.format(DateTimeFormatter.ofPattern("EEEE"))
        "$datePart ($dayPart) - Daily Report"
    }
    ReportPeriod.WEEK -> {
        val start = refDate.startOfWeek()
        val end = start.plusDays(6)
        val startPart = start.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        val endPart = end.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        "$startPart to $endPart - Weekly Report"
    }
    ReportPeriod.MONTH -> {
        val part = refDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        "$part - Monthly Report"
    }
    ReportPeriod.YEAR -> "${refDate.year} - Yearly Report"
}
