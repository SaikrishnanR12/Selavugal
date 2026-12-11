package com.sai.selavugal.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import com.sai.selavugal.ui.theme.Gold
import com.sai.selavugal.ui.theme.Ink
import com.sai.selavugal.ui.theme.InkSoft
import com.sai.selavugal.ui.theme.StampRed
import com.sai.selavugal.ui.theme.Teal
import com.sai.selavugal.ui.theme.Violet
import com.sai.selavugal.ui.theme.VioletDeep
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.EditNote
import com.sai.selavugal.data.ItemCategory

/** A lightweight, on-device guess at what kind of spend an item is, purely from its name. */
data class ExpenseCategory(val icon: ImageVector, val color: Color, val label: String)

private fun String.hasAny(vararg words: String) = words.any { this.contains(it) }

/**
 * Picks an icon + accent colour for an expense row/chip based on keywords in the item name.
 * This is a simple heuristic (no data leaves the device) that just makes the list more scannable
 * and colourful — it never changes stored data.
 */
fun categoryFor(itemName: String): ExpenseCategory {
    val n = itemName.trim().lowercase()
    return when {
        n.hasAny(
            "tea", "chai", "coffee", "snack", "food", "lunch", "dinner", "breakfast",
            "samosa", "biryani", "meal", "restaurant", "canteen", "juice", "milk", "egg",
            "fruit", "sweet", "bakery", "curd", "rice", "veg", "chocolate", "ice cream"
        ) -> ExpenseCategory(Icons.Default.Restaurant, Gold, "Food")

        n.hasAny(
            "bus", "train", "auto", "taxi", "cab", "uber", "ola", "petrol", "diesel",
            "fuel", "travel", "ticket", "metro", "parking", "toll"
        ) -> ExpenseCategory(Icons.Default.DirectionsBus, Teal, "Travel")

        n.hasAny(
            "movie", "netflix", "prime", "hotstar", "spotify", "subscription", "outing",
            "party", "game", "fun"
        ) -> ExpenseCategory(Icons.Default.Movie, Violet, "Fun")

        n.hasAny("gaming", "playstation", "steam", "xbox", "console") ->
            ExpenseCategory(Icons.Default.SportsEsports, Violet, "Gaming")

        n.hasAny(
            "book", "course", "fee", "fees", "tuition", "stationery", "pen", "pencil",
            "notebook", "class", "exam", "photocopy", "xerox"
        ) -> ExpenseCategory(Icons.Default.MenuBook, VioletDeep, "Study")

        n.hasAny("recharge", "mobile", "data", "wifi", "internet", "broadband") ->
            ExpenseCategory(Icons.Default.Wifi, Teal, "Recharge")

        n.hasAny(
            "shopping", "clothes", "shirt", "shoes", "dress", "jeans", "bag", "cosmetics",
            "makeup", "watch"
        ) -> ExpenseCategory(Icons.Default.ShoppingBag, StampRed, "Shopping")

        n.hasAny("medic", "medicine", "doctor", "hospital", "pharmacy", "tablet", "clinic") ->
            ExpenseCategory(Icons.Default.LocalHospital, StampRed, "Health")

        else -> ExpenseCategory(Icons.Default.Receipt, InkSoft, "Other")
    }
}

// Kept for callers that just want a colour without pulling in Ink directly.
internal val DefaultCategoryColor: Color = Ink

/**
 * Icon + accent colour driven by the category the user explicitly picked when adding the entry
 * (fork & spoon for food, a notepad/pen for stationery). This is what expense rows should use now
 * -- [categoryFor] above (name-guessing) is kept only as a fallback for old data with no clear category.
 */
fun iconFor(category: ItemCategory): ExpenseCategory = when (category) {
    ItemCategory.FOOD -> ExpenseCategory(Icons.Default.Restaurant, Gold, "Food")
    ItemCategory.STATIONERY -> ExpenseCategory(Icons.Default.EditNote, VioletDeep, "Stationery")
}
