package com.sai.selavugal.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sai.selavugal.ui.theme.Gradients
import com.sai.selavugal.util.formatRupee

data class BarEntry(val label: String, val value: Double)

@Composable
fun LedgerBarChart(
    entries: List<BarEntry>,
    barColor: Color,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onBarClick: ((Int) -> Unit)? = null
) {
    val maxValue = (entries.maxOfOrNull { it.value } ?: 0.0).coerceAtLeast(1.0)

    Column(modifier = modifier.fillMaxWidth()) {
        val selectedEntry = selectedIndex?.let { entries.getOrNull(it) }
        Box(modifier = Modifier.fillMaxWidth().height(22.dp), contentAlignment = Alignment.Center) {
            if (selectedEntry != null) {
                Text(
                    "${selectedEntry.label} \u00B7 ${formatRupee(selectedEntry.value)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(160.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            entries.forEachIndexed { index, entry ->
                val targetFraction = (entry.value / maxValue).toFloat().coerceIn(0f, 1f)
                val animatedFraction by animateFloatAsState(
                    targetValue = targetFraction,
                    animationSpec = tween(durationMillis = 350),
                    label = "bar"
                )
                val isSelected = index == selectedIndex
                val color = if (selectedIndex != null && !isSelected) barColor.copy(alpha = 0.35f) else barColor
                val barBrush = remember(color) { Gradients.bar(color) }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (onBarClick != null) Modifier.clickable { onBarClick(index) } else Modifier
                        )
                ) {
                    Box(
                        modifier = Modifier.weight(1f).width(20.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxHeight(fraction = animatedFraction.coerceAtLeast(0.03f))
                                .fillMaxWidth()
                        ) {
                            drawRoundRect(brush = barBrush, cornerRadius = CornerRadius(8f, 8f))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
