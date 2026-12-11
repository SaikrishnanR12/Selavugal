package com.sai.selavugal.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.sai.selavugal.data.Expense
import com.sai.selavugal.util.formatRupee
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")

/**
 * Shows every individual purchase of one item (on the day/period being viewed), each with its
 * own time, qty and price -- e.g. "Samosa, Qty 2, 10:00 AM" and "Samosa, Qty 1, 1:00 PM"
 * separately, even though the day's list shows them merged as one "Qty 3" line.
 */
@Composable
fun ItemHistoryDialog(itemName: String, entries: List<Expense>, onDismiss: () -> Unit) {
    val sorted = entries.sortedByDescending { it.createdAt }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$itemName \u2014 history") },
        text = {
            LazyColumn {
                items(sorted, key = { it.id }) { e ->
                    val time = Instant.ofEpochMilli(e.createdAt).atZone(ZoneId.systemDefault()).format(timeFormatter)
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Qty ${e.qty} \u00B7 $time", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                formatRupee(e.qty * e.cost),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        HorizontalDivider(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
