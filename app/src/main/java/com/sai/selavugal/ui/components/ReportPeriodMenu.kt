package com.sai.selavugal.ui.components

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.sai.selavugal.util.ReportPeriod

/** Dropdown shown from a "generate report" icon, letting the user pick Day/Week/Month/Year. */
@Composable
fun ReportPeriodMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelect: (ReportPeriod) -> Unit
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        ReportPeriod.entries.forEach { period ->
            DropdownMenuItem(
                text = { Text("This ${period.label.lowercase()}") },
                onClick = {
                    onDismiss()
                    onSelect(period)
                }
            )
        }
    }
}
