package com.example.promptlab.roast.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.promptlab.R
import com.example.promptlab.roast.domain.ScoreBand
import com.example.promptlab.roast.ui.RoastCardShape
import com.example.promptlab.roast.ui.RoastColors
import com.example.promptlab.roast.ui.RoastFieldShape
import com.example.promptlab.roast.ui.RoastText

private val GlowBrush = Brush.linearGradient(
    listOf(
        RoastColors.Indigo.copy(alpha = 0.55f),
        RoastColors.Violet.copy(alpha = 0.55f),
    ),
)

private val RoastLineStyle = TextStyle(
    fontSize = 22.sp,
    lineHeight = 28.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = (-0.3).sp,
)

private val ScoreStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 40.sp,
    lineHeight = 40.sp,
    fontWeight = FontWeight.Bold,
)

/** The card people screenshot. Code, roast, fix, big score, footer. */
@Composable
internal fun RoastCard(
    code: String,
    roast: String,
    fix: String,
    score: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 24.dp,
                shape = RoastCardShape,
                ambientColor = Color.Transparent,
                spotColor = Color(0x405B5FE8),
            )
            .clip(RoastCardShape)
            .background(RoastColors.Card)
            .border(1.dp, GlowBrush, RoastCardShape)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CodeBlock(
            text = code,
            background = RoastColors.Inset,
            textColor = RoastColors.OnSurfaceVariant,
            maxLines = 6,
        )

        Text(text = roast, style = RoastLineStyle, color = RoastColors.OnSurface)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.roast_card_fix_label).uppercase(),
                style = RoastText.Overline,
                color = RoastColors.Primary,
            )
            CodeBlock(
                text = fix,
                background = RoastColors.InsetHigh,
                textColor = RoastColors.OnSurface,
                maxLines = Int.MAX_VALUE,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            ScoreCount(score = score)
            Text(
                text = stringResource(R.string.roast_card_footer),
                style = RoastText.MonoSm,
                color = RoastColors.Outline,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Shown when the reply is not in the Roast format. */
@Composable
internal fun PlainReplyCard(text: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoastCardShape)
            .background(RoastColors.Card)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.roast_plain_label).uppercase(),
            style = RoastText.Overline,
            color = RoastColors.OnSurfaceVariant,
        )
        Text(text = text, style = RoastText.BodyLg, color = RoastColors.OnSurface)
    }
}

@Composable
private fun CodeBlock(
    text: String,
    background: Color,
    textColor: Color,
    maxLines: Int,
) {
    Text(
        text = text,
        style = RoastText.Code,
        color = textColor,
        maxLines = maxLines,
        overflow = TextOverflow.Clip,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoastFieldShape)
            .background(background)
            .padding(12.dp),
    )
}

@Composable
private fun ScoreCount(score: Int) {
    // Start at 0 and count up. In previews there is no animation, so show the score at once.
    val inPreview = LocalInspectionMode.current
    var target by remember(score) { mutableIntStateOf(if (inPreview) score else 0) }
    LaunchedEffect(score) { target = score }

    val shown by animateIntAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "scoreCount",
    )

    val description = stringResource(R.string.roast_score_desc, score)
    Text(
        text = "$shown/10",
        style = ScoreStyle,
        color = bandColor(ScoreBand.of(score)),
        // TalkBack reads the final score once, not every number while it counts.
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
    )
}

private fun bandColor(band: ScoreBand): Color = when (band) {
    ScoreBand.LOW -> RoastColors.ScoreRed
    ScoreBand.MID -> RoastColors.ScoreAmber
    ScoreBand.HIGH -> RoastColors.ScoreGreen
}