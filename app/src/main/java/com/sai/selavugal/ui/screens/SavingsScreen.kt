package com.sai.selavugal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sai.selavugal.ui.theme.Gradients
import com.sai.selavugal.ui.theme.OnGradient
import com.sai.selavugal.ui.theme.OnGradientSoft
import com.sai.selavugal.ui.theme.SavingsGreen
import com.sai.selavugal.ui.theme.StampRed
import com.sai.selavugal.util.formatRupee
import com.sai.selavugal.viewmodel.ExpenseViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun SavingsScreen(viewModel: ExpenseViewModel) {
    val transactions by viewModel.savings.collectAsState()
    val balance by viewModel.savingsBalance.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text("Savings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Gradients.Hero)
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Savings, contentDescription = null, tint = OnGradient)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Total savings", style = MaterialTheme.typography.bodyMedium, color = OnGradientSoft)
                    Text(
                        formatRupee(balance),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnGradient
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        if (transactions.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "No savings yet. Any day you spend less than your allowance, the leftover lands here.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(transactions, key = { it.id }) { tx ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tx.note, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                LocalDate.ofEpochDay(tx.epochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy")),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        val isPositive = tx.amount > 0
                        Text(
                            (if (isPositive) "+" else "\u2212") + formatRupee(kotlin.math.abs(tx.amount)),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isPositive) SavingsGreen else StampRed
                        )
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
