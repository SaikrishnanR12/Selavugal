package com.sai.selavugal.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sai.selavugal.ui.theme.Ink
import com.sai.selavugal.ui.theme.Violet
import com.sai.selavugal.ui.theme.PaperRaised
import com.sai.selavugal.ui.theme.StampRed
import com.sai.selavugal.ui.theme.TodayBlue
import java.time.LocalDate
import java.time.YearMonth

private val WEEKDAY_HEADERS = listOf("M", "T", "W", "T", "F", "S", "S")

@Composable
fun CalendarHeatmap(
    yearMonth: YearMonth,
    dailyTotals: Map<LocalDate, Double>,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxValue = dailyTotals.values.maxOrNull() ?: 0.0
    val firstOfMonth = yearMonth.atDay(1)
    val leadingBlanks = firstOfMonth.dayOfWeek.value - 1 // Monday = 0 blanks
    val daysInMonth = yearMonth.lengthOfMonth()

    val cells: List<LocalDate?> = buildList {
        repeat(leadingBlanks) { add(null) }
        for (day in 1..daysInMonth) add(yearMonth.atDay(day))
        while (size % 7 != 0) add(null)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            WEEKDAY_HEADERS.forEach { h ->
                Text(
                    h,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                week.forEach { date ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (date != null) {
                            DayCell(
                                date = date,
                                amount = dailyTotals[date] ?: 0.0,
                                maxValue = maxValue,
                                isSelected = date == selectedDate,
                                isToday = date == LocalDate.now(),
                                onClick = { onSelectDate(date) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    amount: Double,
    maxValue: Double,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val fraction = if (maxValue > 0 && amount > 0) (amount / maxValue).coerceIn(0.15, 1.0) else 0.0
    val heatmapColor = if (fraction > 0) Violet.copy(alpha = fraction.toFloat()) else PaperRaised
    // "Today" always gets a solid blue fill so it's unmistakable at a glance — it wins over
    // the spend heatmap color (which still applies to every other day).
    val baseColor = if (isToday) TodayBlue else heatmapColor
    val animatedColor by animateColorAsState(targetValue = baseColor, label = "dayCellColor")
    val textColor = if (isToday || fraction > 0.55) Color.White else Ink

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(animatedColor)
            .then(
                // Selection is shown as a red border on top of whatever fill is underneath,
                // so a selected day that's also today shows both the blue fill and red ring.
                if (isSelected) Modifier.border(2.dp, StampRed, RoundedCornerShape(10.dp))
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            date.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
        )
    }
}
