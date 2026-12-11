package com.sai.selavugal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Which "wallet" an entry belongs to: the budget-tracked spend, or the separate cash-on-hand tally. */
enum class ExpenseSource { BUDGET, CASH }

/** User-chosen category for an entry, picked explicitly when adding it (not guessed from the name). */
enum class ItemCategory { FOOD, STATIONERY }

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val item: String,
    val qty: Int,
    val cost: Double,
    val epochDay: Long,   // LocalDate.toEpochDay() -- the calendar day this entry belongs to
    val createdAt: Long,  // System.currentTimeMillis() -- for ordering within a day, and for per-purchase history
    val source: ExpenseSource = ExpenseSource.BUDGET,
    val category: ItemCategory = ItemCategory.FOOD
)
