package com.example.promptlab.sampling.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.promptlab.R
import com.example.promptlab.sampling.ui.AccentBrush
import com.example.promptlab.sampling.ui.CardShape
import com.example.promptlab.sampling.ui.SamplerColors
import com.example.promptlab.sampling.ui.SamplerText

/** Rounded dark card used for every section. */
@Composable
internal fun SamplerCard(
    modifier: Modifier = Modifier,
    spacing: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(SamplerColors.Surface)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

/** Small uppercase label like PROMPT or PARAMETERS. */
@Composable
internal fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = SamplerText.MonoSm.copy(letterSpacing = 1.2.sp),
        color = SamplerColors.OnSurfaceVariant,
        modifier = modifier,
    )
}

/** Rounded mono pill. Used for the "No AI call" badge and slider values. */
@Composable
internal fun MonoPill(
    text: String,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 8.dp,
) {
    Text(
        text = text,
        style = SamplerText.MonoSm,
        color = SamplerColors.Primary,
        modifier = modifier
            .clip(CircleShape)
            .background(SamplerColors.SecondaryContainer.copy(alpha = 0.4f))
            .border(1.dp, SamplerColors.Primary.copy(alpha = 0.2f), CircleShape)
            .padding(horizontal = horizontalPadding, vertical = 4.dp),
    )
}

/**
 * One row: word, bar, value.
 * isCut = true draws the grey, struck-through look for words removed by Top-K / Top-P.
 */
@Composable
internal fun WordBarRow(
    word: String,
    fraction: Float,
    valueText: String,
    modifier: Modifier = Modifier,
    isCut: Boolean = false,
    valueWidth: Dp = 40.dp,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 150),
        label = "barFraction",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.width(112.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = word,
                style = SamplerText.BodyMd,
                color = if (isCut) SamplerColors.Outline else SamplerColors.OnSurface,
                textDecoration = if (isCut) TextDecoration.LineThrough else null,
                maxLines = 1,
                softWrap = false,
            )
            if (isCut) {
                Text(
                    text = stringResource(R.string.sampler_cut),
                    style = SamplerText.MonoSm,
                    color = SamplerColors.Outline,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(CircleShape)
                .background(SamplerColors.SurfaceHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFraction)
                    .clip(CircleShape)
                    .then(
                        if (isCut) {
                            Modifier.background(SamplerColors.OutlineVariant)
                        } else {
                            Modifier.background(AccentBrush)
                        },
                    ),
            )
        }

        Text(
            text = valueText,
            style = SamplerText.MonoSm,
            color = if (isCut) SamplerColors.Outline else SamplerColors.Primary,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.width(valueWidth),
        )
    }
}