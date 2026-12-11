package com.sai.selavugal.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sai.selavugal.data.AppDatabase
import com.sai.selavugal.data.AppPrefs
import com.sai.selavugal.data.BudgetRevision
import com.sai.selavugal.data.CashInflow
import com.sai.selavugal.data.Expense
import com.sai.selavugal.data.ExpenseSource
import com.sai.selavugal.data.MonthlyBudget
import com.sai.selavugal.data.SavingsTransaction
import com.sai.selavugal.repository.BudgetRepository
import com.sai.selavugal.repository.CashRepository
import com.sai.selavugal.repository.ExpenseRepository
import com.sai.selavugal.repository.SavingsRepository
import com.sai.selavugal.util.computeRolloverTransactions
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExpenseRepository
    private val budgetRepository: BudgetRepository
    private val savingsRepository: SavingsRepository
    private val cashRepository: CashRepository
    private val appPrefs = AppPrefs(application)

    val expenses: StateFlow<List<Expense>>
    val budgets: StateFlow<List<MonthlyBudget>>
    val savings: StateFlow<List<SavingsTransaction>>
    val savingsBalance: StateFlow<Double>
    val cashInflows: StateFlow<List<CashInflow>>
    val budgetRevisions: StateFlow<List<BudgetRevision>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = ExpenseRepository(db.expenseDao())
        budgetRepository = BudgetRepository(db.budgetDao(), db.budgetRevisionDao())
        savingsRepository = SavingsRepository(db.savingsDao())
        cashRepository = CashRepository(db.cashInflowDao())

        expenses = repository.allExpenses.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        budgets = budgetRepository.allBudgets.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        savings = savingsRepository.allTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        savingsBalance = savingsRepository.balance.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )
        cashInflows = cashRepository.allInflows.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        budgetRevisions = budgetRepository.allRevisions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        runSavingsRollover(db)
    }

    /**
     * Catches up the Savings pot for every fully-completed day since the last time this ran,
     * turning any day's unspent daily allowance into a savings deposit. Runs once per app
     * start; safe to call even if there's nothing to catch up on.
     */
    private fun runSavingsRollover(db: AppDatabase) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val todayEpoch = today.toEpochDay()
            val lastProcessed = appPrefs.lastSavingsRolloverEpochDay

            if (lastProcessed == null) {
                // First run ever: don't backfill all history, just start counting from today.
                appPrefs.lastSavingsRolloverEpochDay = todayEpoch - 1
                return@launch
            }

            val allExpenses = db.expenseDao().getAllOnce()
            val allBudgets = db.budgetDao().getAllOnce()
            val rollovers = computeRolloverTransactions(lastProcessed, todayEpoch, allBudgets, allExpenses)
            savingsRepository.addAll(rollovers)
            appPrefs.lastSavingsRolloverEpochDay = todayEpoch - 1
        }
    }

    fun addExpense(
        item: String,
        qty: Int,
        cost: Double,
        epochDay: Long,
        source: ExpenseSource = ExpenseSource.BUDGET,
        category: com.sai.selavugal.data.ItemCategory = com.sai.selavugal.data.ItemCategory.FOOD
    ) {
        viewModelScope.launch {
            repository.add(
                Expense(
                    item = item,
                    qty = qty,
                    cost = cost,
                    epochDay = epochDay,
                    createdAt = System.currentTimeMillis(),
                    source = source,
                    category = category
                )
            )
        }
    }

    /**
     * Adds a budget expense that goes over today's fixed allowance, paying the [shortfall]
     * out of savings. Assumes the caller already confirmed this with the user and already
     * checked savingsBalance >= shortfall.
     */
    fun addExpenseUsingSavings(
        item: String,
        qty: Int,
        cost: Double,
        epochDay: Long,
        shortfall: Double,
        category: com.sai.selavugal.data.ItemCategory = com.sai.selavugal.data.ItemCategory.FOOD
    ) {
        viewModelScope.launch {
            repository.add(
                Expense(
                    item = item,
                    qty = qty,
                    cost = cost,
                    epochDay = epochDay,
                    createdAt = System.currentTimeMillis(),
                    source = ExpenseSource.BUDGET,
                    category = category
                )
            )
            savingsRepository.add(
                SavingsTransaction(
                    epochDay = epochDay,
                    amount = -shortfall,
                    note = "Used for $item",
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    /**
     * Adds a budget expense that blows way past today's allowance, and -- instead of covering it
     * from savings -- permanently lowers the rest of this month's budget by the [overspendAmount],
     * so every future day's fixed allowance recalculates lower from here on. Logs a BudgetRevision
     * row so this is visible in history at any time.
     */
    fun addExpenseWithBudgetRevision(
        item: String,
        qty: Int,
        cost: Double,
        epochDay: Long,
        yearMonth: YearMonth,
        overspendAmount: Double,
        category: com.sai.selavugal.data.ItemCategory = com.sai.selavugal.data.ItemCategory.FOOD
    ) {
        viewModelScope.launch {
            repository.add(
                Expense(
                    item = item,
                    qty = qty,
                    cost = cost,
                    epochDay = epochDay,
                    createdAt = System.currentTimeMillis(),
                    source = ExpenseSource.BUDGET,
                    category = category
                )
            )
            budgetRepository.reviseBudgetForOverspend(
                yearMonth = yearMonth.toString(),
                epochDay = epochDay,
                overspendAmount = overspendAmount,
                itemName = item
            )
        }
    }

    fun addCashExpense(
        item: String,
        qty: Int,
        cost: Double,
        epochDay: Long,
        category: com.sai.selavugal.data.ItemCategory = com.sai.selavugal.data.ItemCategory.FOOD
    ) {
        addExpense(item, qty, cost, epochDay, source = ExpenseSource.CASH, category = category)
    }

    fun addCashInflow(amount: Double, epochDay: Long) {
        viewModelScope.launch {
            cashRepository.addInflow(
                CashInflow(amount = amount, epochDay = epochDay, createdAt = System.currentTimeMillis())
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { repository.remove(expense) }
    }

    /** Sets (or updates) the pocket-money / budget for a given month, e.g. YearMonth.now(). */
    fun setMonthlyBudget(yearMonth: YearMonth, amount: Double) {
        viewModelScope.launch {
            budgetRepository.setBudget(
                yearMonth.toString(),
                amount,
                todayEpochDay = LocalDate.now().toEpochDay()
            )
        }
    }
}
