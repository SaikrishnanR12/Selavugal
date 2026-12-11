package com.sai.selavugal.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.sai.selavugal.ui.theme.StampRed
import com.sai.selavugal.util.formatRupee
import kotlinx.coroutines.delay

/**
 * A balance figure that animates to its new value whenever it changes, plus a transient
 * "-₹amount" flash that appears just below it right after a spend, then fades out.
 *
 * Call with [flashDelta] set to the (negative) amount just spent to trigger the flash; the
 * caller should clear it back to null via [onFlashConsumed] once it's done (this composable
 * calls that automatically after a short delay).
 */
@Composable
fun AnimatedBalanceDisplay(
    value: Double,
    modifier: Modifier = Modifier,
    flashDelta: Double? = null,
    onFlashConsumed: () -> Unit = {},
    valueStyle: TextStyle = MaterialTheme.typography.headlineSmall,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    flashColor: Color = StampRed
) {
    val animatedValue by animateFloatAsState(
        targetValue = value.toFloat(),
        animationSpec = tween(durationMillis = 700),
        label = "balanceCountdown"
    )

    Column(modifier = modifier) {
        Text(formatRupee(animatedValue.toDouble()), style = valueStyle, color = valueColor)
        AnimatedVisibility(
            visible = flashDelta != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 3 }),
            exit = fadeOut()
        ) {
            Text(
                "\u2212${formatRupee(kotlin.math.abs(flashDelta ?: 0.0))}",
                style = MaterialTheme.typography.labelLarge,
                color = flashColor
            )
        }
    }

    LaunchedEffect(flashDelta) {
        if (flashDelta != null) {
            delay(900)
            onFlashConsumed()
        }
    }
}
