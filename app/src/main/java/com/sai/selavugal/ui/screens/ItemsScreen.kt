package com.sai.selavugal.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.sai.selavugal.ui.components.BarEntry
import com.sai.selavugal.ui.components.LedgerBarChart
import com.sai.selavugal.ui.components.StatChip
import com.sai.selavugal.ui.theme.Violet
import com.sai.selavugal.util.MONTH_LABELS
import com.sai.selavugal.util.WEEKDAY_LABELS
import com.sai.selavugal.util.formatRupee
import com.sai.selavugal.util.iconFor
import com.sai.selavugal.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private data class ItemSummary(
    val name: String,
    val category: com.sai.selavugal.data.ItemCategory,
    val purchaseCount: Int,
    val totalQty: Int,
    val totalCost: Double,
    val entries: List<Expense>
)

private fun summarize(all: List<Expense>): List<ItemSummary> =
    all.groupBy { it.item.trim().lowercase() }
        .map { (_, group) ->
            ItemSummary(
                name = group.first().item.trim(),
                category = group.first().category,
                purchaseCount = group.size,
                totalQty = group.sumOf { it.qty },
                totalCost = group.sumOf { it.qty * it.cost },
                entries = group
            )
        }
        // Most-ordered first (by number of separate purchases), ties broken by total qty.
        .sortedWith(compareByDescending<ItemSummary> { it.purchaseCount }.thenByDescending { it.totalQty })

/** Sidebar "Items" section: every item ever logged, ranked from most to least ordered. Tap one
 * to see how it breaks down by day, day-of-week, week-of-month, and month-of-year. */
@Composable
fun ItemsScreen(viewModel: ExpenseViewModel) {
    val allExpenses by viewModel.expenses.collectAsState()
    var selected by remember { mutableStateOf<ItemSummary?>(null) }
    val summaries = remember(allExpenses) { summarize(allExpenses) }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        if (selected == null) {
            Text("Items", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Every item you've ordered, most-ordered first. Tap one to see its patterns.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(16.dp))

            if (summaries.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                    Text("No items logged yet.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn {
                    items(summaries, key = { it.name.lowercase() }) { s ->
                        val icon = iconFor(s.category)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected = s }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(icon.color.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon.icon, contentDescription = null, tint = icon.color)
                            }
                            Spacer(Modifier.padding(start = 6.dp))
                            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                Text(s.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text(
                                    "Ordered ${s.purchaseCount} time${if (s.purchaseCount == 1) "" else "s"} \u00B7 Qty ${s.totalQty} total",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(formatRupee(s.totalCost), style = MaterialTheme.typography.labelLarge)
                        }
                        HorizontalDivider()
                    }
                }
            }
        } else {
            ItemDetail(summary = selected!!, onBack = { selected = null })
        }
    }
}

private enum class ItemChartTab(val label: String) {
    DAY("By day"), WEEKDAY("Day of week"), WEEK_OF_MONTH("Week of month"), MONTH("Month of year")
}

@Composable
private fun ItemDetail(summary: ItemSummary, onBack: () -> Unit) {
    var tab by remember { mutableStateOf(ItemChartTab.DAY) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "Back to items")
        }
        Column {
            Text(summary.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "${summary.purchaseCount} orders \u00B7 Qty ${summary.totalQty} \u00B7 ${formatRupee(summary.totalCost)} total",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    Spacer(Modifier.height(12.dp))

    Row(modifier = Modifier.fillMaxWidth()) {
        ItemChartTab.entries.forEach { t ->
            FilterChip(
                selected = t == tab,
                onClick = { tab = t },
                label = { Text(t.label) },
                modifier = Modifier.padding(end = 8.dp)
            )
        }
    }
    Spacer(Modifier.height(16.dp))

    AnimatedContent(
        targetState = tab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "itemChartTab"
    ) { currentTab ->
        val entries = when (currentTab) {
            ItemChartTab.DAY -> byRecentDay(summary.entries)
            ItemChartTab.WEEKDAY -> byWeekday(summary.entries)
            ItemChartTab.WEEK_OF_MONTH -> byWeekOfMonth(summary.entries)
            ItemChartTab.MONTH -> byMonthOfYear(summary.entries)
        }
        Column {
            LedgerBarChart(entries = entries, barColor = Violet)
            Spacer(Modifier.height(16.dp))
            val busiest = entries.maxByOrNull { it.value }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatChip(
                    label = "Busiest",
                    value = busiest?.takeIf { it.value > 0 }?.label ?: "\u2014",
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    label = "Peak spend",
                    value = formatRupee(busiest?.value ?: 0.0),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Spend on this item per calendar day, most recent 30 days that have any entries. */
private fun byRecentDay(entries: List<Expense>): List<BarEntry> {
    val byDay = entries.groupBy { it.epochDay }
        .mapValues { (_, list) -> list.sumOf { it.qty * it.cost } }
        .toSortedMap()
        .entries
        .toList()
        .takeLast(14)
    return byDay.map { (epochDay, amount) ->
        BarEntry(LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("d MMM")), amount)
    }
}

/** Which day of the week this item tends to get ordered on, summed across all history. */
private fun byWeekday(entries: List<Expense>): List<BarEntry> {
    val totals = DoubleArray(7)
    entries.forEach { e ->
        val dow = LocalDate.ofEpochDay(e.epochDay).dayOfWeek.value - 1 // 0=Mon .. 6=Sun
        totals[dow] += e.qty * e.cost
    }
    return (0..6).map { BarEntry(WEEKDAY_LABELS[it], totals[it]) }
}

/** Which week-of-month (1st-7th, 8th-14th, ...) this item tends to get ordered in, across all
 * months seen so far. */
private fun byWeekOfMonth(entries: List<Expense>): List<BarEntry> {
    val totals = DoubleArray(5)
    entries.forEach { e ->
        val d = LocalDate.ofEpochDay(e.epochDay)
        val weekIdx = ((d.dayOfMonth - 1) / 7).coerceIn(0, 4)
        totals[weekIdx] += e.qty * e.cost
    }
    return totals.mapIndexed { i, v -> BarEntry("Wk ${i + 1}", v) }
}

/** Which month of the year this item tends to get ordered in, summed across all years seen. */
private fun byMonthOfYear(entries: List<Expense>): List<BarEntry> {
    val totals = DoubleArray(12)
    entries.forEach { e ->
        val d = LocalDate.ofEpochDay(e.epochDay)
        totals[d.monthValue - 1] += e.qty * e.cost
    }
    return (0..11).map { BarEntry(MONTH_LABELS[it], totals[it]) }
}
