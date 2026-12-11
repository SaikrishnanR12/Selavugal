package com.sai.selavugal.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sai.selavugal.ui.theme.GlassWhite
import com.sai.selavugal.ui.theme.GlassWhiteSoft
import com.sai.selavugal.ui.theme.Gradients
import com.sai.selavugal.ui.theme.OnGradient
import com.sai.selavugal.ui.theme.OnGradientSoft
import com.sai.selavugal.ui.theme.StampRed
import com.sai.selavugal.util.BudgetStatus
import com.sai.selavugal.util.BudgetTrend
import com.sai.selavugal.util.formatRupee

/**
 * Hero card for the Today screen: shows today's fixed daily allowance as a ring gauge, plus a
 * short message on how much of it is left. The allowance itself is fixed for the whole month
 * (monthlyBudget / daysInMonth) - it doesn't recompute based on past spend, only the ring/left
 * figure move as today's spending changes. [onEditBudget] is null on any day but the 1st, since
 * the budget can only be set/edited on the 1st of the month.
 */
@Composable
fun SmartBudgetCard(
    status: BudgetStatus,
    onEditBudget: (() -> Unit)?,
    flashDelta: Double? = null,
    onFlashConsumed: () -> Unit = {},
    onViewRevisions: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Gradients.Hero)
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = OnGradient, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "DAILY BUDGET",
                            style = MaterialTheme.typography.labelMedium,
                            color = OnGradientSoft,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Day ${status.dayOfMonth} of ${status.daysInMonth}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnGradientSoft
                    )
                }
                Row {
                    if (onViewRevisions != null) {
                        IconButton(onClick = onViewRevisions) {
                            Icon(Icons.Default.History, contentDescription = "View budget revision history", tint = OnGradient)
                        }
                    }
                    if (onEditBudget != null) {
                        IconButton(onClick = onEditBudget) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit monthly budget", tint = OnGradient)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                BudgetRing(status = status, ringSize = 96.dp)
                Spacer(Modifier.width(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Left today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnGradientSoft
                    )
                    AnimatedBalanceDisplay(
                        value = status.leftToSpendToday.coerceAtLeast(0.0),
                        flashDelta = flashDelta,
                        onFlashConsumed = onFlashConsumed,
                        valueStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        valueColor = OnGradient,
                        flashColor = Color(0xFFFFC9CB)
                    )
                    if (status.leftToSpendToday < 0.0) {
                        Text(
                            "Over today by ${formatRupee(-status.leftToSpendToday)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFFC9CB)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassWhiteSoft)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    status.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnGradient
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassStat(label = "Budget", value = formatRupee(status.monthlyBudget), modifier = Modifier.weight(1f))
                GlassStat(label = "Spent so far", value = formatRupee(status.spentThisMonth), modifier = Modifier.weight(1f))
                GlassStat(
                    label = "Remaining",
                    value = formatRupee(status.remainingBudget.coerceAtLeast(0.0)),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun GlassStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GlassWhite)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(value, style = MaterialTheme.typography.labelLarge, color = OnGradient, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = OnGradientSoft)
    }
}

@Composable
private fun BudgetRing(status: BudgetStatus, ringSize: androidx.compose.ui.unit.Dp) {
    val animatedFraction by animateFloatAsState(
        targetValue = status.usedFractionOfToday.coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "budgetRing"
    )
    val ringBrush = ringBrushFor(status.trend)
    val strokePx = with(androidx.compose.ui.platform.LocalDensity.current) { (ringSize * 0.11f).toPx() }

    Box(modifier = Modifier.size(ringSize), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val stroke = strokePx
            drawArc(
                color = GlassWhite,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2)
            )
            drawArc(
                brush = ringBrush,
                startAngle = -90f,
                sweepAngle = 360f * animatedFraction,
                useCenter = false,
                style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2)
            )
        }
        val pct = (status.usedFractionOfToday * 100).toInt().coerceIn(0, 999)
        Text("$pct%", style = MaterialTheme.typography.titleMedium, color = OnGradient, fontWeight = FontWeight.Bold)
    }
}

private fun ringBrushFor(trend: BudgetTrend): Brush = when (trend) {
    BudgetTrend.OVER -> Gradients.RedFade
    BudgetTrend.BEHIND -> Gradients.GoldFade
    else -> Gradients.TealFade
}

/** Empty-state prompt shown on Today screen when no budget has been set for the current month. */
@Composable
fun BudgetPromptCard(monthLabel: String, onSetBudget: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Gradients.Hero)
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GlassWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Savings, contentDescription = null, tint = OnGradient)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Set your budget for $monthLabel",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnGradient,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Tell us your pocket money and we'll split it evenly across every day this month.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnGradientSoft
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onSetBudget,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = OnGradient,
                    contentColor = com.sai.selavugal.ui.theme.VioletDeep
                )
            ) {
                Text("Set monthly budget", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Read-only note shown on non-1st days when no budget was set for the month (missed the window). */
@Composable
fun BudgetMissedCard(monthLabel: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Gradients.Hero)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(GlassWhite),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Savings, contentDescription = null, tint = OnGradient)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "No budget set for $monthLabel",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnGradient,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "You can set next month's budget on the 1st.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnGradientSoft
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetSetupSheet(
    monthLabel: String,
    currentAmount: Double?,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var amountText by remember {
        mutableStateOf(currentAmount?.let { if (it == it.toLong().toDouble()) it.toLong().toString() else it.toString() } ?: "")
    }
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
                Text("Monthly budget", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(monthLabel, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "How much pocket money / budget did you get for this month? We'll split it evenly across every day this month as your fixed daily allowance.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { c -> c.isDigit() || c == '.' }
                    error = null
                },
                label = { Text("Total for the month") },
                placeholder = { Text("6000") },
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
                        onSave(amount)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save budget")
            }
        }
    }
}
