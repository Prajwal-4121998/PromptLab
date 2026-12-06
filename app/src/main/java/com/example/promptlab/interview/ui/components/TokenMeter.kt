package com.example.promptlab.interview.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.promptlab.R
import com.example.promptlab.interview.domain.Usage
import com.example.promptlab.ui.theme.IndigoAccent
import com.example.promptlab.ui.theme.TokenTextStyle
import com.example.promptlab.ui.theme.VioletAccent
import java.util.Locale

@Composable
fun TokenMeter(
    meter: List<Int>,
    totalUsage: Usage,
    modifier: Modifier = Modifier,
) {
    val totalTokens = totalUsage.input + totalUsage.output
    val formattedTokens = String.format(Locale.US, "%,d", totalTokens)
    val formattedUsd = String.format(Locale.US, "%.4f", totalUsage.usd)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.interview_meter_tokens_cost, formattedTokens, formattedUsd),
            style = TokenTextStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (meter.isNotEmpty()) {
            val maxTokens = (meter.maxOrNull() ?: 1).coerceAtLeast(1)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                meter.forEachIndexed { index, tokens ->
                    val fraction = (tokens.toFloat() / maxTokens).coerceIn(0.25f, 1f)
                    val barHeight = (fraction * 16).dp
                    val color = if (index % 2 == 0) IndigoAccent else VioletAccent
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(barHeight)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }
        }
    }
}
