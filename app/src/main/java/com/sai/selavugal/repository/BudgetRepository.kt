package com.sai.selavugal.repository

import com.sai.selavugal.data.BudgetDao
import com.sai.selavugal.data.BudgetRevision
import com.sai.selavugal.data.BudgetRevisionDao
import com.sai.selavugal.data.MonthlyBudget
import kotlinx.coroutines.flow.Flow

class BudgetRepository(
    private val dao: BudgetDao,
    private val revisionDao: BudgetRevisionDao? = null
) {
    val allBudgets: Flow<List<MonthlyBudget>> = dao.getAll()
    val allRevisions: Flow<List<BudgetRevision>> = revisionDao?.getAll() ?: kotlinx.coroutines.flow.flowOf(emptyList())

    /**
     * Sets/updates the budget for [yearMonth]. [todayEpochDay] is only used the *first* time a
     * budget is created for this month - it's stored as the "start day" so BudgetEngine knows how
     * many days of the month had already gone by before tracking began. If a budget already
     * exists for this month (the user is just editing the amount), the original start day is
     * kept untouched.
     */
    suspend fun setBudget(yearMonth: String, amount: Double, todayEpochDay: Long) {
        val existing = dao.findByMonth(yearMonth)
        dao.upsert(
            MonthlyBudget(
                yearMonth = yearMonth,
                amount = amount,
                startEpochDay = existing?.startEpochDay ?: todayEpochDay
            )
        )
    }

    /**
     * "Revises" the budget after a way-bigger-than-usual overspend: subtracts [overspendAmount]
     * straight off this month's budget total, so from this point on the fixed daily allowance
     * (amount / daysInMonth) is recalculated lower for the rest of the month. Logs a
     * [BudgetRevision] row so the change is visible in history. Returns the new amount, or null
     * if there was no budget row for this month to revise.
     */
    suspend fun reviseBudgetForOverspend(
        yearMonth: String,
        epochDay: Long,
        overspendAmount: Double,
        itemName: String
    ): Double? {
        val existing = dao.findByMonth(yearMonth) ?: return null
        val newAmount = (existing.amount - overspendAmount).coerceAtLeast(0.0)
        dao.upsert(existing.copy(amount = newAmount))
        revisionDao?.insert(
            BudgetRevision(
                yearMonth = yearMonth,
                epochDay = epochDay,
                previousAmount = existing.amount,
                newAmount = newAmount,
                overspendAmount = overspendAmount,
                itemName = itemName,
                createdAt = System.currentTimeMillis()
            )
        )
        return newAmount
    }
}
