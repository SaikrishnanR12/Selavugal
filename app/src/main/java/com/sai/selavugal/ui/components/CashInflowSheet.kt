package com.sai.selavugal.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sai.selavugal.ui.theme.StampRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashInflowSheet(
    dateLabel: String,
    onDismiss: () -> Unit,
    onAdd: (amount: Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text("Cash received", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(dateLabel, style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { c -> c.isDigit() || c == '.' }
                    error = null
                },
                label = { Text("Amount") },
                placeholder = { Text("500") },
                prefix = { Text("\u20B9") },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Text(error ?: "", color = StampRed, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (amount == null || amount <= 0.0) {
                        error = "Enter a valid amount"
                    } else {
                        onAdd(amount)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add to cash")
            }
        }
    }
}
