package com.sai.selavugal.util

import com.sai.selavugal.data.Expense
import com.sai.selavugal.data.ExpenseSource
import com.sai.selavugal.data.MonthlyBudget
import com.sai.selavugal.data.SavingsTransaction
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * The daily-budget engine.
 *
 * Simple and fixed: the month's budget is split evenly across every day in the month
 * (dailyAllowance = monthlyBudget / daysInMonth). That number does NOT change based on how
 * much you spent on other days - if you spend less than your allowance on a day, the leftover
 * rolls into your Savings pot (see [computeRolloverTransactions]); if you want to spend more
 * than today's allowance, that excess can only come out of Savings, never by borrowing from
 * the rest of the month.
 */

enum class BudgetTrend { AHEAD, ON_TRACK, BEHIND, OVER }

data class BudgetStatus(
    val monthlyBudget: Double,
    val daysInMonth: Int,
    val dayOfMonth: Int,
    val dailyAllowance: Double,
    val spentToday: Double,
    val spentThisMonth: Double,
    val remainingBudget: Double
) {
    val leftToSpendToday: Double get() = dailyAllowance - spentToday

    val usedFractionOfToday: Float
        get() = if (dailyAllowance <= 0.0) {
            if (spentToday > 0.0) 1.5f else 0f
        } else (spentToday / dailyAllowance).toFloat().coerceIn(0f, 1.5f)

    val trend: BudgetTrend
        get() = when {
            remainingBudget < 0.0 -> BudgetTrend.OVER
            spentToday > dailyAllowance -> BudgetTrend.BEHIND
            spentToday <= dailyAllowance * 0.7 -> BudgetTrend.AHEAD
            else -> BudgetTrend.ON_TRACK
        }

    val message: String
        get() = when {
            remainingBudget < 0.0 ->
                "You're over this month's budget by ${formatRupee(-remainingBudget)}."
            leftToSpendToday < 0.0 ->
                "You've used today's ${formatRupee(dailyAllowance)} allowance and dipped into savings for the rest."
            leftToSpendToday == 0.0 ->
                "You've used up today's ${formatRupee(dailyAllowance)} allowance exactly."
            else ->
                "You have ${formatRupee(leftToSpendToday)} left of today's ${formatRupee(dailyAllowance)} allowance."
        }
}

/**
 * Computes today's fixed allowance and how it's being used. The allowance itself never
 * changes based on past over/under-spend - only [remainingBudget] (the month-wide picture)
 * reflects the running total.
 */
fun computeBudgetStatus(
    monthlyBudget: Double,
    expensesThisMonth: List<Expense>,
    today: LocalDate
): BudgetStatus {
    val daysInMonth = today.lengthOfMonth()
    val dayOfMonth = today.dayOfMonth
    val todayEpoch = today.toEpochDay()

    val dailyAllowance = if (daysInMonth > 0) monthlyBudget / daysInMonth else 0.0
    val spentToday = expensesThisMonth.filter { it.epochDay == todayEpoch }.sumOf { it.qty * it.cost }
    val spentThisMonth = expensesThisMonth.sumOf { it.qty * it.cost }
    val remainingBudget = monthlyBudget - spentThisMonth

    return BudgetStatus(
        monthlyBudget = monthlyBudget,
        daysInMonth = daysInMonth,
        dayOfMonth = dayOfMonth,
        dailyAllowance = dailyAllowance,
        spentToday = spentToday,
        spentThisMonth = spentThisMonth,
        remainingBudget = remainingBudget
    )
}

/**
 * Looks at every fully-completed day between (lastProcessedEpochDay, todayEpochDay) and, for
 * any day that had an active monthly budget, works out that day's leftover
 * (dailyAllowance - what was actually spent that day) and turns it into a savings deposit.
 * Days where more than the allowance was spent (already covered via a real-time savings
 * withdrawal - see the add-expense flow) contribute nothing here, positive or negative.
 *
 * [lastProcessedEpochDay] is null the very first time the app runs this - in that case we
 * don't retroactively backfill all of history, we just start counting from today onward.
 */
fun computeRolloverTransactions(
    lastProcessedEpochDay: Long?,
    todayEpochDay: Long,
    budgets: List<MonthlyBudget>,
    allExpenses: List<Expense>
): List<SavingsTransaction> {
    if (lastProcessedEpochDay == null) return emptyList()

    val startDay = lastProcessedEpochDay + 1
    if (startDay >= todayEpochDay) return emptyList()

    val budgetsByMonth = budgets.associateBy { it.yearMonth }
    val result = mutableListOf<SavingsTransaction>()

    for (epochDay in startDay until todayEpochDay) {
        val date = LocalDate.ofEpochDay(epochDay)
        val yearMonth = YearMonth.from(date).toString()
        val budget = budgetsByMonth[yearMonth] ?: continue
        if (epochDay < budget.startEpochDay) continue

        val daysInMonth = date.lengthOfMonth()
        val dailyAllowance = if (daysInMonth > 0) budget.amount / daysInMonth else 0.0
        val spent = allExpenses
            .filter { it.epochDay == epochDay && it.source == ExpenseSource.BUDGET }
            .sumOf { it.qty * it.cost }
        val leftover = dailyAllowance - spent

        if (leftover > 0.0) {
            result += SavingsTransaction(
                epochDay = epochDay,
                amount = leftover,
                note = "Leftover from ${date.format(DateTimeFormatter.ofPattern("d MMM"))}",
                createdAt = System.currentTimeMillis()
            )
        }
    }
    return result
}
