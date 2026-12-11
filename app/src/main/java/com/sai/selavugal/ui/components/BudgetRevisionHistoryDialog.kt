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
import com.sai.selavugal.data.BudgetRevision
import com.sai.selavugal.util.formatRupee
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val stampFormatter = DateTimeFormatter.ofPattern("d MMM, h:mm a")

/** Every time the month's budget was revised down after a way-over-limit purchase -- kept so the
 * user can look back at what changed and why, at any time. */
@Composable
fun BudgetRevisionHistoryDialog(revisions: List<BudgetRevision>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Budget revisions") },
        text = {
            if (revisions.isEmpty()) {
                Text("No revisions yet. This log fills in whenever you choose \"Revise budget\" after a big overspend.")
            } else {
                LazyColumn {
                    items(revisions, key = { it.id }) { r ->
                        val stamp = Instant.ofEpochMilli(r.createdAt).atZone(ZoneId.systemDefault()).format(stampFormatter)
                        Column(Modifier.fillMaxWidth()) {
                            Text(
                                "${r.itemName} \u2014 $stamp",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${formatRupee(r.previousAmount)} \u2192 ${formatRupee(r.newAmount)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "\u2212${formatRupee(r.overspendAmount)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            HorizontalDivider(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
