package com.sai.selavugal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * The pocket-money / budget the user set for a given month.
 * [yearMonth] is stored as "yyyy-MM" (e.g. "2026-09") so each month has exactly one row.
 *
 * [startEpochDay] is the epoch day (java.time.LocalDate.toEpochDay()) on which the user first
 * set this budget. If that's mid-month (e.g. the budget is set on the 15th of a 30-day month),
 * the days before it (1st-14th) are treated as already "used up" their share of the budget even
 * though no expenses were logged for them - see BudgetEngine for how that's applied. Editing the
 * amount later does NOT change this date; it's fixed the first time a budget is set for the month.
 */
@Entity(tableName = "monthly_budgets")
data class MonthlyBudget(
    @PrimaryKey val yearMonth: String,
    val amount: Double,
    val startEpochDay: Long
)
