package com.sai.selavugal.util

import com.sai.selavugal.data.Expense
import com.sai.selavugal.data.ItemCategory

/** One item's entries for a day (or any period), merged for display -- individual timestamped
 * purchases are kept in [entries] for the history dialog, while the row itself shows the total. */
data class GroupedEntry(
    val item: String,
    val category: ItemCategory,
    val totalQty: Int,
    val unitCost: Double,
    val totalCost: Double,
    val entries: List<Expense>
)

/**
 * Groups same-item entries into one display row (summed qty/cost) while keeping the individual
 * timestamped rows available for the history dialog. Grouping key is the item name,
 * case/whitespace-insensitive, so "Samosa" and "samosa " merge into one row and one running total
 * -- adding an item that already exists never creates a second row, it just adds a new timestamped
 * entry under the same item.
 */
fun groupByItem(entries: List<Expense>): List<GroupedEntry> =
    entries
        .groupBy { it.item.trim().lowercase() }
        .map { (_, group) ->
            val displayName = group.first().item.trim()
            val totalQty = group.sumOf { it.qty }
            val totalCost = group.sumOf { it.qty * it.cost }
            GroupedEntry(
                item = displayName,
                category = group.first().category,
                totalQty = totalQty,
                unitCost = if (totalQty > 0) totalCost / totalQty else 0.0,
                totalCost = totalCost,
                entries = group.sortedByDescending { it.createdAt }
            )
        }
        .sortedByDescending { it.entries.first().createdAt }
