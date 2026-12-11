package com.sai.selavugal.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sai.selavugal.data.ExpenseSource
import com.sai.selavugal.ui.components.AddExpenseSheet
import com.sai.selavugal.ui.components.AnimatedBalanceDisplay
import com.sai.selavugal.ui.components.CashInflowSheet
import com.sai.selavugal.ui.components.ExpenseRowContent
import com.sai.selavugal.ui.components.ReportPeriodMenu
import com.sai.selavugal.ui.components.ReportSheet
import com.sai.selavugal.ui.components.SwipeToDeleteRow
import com.sai.selavugal.ui.theme.PaperRaised
import com.sai.selavugal.ui.theme.Violet
import com.sai.selavugal.util.periodLabelAndExpenses
import com.sai.selavugal.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CashScreen(viewModel: ExpenseViewModel) {
    val expenses by viewModel.expenses.collectAsState()
    val inflows by viewModel.cashInflows.collectAsState()
    val today = remember { LocalDate.now() }
    val todayEpoch = remember { today.toEpochDay() }

    val cashExpenses = remember(expenses) { expenses.filter { it.source == ExpenseSource.CASH } }
    val cashBalance = remember(cashExpenses, inflows) {
        inflows.sumOf { it.amount } - cashExpenses.sumOf { it.qty * it.cost }
    }
    val sortedEntries = remember(cashExpenses) {
        cashExpenses.sortedWith(compareByDescending<com.sai.selavugal.data.Expense> { it.epochDay }.thenByDescending { it.createdAt })
    }

    var showAddSheet by remember { mutableStateOf(false) }
    var showInflowSheet by remember { mutableStateOf(false) }
    var showReportMenu by remember { mutableStateOf(false) }
    var showReport by remember { mutableStateOf(false) }
    var reportTitle by remember { mutableStateOf("") }
    var reportPeriod by remember { mutableStateOf(com.sai.selavugal.util.ReportPeriod.DAY) }
    var reportEntries by remember { mutableStateOf(listOf<com.sai.selavugal.data.Expense>()) }
    var flashDelta by remember { mutableStateOf<Double?>(null) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add expense") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cash", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Box {
                    IconButton(onClick = { showReportMenu = true }) {
                        Icon(Icons.Default.Description, contentDescription = "Generate report")
                    }
                    ReportPeriodMenu(
                        expanded = showReportMenu,
                        onDismiss = { showReportMenu = false },
                        onSelect = { period ->
                            val (label, filtered) = periodLabelAndExpenses(period, today, cashExpenses)
                            reportTitle = label
                            reportPeriod = period
                            reportEntries = filtered
                            showReport = true
                        }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(PaperRaised)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Violet)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Cash I have", style = MaterialTheme.typography.bodyMedium)
                            AnimatedBalanceDisplay(
                                value = cashBalance,
                                flashDelta = flashDelta,
                                onFlashConsumed = { flashDelta = null },
                                valueStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                valueColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    OutlinedButton(onClick = { showInflowSheet = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.height(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Entries", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))

            if (sortedEntries.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.height(40.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No cash entries yet.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(sortedEntries, key = { it.id }) { entry ->
                        val entryDate = LocalDate.ofEpochDay(entry.epochDay)
                        Column {
                            SwipeToDeleteRow(onDelete = { viewModel.deleteExpense(entry) }) {
                                ExpenseRowContent(
                                    entry = entry,
                                    dateLabel = entryDate.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddExpenseSheet(
            dateLabel = "For today",
            onDismiss = { showAddSheet = false },
            onAdd = { item, qty, cost, category ->
                viewModel.addCashExpense(item, qty, cost, todayEpoch, category)
                flashDelta = -(qty * cost)
            }
        )
    }

    if (showInflowSheet) {
        CashInflowSheet(
            dateLabel = "For today",
            onDismiss = { showInflowSheet = false },
            onAdd = { amount -> viewModel.addCashInflow(amount, todayEpoch) }
        )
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
}
