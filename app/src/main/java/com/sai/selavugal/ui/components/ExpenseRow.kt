package com.sai.selavugal.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sai.selavugal.data.Expense
import com.sai.selavugal.data.ItemCategory
import com.sai.selavugal.util.iconFor
import com.sai.selavugal.util.formatRupee

@Composable
fun ExpenseRowContent(entry: Expense, dateLabel: String? = null) {
    val category = remember(entry.category) { iconFor(entry.category) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(category.color.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                category.icon,
                contentDescription = category.label,
                tint = category.color,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.item, style = MaterialTheme.typography.bodyLarge)
            Text(
                listOfNotNull(dateLabel, "Qty ${entry.qty}").joinToString(" \u00B7 "),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(formatRupee(entry.qty * entry.cost), style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * A day-list row for an item that may have been bought more than once that day. Shows the
 * combined qty/total, and (if there's more than one underlying purchase) a history button that
 * opens [onHistoryClick] to show each individual purchase with its own time, qty and price.
 */
@Composable
fun GroupedExpenseRowContent(
    itemName: String,
    category: ItemCategory,
    totalQty: Int,
    unitCost: Double,
    totalCost: Double,
    purchaseCount: Int,
    onHistoryClick: () -> Unit
) {
    val cat = remember(category) { iconFor(category) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(cat.color.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(cat.icon, contentDescription = cat.label, tint = cat.color, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(itemName, style = MaterialTheme.typography.bodyLarge)
            Text(
                "Qty $totalQty \u00D7 ${formatRupee(unitCost)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (purchaseCount > 1) {
            IconButton(onClick = onHistoryClick) {
                Icon(Icons.Default.History, contentDescription = "Purchase history for $itemName")
            }
        }
        Text(formatRupee(totalCost), style = MaterialTheme.typography.labelLarge)
    }
}
