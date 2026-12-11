package com.sai.selavugal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single change to the savings pot.
 * [amount] is positive for a day's unspent leftover rolling in, negative for a withdrawal used
 * to cover an item that went over that day's fixed daily allowance.
 * [note] is a short human label shown in the Savings screen, e.g. "Leftover from 4 Sep" or
 * "Used for Samosa".
 */
@Entity(tableName = "savings_transactions")
data class SavingsTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val amount: Double,
    val note: String,
    val createdAt: Long
)
