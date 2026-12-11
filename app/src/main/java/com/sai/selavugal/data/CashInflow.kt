package com.sai.selavugal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Cash the user has physically received/topped up with, recorded so the Cash balance stays accurate. */
@Entity(tableName = "cash_inflows")
data class CashInflow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val epochDay: Long,
    val createdAt: Long
)
