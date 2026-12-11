package com.sai.selavugal.ui.components

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sai.selavugal.data.Expense
import com.sai.selavugal.ui.theme.Rule
import com.sai.selavugal.ui.theme.StampRed
import com.sai.selavugal.util.GroupedEntry
import com.sai.selavugal.util.PdfExport
import com.sai.selavugal.util.ReportPeriod
import com.sai.selavugal.util.formatRupee
import com.sai.selavugal.util.groupByItem
import com.sai.selavugal.util.reportFileBaseName
import com.sai.selavugal.util.reportFolderName
import com.sai.selavugal.util.rememberPdfDownloader
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class ReportLine(val name: String, val qty: Int, val amount: Double)

fun aggregateByItem(expenses: List<Expense>): List<ReportLine> {
    val order = LinkedHashMap<String, ReportLine>()
    expenses.forEach { e ->
        val key = e.item.trim().lowercase()
        val existing = order[key]
        val lineAmount = e.qty * e.cost
        order[key] = if (existing == null) {
            ReportLine(e.item.trim(), e.qty, lineAmount)
        } else {
            existing.copy(qty = existing.qty + e.qty, amount = existing.amount + lineAmount)
        }
    }
    return order.values.sortedByDescending { it.amount }
}

fun buildReportText(title: String, lines: List<ReportLine>, total: Double): String {
    val sb = StringBuilder()
    sb.appendLine("SELAVUGAL \u2013 EXPENSE REPORT")
    sb.appendLine(title)
    sb.appendLine("-".repeat(30))
    lines.forEach { line ->
        sb.appendLine("${line.name}  x${line.qty}  ${formatRupee(line.amount)}")
    }
    sb.appendLine("-".repeat(30))
    sb.appendLine("TOTAL: ${formatRupee(total)}")
    return sb.toString()
}

/**
 * @param period which report period this is (Day/Week/Month/Year) -- drives the PDF file name
 * and download subfolder, and whether purchase timestamps show a date as well as a time.
 * @param refDate the date the period is anchored to (e.g. today for all periods on the Today tab).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportSheet(
    title: String,
    period: ReportPeriod,
    refDate: LocalDate,
    expenses: List<Expense>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val downloadPdf = rememberPdfDownloader()
    // groupByItem (not the old flat aggregateByItem) keeps each individual timestamped purchase
    // under its item, so ordering the same thing multiple times in a period is never collapsed
    // into an untraceable single line -- both here and in the PDF built from these groups.
    val groups: List<GroupedEntry> = remember(expenses) { groupByItem(expenses) }
    val total = remember(expenses) { expenses.sumOf { it.qty * it.cost } }
    var showPdfMenu by remember { mutableStateOf(false) }

    fun buildPdfBytes(): ByteArray = PdfExport.renderReportPdfBytes(
        reportLabel = "EXPENSE REPORT",
        dateChip = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
        periodLabel = title,
        groups = groups,
        showFullDate = period != ReportPeriod.DAY
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Expense report", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(title, style = MaterialTheme.typography.bodyMedium)
                }
                Row {
                    IconButton(onClick = {
                        val lines = aggregateByItem(expenses)
                        val text = buildReportText(title, lines, total)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share report"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share report as text")
                    }
                    Box {
                        IconButton(onClick = { showPdfMenu = true }) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF report")
                        }
                        PdfActionMenu(
                            expanded = showPdfMenu,
                            onDismiss = { showPdfMenu = false },
                            onDownload = {
                                downloadPdf(buildPdfBytes(), reportFileBaseName(period, refDate), reportFolderName(period))
                            },
                            onShare = {
                                val uri = PdfExport.shareableUri(context, buildPdfBytes(), reportFileBaseName(period, refDate))
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share PDF"))
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            PerforationDivider()
            Spacer(Modifier.height(12.dp))

            if (groups.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                    Text("No entries in this period.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Item", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                    Text("Qty", modifier = Modifier.width(48.dp), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                    Text("Amount", style = MaterialTheme.typography.labelMedium)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                LazyColumn(modifier = Modifier.height((groups.size.coerceAtMost(8) * 44).dp)) {
                    items(groups, key = { it.item.lowercase() }) { group ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(group.item, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            Text("x${group.totalQty}", modifier = Modifier.width(48.dp), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                            Text(formatRupee(group.totalCost), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            PerforationDivider()
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TOTAL", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    formatRupee(total),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = StampRed
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Generated ${LocalDate.now().format(DateTimeFormatter.ofPattern("d MMM yyyy"))} \u00B7 Selavugal",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun PerforationDivider() {
    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = Rule,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
        )
    }
}
