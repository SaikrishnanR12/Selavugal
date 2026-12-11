package com.sai.selavugal.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sai.selavugal.data.ItemCategory
import com.sai.selavugal.ui.theme.Gold
import com.sai.selavugal.ui.theme.StampRed
import com.sai.selavugal.ui.theme.VioletDeep
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseSheet(
    dateLabel: String,
    onDismiss: () -> Unit,
    onAdd: (item: String, qty: Int, cost: Double, category: ItemCategory) -> Unit
) {
    var item by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf(1) }
    var costText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<ItemCategory?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .offset(x = shakeOffset.value.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text("Add an entry", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(dateLabel, style = MaterialTheme.typography.bodyMedium)
            }

            OutlinedTextField(
                value = item,
                onValueChange = { item = it; error = null },
                label = { Text("Item") },
                placeholder = { Text("Samosa") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Column {
                Text("Type", style = MaterialTheme.typography.labelLarge)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                ) {
                    FilterChip(
                        selected = category == ItemCategory.FOOD,
                        onClick = { category = ItemCategory.FOOD; error = null },
                        label = { Text("Food") },
                        leadingIcon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Gold.copy(alpha = 0.22f),
                            selectedLabelColor = Gold
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = category == ItemCategory.STATIONERY,
                        onClick = { category = ItemCategory.STATIONERY; error = null },
                        label = { Text("Stationery") },
                        leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VioletDeep.copy(alpha = 0.22f),
                            selectedLabelColor = VioletDeep
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Qty", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                IconButton(onClick = { if (qty > 1) qty-- }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease quantity")
                }
                Text(
                    qty.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 12.dp).wrapContentWidth(Alignment.CenterHorizontally)
                )
                IconButton(onClick = { qty++ }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                }
            }

            OutlinedTextField(
                value = costText,
                onValueChange = { input ->
                    costText = input.filter { c -> c.isDigit() || c == '.' }
                    error = null
                },
                label = { Text("Cost per unit") },
                placeholder = { Text("15") },
                prefix = { Text("\u20B9") },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            val previewCost = costText.toDoubleOrNull()
            if (previewCost != null && previewCost > 0.0) {
                Text(
                    "Qty $qty \u00D7 \u20B9${previewCost} = \u20B9${qty * previewCost}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (error != null) {
                Text(error ?: "", color = StampRed, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = {
                    val cost = costText.toDoubleOrNull()
                    when {
                        item.isBlank() -> {
                            error = "Enter an item name"
                            scope.launch { shake(shakeOffset) }
                        }
                        cost == null || cost <= 0.0 -> {
                            error = "Enter a valid cost"
                            scope.launch { shake(shakeOffset) }
                        }
                        category == null -> {
                            error = "Choose Food or Stationery"
                            scope.launch { shake(shakeOffset) }
                        }
                        else -> {
                            onAdd(item.trim(), qty, cost, category!!)
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add entry")
            }
        }
    }
}

private suspend fun shake(anim: Animatable<Float, androidx.compose.animation.core.AnimationVector1D>) {
    val spec = tween<Float>(durationMillis = 60)
    anim.animateTo(12f, spec)
    anim.animateTo(-12f, spec)
    anim.animateTo(8f, spec)
    anim.animateTo(-8f, spec)
    anim.animateTo(0f, spec)
}
