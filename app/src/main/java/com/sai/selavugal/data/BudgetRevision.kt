package com.sai.selavugal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A record of one "revise the budget" event: the user spent way more than a day's fixed
 * allowance in one go, and instead of (or alongside) dipping into savings, chose to permanently
 * lower the rest of the month's budget by the overspent amount. Kept purely as a history log the
 * user can look back on -- it doesn't feed into any calculation itself; [MonthlyBudget.amount] is
 * what actually changed.
 */
@Entity(tableName = "budget_revisions")
data class BudgetRevision(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val yearMonth: String,
    val epochDay: Long,
    val previousAmount: Double,
    val newAmount: Double,
    val overspendAmount: Double,
    val itemName: String,
    val createdAt: Long
)
