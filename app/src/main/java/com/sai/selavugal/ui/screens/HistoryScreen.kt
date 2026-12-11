package com.sai.selavugal.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sai.selavugal.data.ExpenseSource
import com.sai.selavugal.ui.components.CalendarHeatmap
import com.sai.selavugal.ui.components.ExpenseRowContent
import com.sai.selavugal.ui.components.GroupedExpenseRowContent
import com.sai.selavugal.ui.components.ItemHistoryDialog
import com.sai.selavugal.ui.components.SwipeToDeleteRow
import com.sai.selavugal.ui.theme.PaperRaised
import com.sai.selavugal.ui.theme.StampRed
import com.sai.selavugal.ui.components.PdfActionMenu
import com.sai.selavugal.util.GroupedEntry
import com.sai.selavugal.util.PdfExport
import com.sai.selavugal.util.ReportPeriod
import com.sai.selavugal.util.formatRupee
import com.sai.selavugal.util.groupByItem
import com.sai.selavugal.util.reportFileBaseName
import com.sai.selavugal.util.reportFolderName
import com.sai.selavugal.util.rememberPdfDownloader
import com.sai.selavugal.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(viewModel: ExpenseViewModel) {
    val context = LocalContext.current
    val downloadPdf = rememberPdfDownloader()
    val allExpenses by viewModel.expenses.collectAsState()
    val expenses = remember(allExpenses) { allExpenses.filter { it.source == ExpenseSource.BUDGET } }
    var yearMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var historyFor by remember { mutableStateOf<GroupedEntry?>(null) }

    val dailyTotals = remember(expenses, yearMonth) {
        expenses.filter {
            val d = LocalDate.ofEpochDay(it.epochDay)
            d.year == yearMonth.year && d.month == yearMonth.month
        }.groupBy { LocalDate.ofEpochDay(it.epochDay) }
            .mapValues { (_, list) -> list.sumOf { it.qty * it.cost } }
    }

    val searchResults = remember(expenses, query) {
        if (query.isBlank()) emptyList()
        else expenses.filter { it.item.contains(query, ignoreCase = true) }
            .sortedWith(compareByDescending<com.sai.selavugal.data.Expense> { it.epochDay }.thenByDescending { it.createdAt })
    }

    Scaffold { padding ->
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
                Text("History", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                IconButton(onClick = {
                    searching = !searching
                    if (!searching) query = ""
                }) {
                    Icon(
                        if (searching) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Search past entries"
                    )
                }
            }

            AnimatedVisibility(
                visible = searching,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search past entries, e.g. samosa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            if (searching) {
                if (query.isNotBlank() && searchResults.isEmpty()) {
                    Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.SearchOff, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                            Spacer(Modifier.height(8.dp))
                            Text("No matches for \u201C$query\u201D", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    LazyColumn {
                        items(searchResults, key = { it.id }) { entry ->
                            val entryDate = LocalDate.ofEpochDay(entry.epochDay)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedDate = entryDate
                                        yearMonth = YearMonth.from(entryDate)
                                        searching = false
                                        query = ""
                                    }
                            ) {
                                ExpenseRowContent(
                                    entry = entry,
                                    dateLabel = entryDate.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { yearMonth = yearMonth.minusMonths(1) }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month")
                    }
                    Text(
                        yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(onClick = { yearMonth = yearMonth.plusMonths(1) }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next month")
                    }
                }
                Spacer(Modifier.height(8.dp))

                CalendarHeatmap(
                    yearMonth = yearMonth,
                    dailyTotals = dailyTotals,
                    selectedDate = selectedDate,
                    onSelectDate = { selectedDate = it }
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))

                AnimatedContent(
                    targetState = selectedDate,
                    transitionSpec = { (fadeIn() togetherWith fadeOut()) },
                    label = "dayDetail",
                    modifier = Modifier.weight(1f)
                ) { date ->
                    val dayEntries = remember(expenses, date) {
                        expenses.filter { it.epochDay == date.toEpochDay() }
                    }
                    val dayGroups = remember(dayEntries) { groupByItem(dayEntries) }
                    val dayTotal = dayEntries.sumOf { it.qty * it.cost }

                    Column(Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PaperRaised, RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        formatRupee(dayTotal),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StampRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                    var showPdfMenu by remember { mutableStateOf(false) }
                                    Box {
                                        IconButton(
                                            onClick = { showPdfMenu = true },
                                            enabled = dayGroups.isNotEmpty()
                                        ) {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = "This day's report as PDF")
                                        }
                                        PdfActionMenu(
                                            expanded = showPdfMenu,
                                            onDismiss = { showPdfMenu = false },
                                            onDownload = {
                                                val bytes = PdfExport.renderReportPdfBytes(
                                                    reportLabel = "EXPENSE REPORT",
                                                    dateChip = date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
                                                    periodLabel = date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
                                                    groups = dayGroups,
                                                    showFullDate = false
                                                )
                                                downloadPdf(
                                                    bytes,
                                                    reportFileBaseName(ReportPeriod.DAY, date),
                                                    reportFolderName(ReportPeriod.DAY)
                                                )
                                            },
                                            onShare = {
                                                val bytes = PdfExport.renderReportPdfBytes(
                                                    reportLabel = "EXPENSE REPORT",
                                                    dateChip = date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
                                                    periodLabel = date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
                                                    groups = dayGroups,
                                                    showFullDate = false
                                                )
                                                val uri = PdfExport.shareableUri(
                                                    context, bytes, reportFileBaseName(ReportPeriod.DAY, date)
                                                )
                                                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                    type = "application/pdf"
                                                    putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(android.content.Intent.createChooser(intent, "Share PDF"))
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))

                        if (dayGroups.isEmpty()) {
                            Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                                Text("No entries on this date.", style = MaterialTheme.typography.bodyMedium)
                            }
                        } else {
                            LazyColumn {
                                items(dayGroups, key = { it.item.lowercase() }) { group ->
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
                }
            }
        }
    }

    historyFor?.let { group ->
        ItemHistoryDialog(itemName = group.item, entries = group.entries, onDismiss = { historyFor = null })
    }
}
