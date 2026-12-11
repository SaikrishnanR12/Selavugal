package com.sai.selavugal.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sai.selavugal.data.Expense
import com.sai.selavugal.data.ExpenseSource
import com.sai.selavugal.data.ItemCategory
import com.sai.selavugal.ui.components.AddExpenseSheet
import com.sai.selavugal.ui.components.BudgetMissedCard
import com.sai.selavugal.ui.components.BudgetPromptCard
import com.sai.selavugal.ui.components.BudgetSetupSheet
import com.sai.selavugal.ui.components.GroupedExpenseRowContent
import com.sai.selavugal.ui.components.ItemHistoryDialog
import com.sai.selavugal.ui.components.ReportPeriodMenu
import com.sai.selavugal.ui.components.ReportSheet
import com.sai.selavugal.ui.components.SmartBudgetCard
import com.sai.selavugal.ui.components.StatChip
import com.sai.selavugal.ui.components.SwipeToDeleteRow
import com.sai.selavugal.ui.theme.Gold
import com.sai.selavugal.ui.theme.Violet
import com.sai.selavugal.util.computeBudgetStatus
import com.sai.selavugal.util.formatRupee
import com.sai.selavugal.util.periodLabelAndExpenses
import com.sai.selavugal.util.GroupedEntry
import com.sai.selavugal.util.groupByItem
import com.sai.selavugal.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private data class PendingOverspend(
    val item: String,
    val qty: Int,
    val cost: Double,
    val shortfall: Double,
    val category: ItemCategory,
    val isWayOver: Boolean = false
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TodayScreen(viewModel: ExpenseViewModel) {
    val allExpenses by viewModel.expenses.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val savingsBalance by viewModel.savingsBalance.collectAsState()
    val budgetRevisions by viewModel.budgetRevisions.collectAsState()
    var showRevisions by remember { mutableStateOf(false) }
    val today = remember { LocalDate.now() }
    val todayEpoch = remember { today.toEpochDay() }
    val currentYearMonth = remember { YearMonth.now() }
    val monthLabel = remember { today.format(DateTimeFormatter.ofPattern("MMMM yyyy")) }

    // Budget can normally only be set/edited on the 1st of the month. One-off exception for
    // September 2026: the window is open from the 1st through the 15th instead, then locks.
    val isSeptember2026 = today.year == 2026 && today.monthValue == 9
    val isFirstOfMonth = if (isSeptember2026) today.dayOfMonth <= 15 else today.dayOfMonth == 1

    val expenses = remember(allExpenses) { allExpenses.filter { it.source == ExpenseSource.BUDGET } }
    val todaysEntries = remember(expenses) { expenses.filter { it.epochDay == todayEpoch } }
    val groupedToday = remember(todaysEntries) { groupByItem(todaysEntries) }
    val total = remember(todaysEntries) { todaysEntries.sumOf { it.qty * it.cost } }
    var showSheet by remember { mutableStateOf(false) }
    var showReportMenu by remember { mutableStateOf(false) }
    var showReport by remember { mutableStateOf(false) }
    var reportTitle by remember { mutableStateOf("") }
    var reportPeriod by remember { mutableStateOf(com.sai.selavugal.util.ReportPeriod.DAY) }
    var reportEntries by remember { mutableStateOf(listOf<Expense>()) }
    var showBudgetSheet by remember { mutableStateOf(false) }
    var pendingOverspend by remember { mutableStateOf<PendingOverspend?>(null) }
    var blockedMessage by remember { mutableStateOf<String?>(null) }
    var flashDelta by remember { mutableStateOf<Double?>(null) }
    var historyFor by remember { mutableStateOf<GroupedEntry?>(null) }

    val currentBudget = remember(budgets) { budgets.find { it.yearMonth == currentYearMonth.toString() } }
    val monthExpenses = remember(expenses) {
        expenses.filter {
            val d = LocalDate.ofEpochDay(it.epochDay)
            d.year == currentYearMonth.year && d.monthValue == currentYearMonth.monthValue
        }
    }
    val budgetStatus = remember(currentBudget, monthExpenses, today) {
        currentBudget?.let { computeBudgetStatus(it.amount, monthExpenses, today) }
    }

    fun tryAdd(item: String, qty: Int, cost: Double, category: ItemCategory) {
        val lineTotal = qty * cost
        val status = budgetStatus
        if (status == null) {
            viewModel.addExpense(item, qty, cost, todayEpoch, category = category)
            flashDelta = -lineTotal
            return
        }
        val newSpent = status.spentToday + lineTotal
        if (newSpent <= status.dailyAllowance) {
            viewModel.addExpense(item, qty, cost, todayEpoch, category = category)
            flashDelta = -lineTotal
            return
        }
        val shortfall = newSpent - status.dailyAllowance
        // "Way more than intended": this one entry alone blows past today's whole allowance a
        // second time over. In that case, revising the rest of the month's budget is offered
        // alongside (or instead of) dipping into savings.
        val isWayOver = shortfall > status.dailyAllowance
        if (savingsBalance >= shortfall || isWayOver) {
            pendingOverspend = PendingOverspend(item, qty, cost, shortfall, category, isWayOver)
        } else {
            blockedMessage = "You've hit today's ${formatRupee(status.dailyAllowance)} limit and don't have enough " +
                "savings to cover the extra ${formatRupee(shortfall)} (savings: ${formatRupee(savingsBalance)})."
        }
    }

    Scaffold(
        floatingActionButton = {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                ExtendedFloatingActionButton(
                    onClick = { showSheet = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Add expense") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 20.dp, bottom = 96.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            today.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text("Today", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    Box {
                        IconButton(onClick = { showReportMenu = true }) {
                            Icon(Icons.Default.Description, contentDescription = "Generate report")
                        }
                        ReportPeriodMenu(
                            expanded = showReportMenu,
                            onDismiss = { showReportMenu = false },
                            onSelect = { period ->
                                val (label, filtered) = periodLabelAndExpenses(period, today, expenses)
                                reportTitle = label
                                reportPeriod = period
                                reportEntries = filtered
                                showReport = true
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatChip(
                        label = "Spent today",
                        value = formatRupee(total),
                        icon = Icons.Default.AccountBalanceWallet,
                        accent = Violet,
                        modifier = Modifier.weight(1f)
                    )
                    StatChip(
                        label = "Entries",
                        value = todaysEntries.size.toString(),
                        icon = Icons.Default.Receipt,
                        accent = Gold,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(16.dp))

                when {
                    budgetStatus != null -> SmartBudgetCard(
                        status = budgetStatus,
                        onEditBudget = if (isFirstOfMonth) ({ showBudgetSheet = true }) else null,
                        flashDelta = flashDelta,
                        onFlashConsumed = { flashDelta = null },
                        onViewRevisions = { showRevisions = true }
                    )
                    isFirstOfMonth -> BudgetPromptCard(
                        monthLabel = monthLabel,
                        onSetBudget = { showBudgetSheet = true }
                    )
                    else -> BudgetMissedCard(monthLabel = monthLabel)
                }

                Spacer(Modifier.height(20.dp))
            }

            if (todaysEntries.isEmpty()) {
                item {
                    Box(
                        Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.height(40.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "No entries yet. Tap + to add your first one.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(groupedToday, key = { it.item.lowercase() }) { group ->
                    Column(modifier = Modifier.animateItemPlacement()) {
                        SwipeToDeleteRow(onDelete = { group.entries.forEach { viewModel.deleteExpense(it) } }) {
                            GroupedExpenseRowContent(
                                itemName = group.item,
                                category = group.category,
                                totalQty = group.totalQty,
                                unitCost = group.unitCost,
                                totalCost = group.totalCost,
                                purchaseCount = group.entries.size,
                                onHistoryClick = { historyFor = group }
                            )
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (showSheet) {
        AddExpenseSheet(
            dateLabel = "For today",
            onDismiss = { showSheet = false },
            onAdd = { item, qty, cost, category -> tryAdd(item, qty, cost, category) }
        )
    }

    if (showRevisions) {
        com.sai.selavugal.ui.components.BudgetRevisionHistoryDialog(
            revisions = budgetRevisions,
            onDismiss = { showRevisions = false }
        )
    }

    historyFor?.let { group ->
        ItemHistoryDialog(itemName = group.item, entries = group.entries, onDismiss = { historyFor = null })
    }

    if (showReport) {
        ReportSheet(
            title = reportTitle,
            period = reportPeriod,
            refDate = today,
            expenses = reportEntries,
            onDismiss = { showReport = false }
        )
    }

    if (showBudgetSheet) {
        BudgetSetupSheet(
            monthLabel = monthLabel,
            currentAmount = currentBudget?.amount,
            onDismiss = { showBudgetSheet = false },
            onSave = { amount -> viewModel.setMonthlyBudget(currentYearMonth, amount) }
        )
    }

    pendingOverspend?.let { pending ->
        if (pending.isWayOver) {
            AlertDialog(
                onDismissRequest = { pendingOverspend = null },
                title = { Text("That's way over today's limit") },
                text = {
                    Text(
                        "\"${pending.item}\" pushes you ${formatRupee(pending.shortfall)} past today's allowance. " +
                            "You can cover it from savings (${formatRupee(savingsBalance)} available) just this once, " +
                            "or revise the rest of this month's budget down by ${formatRupee(pending.shortfall)} so " +
                            "every remaining day's allowance recalculates lower."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.addExpenseWithBudgetRevision(
                            pending.item, pending.qty, pending.cost, todayEpoch,
                            currentYearMonth, pending.shortfall, pending.category
                        )
                        flashDelta = -(pending.qty * pending.cost)
                        pendingOverspend = null
                    }) { Text("Revise budget") }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            if (savingsBalance >= pending.shortfall) {
                                viewModel.addExpenseUsingSavings(
                                    pending.item, pending.qty, pending.cost, todayEpoch, pending.shortfall, pending.category
                                )
                                flashDelta = -(pending.qty * pending.cost)
                            }
                            pendingOverspend = null
                        }, enabled = savingsBalance >= pending.shortfall) { Text("Use savings") }
                        TextButton(onClick = { pendingOverspend = null }) { Text("Cancel") }
                    }
                }
            )
        } else {
            AlertDialog(
                onDismissRequest = { pendingOverspend = null },
                title = { Text("Use savings?") },
                text = {
                    Text(
                        "You've hit today's limit. Use ${formatRupee(pending.shortfall)} from your savings " +
                            "(${formatRupee(savingsBalance)} available) to add \"${pending.item}\"?"
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.addExpenseUsingSavings(
                            pending.item, pending.qty, pending.cost, todayEpoch, pending.shortfall, pending.category
                        )
                        flashDelta = -(pending.qty * pending.cost)
                        pendingOverspend = null
                    }) { Text("Use savings") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingOverspend = null }) { Text("Cancel") }
                }
            )
        }
    }

    blockedMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { blockedMessage = null },
            title = { Text("Can't add this") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { blockedMessage = null }) { Text("OK") }
            }
        )
    }
}
