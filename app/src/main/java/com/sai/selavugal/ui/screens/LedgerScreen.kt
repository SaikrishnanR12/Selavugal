package com.sai.selavugal.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sai.selavugal.data.Expense
import com.sai.selavugal.data.ExpenseSource
import com.sai.selavugal.ui.components.BarEntry
import com.sai.selavugal.ui.components.ExpenseRowContent
import com.sai.selavugal.ui.components.LedgerBarChart
import com.sai.selavugal.ui.components.ReportSheet
import com.sai.selavugal.ui.components.StatChip
import com.sai.selavugal.ui.theme.PaperRaised
import com.sai.selavugal.ui.theme.Violet
import com.sai.selavugal.ui.theme.StampRed
import com.sai.selavugal.util.MONTH_LABELS
import com.sai.selavugal.util.WEEKDAY_LABELS
import com.sai.selavugal.util.formatRupee
import com.sai.selavugal.util.startOfWeek
import com.sai.selavugal.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** What the full-page drill-down (opened from an "All entries \u2192" style row) should show:
 * either a flat, dated list of individual entries, or a list of period subtotals
 * (e.g. month-by-month, year-by-year). Only one of [entries] / [subtotals] is set. */
private data class DrillDown(
    val title: String,
    val entries: List<Expense>? = null,
    val subtotals: List<Pair<String, Double>>? = null,
    val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
)

/** A tappable summary row that opens the full drill-down page, used in place of cramming the
 * whole list into the tab. Shows a count so the tap target's purpose is obvious at a glance. */
@Composable
private fun DrillDownEntryRow(label: String, count: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PaperRaised, RoundedCornerShape(12.dp))
            .clickable(enabled = count > 0, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                if (count == 0) "No entries yet" else "$count ${if (count == 1) "entry" else "entries"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
        if (count > 0) {
            Icon(Icons.Default.ChevronRight, contentDescription = "Open $label")
        }
    }
}

private enum class LedgerTab { WEEK, MONTH, YEAR, ALL }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerScreen(viewModel: ExpenseViewModel) {
    val allExpenses by viewModel.expenses.collectAsState()
    val expenses = remember(allExpenses) { allExpenses.filter { it.source == ExpenseSource.BUDGET } }
    val budgets by viewModel.budgets.collectAsState()
    var tab by remember { mutableStateOf(LedgerTab.MONTH) }
    var refDate by remember { mutableStateOf(LocalDate.now()) }
    var showReport by remember { mutableStateOf(false) }
    var drillDown by remember { mutableStateOf<DrillDown?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ledger", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            IconButton(onClick = { showReport = true }) {
                Icon(Icons.Default.Description, contentDescription = "Generate report for this period")
            }
        }
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf(
                LedgerTab.WEEK to "Week",
                LedgerTab.MONTH to "Month",
                LedgerTab.YEAR to "Year",
                LedgerTab.ALL to "All"
            ).forEach { (t, label) ->
                FilterChip(
                    selected = t == tab,
                    onClick = { tab = t },
                    label = { Text(label) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = tab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "ledgerTab",
            modifier = Modifier.weight(1f)
        ) { currentTab ->
            when (currentTab) {
                LedgerTab.WEEK -> WeekView(expenses, refDate, onNav = { refDate = it }, onOpenEntries = { title, list ->
                    drillDown = DrillDown(title, entries = list, dateFormatter = DateTimeFormatter.ofPattern("EEE d MMM"))
                })
                LedgerTab.MONTH -> MonthView(expenses, refDate, budgets, onNav = { refDate = it }, onOpenEntries = { title, list ->
                    drillDown = DrillDown(title, entries = list, dateFormatter = DateTimeFormatter.ofPattern("d MMM"))
                })
                LedgerTab.YEAR -> YearView(expenses, refDate, onNav = { refDate = it }, onOpenSubtotals = { title, rows ->
                    drillDown = DrillDown(title, subtotals = rows)
                })
                LedgerTab.ALL -> AllTimeView(expenses, onOpenSubtotals = { title, rows ->
                    drillDown = DrillDown(title, subtotals = rows)
                })
            }
        }
    }

    if (showReport) {
        val (label, periodExpenses) = periodExpensesAndLabel(tab, refDate, expenses)
        // ReportSheet's period drives the PDF file name/folder and whether purchase timestamps
        // show a date as well as a time. Ledger's "All" tab has no direct equivalent -- it's
        // treated like a Year report for that purpose since it's the broadest existing bucket.
        val reportPeriod = when (tab) {
            LedgerTab.WEEK -> com.sai.selavugal.util.ReportPeriod.WEEK
            LedgerTab.MONTH -> com.sai.selavugal.util.ReportPeriod.MONTH
            LedgerTab.YEAR, LedgerTab.ALL -> com.sai.selavugal.util.ReportPeriod.YEAR
        }
        ReportSheet(
            title = label,
            period = reportPeriod,
            refDate = refDate,
            expenses = periodExpenses,
            onDismiss = { showReport = false }
        )
    }

    AnimatedVisibility(
        visible = drillDown != null,
        enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
    ) {
        drillDown?.let { dd ->
            LedgerDrillDownPage(drillDown = dd, onBack = { drillDown = null })
        }
    }
}

/** Full page shown when an "All entries \u2192" style row is tapped: either a flat dated list of
 * every individual entry, or a list of period subtotals \u2014 whichever the caller supplied. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LedgerDrillDownPage(drillDown: DrillDown, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(drillDown.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            drillDown.entries?.let { list ->
                val sorted = remember(list) {
                    list.sortedWith(compareByDescending<Expense> { it.epochDay }.thenByDescending { it.createdAt })
                }
                if (sorted.isEmpty()) {
                    EmptyNote("No entries in this period.")
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(sorted, key = { it.id }) { entry ->
                            ExpenseRowContent(
                                entry = entry,
                                dateLabel = LocalDate.ofEpochDay(entry.epochDay).format(drillDown.dateFormatter)
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
            drillDown.subtotals?.let { rows ->
                if (rows.isEmpty()) {
                    EmptyNote("No entries in this period.")
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(rows) { (label, amount) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    formatRupee(amount),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = StampRed
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

private fun periodExpensesAndLabel(
    tab: LedgerTab,
    refDate: LocalDate,
    allExpenses: List<Expense>
): Pair<String, List<Expense>> {
    return when (tab) {
        LedgerTab.WEEK -> {
            val weekStart = refDate.startOfWeek()
            val weekEnd = weekStart.plusDays(6)
            val label = "Week of ${weekStart.format(DateTimeFormatter.ofPattern("d MMM"))} \u2013 ${weekEnd.format(DateTimeFormatter.ofPattern("d MMM yyyy"))}"
            val filtered = allExpenses.filter { it.epochDay in weekStart.toEpochDay()..weekEnd.toEpochDay() }
            label to filtered
        }
        LedgerTab.MONTH -> {
            val label = refDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
            val filtered = allExpenses.filter {
                val d = LocalDate.ofEpochDay(it.epochDay)
                d.year == refDate.year && d.monthValue == refDate.monthValue
            }
            label to filtered
        }
        LedgerTab.YEAR -> {
            val label = refDate.year.toString()
            val filtered = allExpenses.filter { LocalDate.ofEpochDay(it.epochDay).year == refDate.year }
            label to filtered
        }
        LedgerTab.ALL -> "All time" to allExpenses
    }
}

@Composable
private fun PeriodNav(label: String, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrev) { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous period") }
        Text(label, style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = onNext) { Icon(Icons.Default.ChevronRight, contentDescription = "Next period") }
    }
}

@Composable
private fun StatRow(stats: List<Pair<String, String>>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        stats.forEach { (label, value) ->
            StatChip(label = label, value = value, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ChartAndStats(
    total: Double,
    entries: List<BarEntry>,
    barColor: Color,
    stats: List<Pair<String, String>>
) {
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    Text(
        formatRupee(total),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = StampRed
    )
    Spacer(Modifier.height(12.dp))
    LedgerBarChart(
        entries = entries,
        barColor = barColor,
        selectedIndex = selectedIndex,
        onBarClick = { index -> selectedIndex = if (selectedIndex == index) null else index }
    )
    Spacer(Modifier.height(16.dp))
    StatRow(stats)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun EmptyNote(text: String) {
    Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ExpenseListRows(items: List<Expense>, dateFormatter: DateTimeFormatter) {
    if (items.isEmpty()) {
        EmptyNote("No entries in this period.")
        return
    }
    val sorted = items.sortedWith(compareByDescending<Expense> { it.epochDay }.thenByDescending { it.createdAt })
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(sorted, key = { it.id }) { entry ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.item, style = MaterialTheme.typography.bodyLarge)
                    val dateLabel = LocalDate.ofEpochDay(entry.epochDay).format(dateFormatter)
                    Text("$dateLabel \u00B7 Qty ${entry.qty}", style = MaterialTheme.typography.bodyMedium)
                }
                Text(formatRupee(entry.qty * entry.cost), style = MaterialTheme.typography.labelLarge)
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun SubtotalRows(rows: List<Pair<String, Double>>) {
    if (rows.isEmpty()) {
        EmptyNote("No entries in this period.")
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(rows) { (label, amount) ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(label, style = MaterialTheme.typography.bodyLarge)
                Text(formatRupee(amount), style = MaterialTheme.typography.labelLarge)
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun WeekView(
    expenses: List<Expense>,
    refDate: LocalDate,
    onNav: (LocalDate) -> Unit,
    onOpenEntries: (String, List<Expense>) -> Unit
) {
    val weekStart = refDate.startOfWeek()
    val weekEnd = weekStart.plusDays(6)
    val weekExpenses = remember(expenses, weekStart) {
        expenses.filter { it.epochDay in weekStart.toEpochDay()..weekEnd.toEpochDay() }
    }
    val byDay = remember(weekExpenses, weekStart) {
        (0..6).map { i ->
            val day = weekStart.plusDays(i.toLong())
            val dayTotal = weekExpenses.filter { it.epochDay == day.toEpochDay() }.sumOf { it.qty * it.cost }
            BarEntry(WEEKDAY_LABELS[i], dayTotal)
        }
    }
    val total = weekExpenses.sumOf { it.qty * it.cost }
    val label = "${weekStart.format(DateTimeFormatter.ofPattern("d MMM"))} \u2013 ${weekEnd.format(DateTimeFormatter.ofPattern("d MMM"))}"
    val highestDay = byDay.maxOfOrNull { it.value } ?: 0.0
    val stats = listOf(
        "Avg/day" to formatRupee(total / 7),
        "Best day" to formatRupee(highestDay),
        "Entries" to weekExpenses.size.toString()
    )

    Column(Modifier.fillMaxSize()) {
        PeriodNav(label = label, onPrev = { onNav(refDate.minusWeeks(1)) }, onNext = { onNav(refDate.plusWeeks(1)) })
        Spacer(Modifier.height(12.dp))
        ChartAndStats(total, byDay, Violet, stats)
        Spacer(Modifier.height(8.dp))
        DrillDownEntryRow("All entries", weekExpenses.size) { onOpenEntries("Week of $label", weekExpenses) }
    }
}

@Composable
private fun MonthView(
    expenses: List<Expense>,
    refDate: LocalDate,
    budgets: List<com.sai.selavugal.data.MonthlyBudget> = emptyList(),
    onNav: (LocalDate) -> Unit,
    onOpenEntries: (String, List<Expense>) -> Unit
) {
    val year = refDate.year
    val month = refDate.monthValue
    val daysInMonth = refDate.lengthOfMonth()
    val weeksCount = ((daysInMonth - 1) / 7) + 1

    val monthExpenses = remember(expenses, year, month) {
        expenses.filter {
            val d = LocalDate.ofEpochDay(it.epochDay)
            d.year == year && d.monthValue == month
        }
    }
    val byWeek = remember(monthExpenses, weeksCount) {
        (0 until weeksCount).map { weekIdx ->
            val weekTotal = monthExpenses.filter {
                (LocalDate.ofEpochDay(it.epochDay).dayOfMonth - 1) / 7 == weekIdx
            }.sumOf { it.qty * it.cost }
            BarEntry("Wk ${weekIdx + 1}", weekTotal)
        }
    }
    val total = monthExpenses.sumOf { it.qty * it.cost }
    val label = refDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    val highestWeek = byWeek.maxOfOrNull { it.value } ?: 0.0
    val monthBudget = remember(budgets, year, month) {
        budgets.find { it.yearMonth == java.time.YearMonth.of(year, month).toString() }
    }
    val stats = buildList {
        add("Avg/day" to formatRupee(total / daysInMonth))
        add("Best week" to formatRupee(highestWeek))
        if (monthBudget != null && monthBudget.amount > 0) {
            val pct = ((total / monthBudget.amount) * 100).toInt()
            add("Budget used" to "$pct%")
        } else {
            add("Entries" to monthExpenses.size.toString())
        }
    }

    Column(Modifier.fillMaxSize()) {
        PeriodNav(label = label, onPrev = { onNav(refDate.minusMonths(1)) }, onNext = { onNav(refDate.plusMonths(1)) })
        Spacer(Modifier.height(12.dp))
        ChartAndStats(total, byWeek, Violet, stats)
        Spacer(Modifier.height(8.dp))
        DrillDownEntryRow("All entries this month", monthExpenses.size) { onOpenEntries(label, monthExpenses) }
    }
}

@Composable
private fun YearView(
    expenses: List<Expense>,
    refDate: LocalDate,
    onNav: (LocalDate) -> Unit,
    onOpenSubtotals: (String, List<Pair<String, Double>>) -> Unit
) {
    val year = refDate.year
    val yearExpenses = remember(expenses, year) {
        expenses.filter { LocalDate.ofEpochDay(it.epochDay).year == year }
    }
    val byMonth = remember(yearExpenses) {
        (1..12).map { m ->
            val monthTotal = yearExpenses.filter { LocalDate.ofEpochDay(it.epochDay).monthValue == m }
                .sumOf { it.qty * it.cost }
            BarEntry(MONTH_LABELS[m - 1], monthTotal)
        }
    }
    val total = yearExpenses.sumOf { it.qty * it.cost }
    val highestMonth = byMonth.maxOfOrNull { it.value } ?: 0.0
    val stats = listOf(
        "Avg/month" to formatRupee(total / 12),
        "Best month" to formatRupee(highestMonth),
        "Entries" to yearExpenses.size.toString()
    )
    val rows = remember(yearExpenses) {
        (1..12).mapNotNull { m ->
            val mTotal = yearExpenses.filter { LocalDate.ofEpochDay(it.epochDay).monthValue == m }
                .sumOf { it.qty * it.cost }
            if (mTotal > 0.0) MONTH_LABELS[m - 1] to mTotal else null
        }
    }

    Column(Modifier.fillMaxSize()) {
        PeriodNav(label = year.toString(), onPrev = { onNav(refDate.minusYears(1)) }, onNext = { onNav(refDate.plusYears(1)) })
        Spacer(Modifier.height(12.dp))
        ChartAndStats(total, byMonth, Violet, stats)
        Spacer(Modifier.height(8.dp))
        DrillDownEntryRow("Month by month", rows.size) { onOpenSubtotals("$year \u00B7 Month by month", rows) }
    }
}

@Composable
private fun AllTimeView(expenses: List<Expense>, onOpenSubtotals: (String, List<Pair<String, Double>>) -> Unit) {
    val byYear = remember(expenses) {
        expenses.groupBy { LocalDate.ofEpochDay(it.epochDay).year }.toSortedMap()
    }
    val entries = remember(byYear) {
        byYear.map { (y, list) -> BarEntry(y.toString(), list.sumOf { it.qty * it.cost }) }
    }
    val total = expenses.sumOf { it.qty * it.cost }
    val yearsCount = byYear.size.coerceAtLeast(1)
    val highestYear = entries.maxOfOrNull { it.value } ?: 0.0
    val stats = listOf(
        "Avg/year" to formatRupee(total / yearsCount),
        "Best year" to formatRupee(highestYear),
        "Entries" to expenses.size.toString()
    )
    val rows = remember(byYear) {
        byYear.entries.sortedByDescending { it.key }.map { (y, list) -> y.toString() to list.sumOf { it.qty * it.cost } }
    }

    Column(Modifier.fillMaxSize()) {
        Text("All time", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        ChartAndStats(total, entries, Violet, stats)
        Spacer(Modifier.height(8.dp))
        DrillDownEntryRow("Year by year", rows.size) { onOpenSubtotals("All time \u00B7 Year by year", rows) }
    }
}
