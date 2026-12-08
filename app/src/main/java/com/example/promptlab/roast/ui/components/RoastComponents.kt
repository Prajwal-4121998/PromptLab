package com.example.promptlab.roast.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.promptlab.R
import com.example.promptlab.roast.domain.Style
import com.example.promptlab.roast.ui.RoastAccentBrush
import com.example.promptlab.roast.ui.RoastButtonBrush
import com.example.promptlab.roast.ui.RoastCardShape
import com.example.promptlab.roast.ui.RoastColors
import com.example.promptlab.roast.ui.RoastFieldShape
import com.example.promptlab.roast.ui.RoastLimits
import com.example.promptlab.roast.ui.RoastText
import com.example.promptlab.ui.theme.ArrowBackIcon
import com.example.promptlab.ui.theme.ErrorIcon
import com.example.promptlab.ui.theme.RefreshIcon
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoastTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.roast_title),
                style = RoastText.TitleMd,
                color = RoastColors.OnSurface,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = ArrowBackIcon,
                    contentDescription = stringResource(R.string.roast_back),
                    tint = RoastColors.OnSurface,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = RoastColors.Background),
    )
}

@Composable
internal fun CodeInputCard(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    minLines: Int = 8,
) {
    var focused by remember { mutableStateOf(false) }
    val description = stringResource(R.string.roast_code_field_desc)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoastCardShape)
            .background(RoastColors.Card)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.roast_label_snippet).uppercase(),
                style = RoastText.Overline,
                color = RoastColors.OnSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(
                    R.string.roast_code_counter,
                    code.length,
                    RoastLimits.MAX_CODE_CHARS,
                ),
                style = RoastText.MonoSm,
                color = RoastColors.Outline,
            )
        }

        BasicTextField(
            value = code,
            onValueChange = onCodeChange,
            textStyle = RoastText.Code.copy(color = RoastColors.OnSurface),
            cursorBrush = SolidColor(RoastColors.Primary),
            minLines = minLines,
            maxLines = 14,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                .semantics { contentDescription = description },
            decorationBox = { innerTextField ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoastFieldShape)
                        .background(RoastColors.Inset)
                        .border(
                            width = 1.dp,
                            color = if (focused) {
                                RoastColors.Primary
                            } else {
                                RoastColors.OutlineVariant.copy(alpha = 0.4f)
                            },
                            shape = RoastFieldShape,
                        )
                        .padding(16.dp),
                ) {
                    if (code.isEmpty()) {
                        Text(
                            text = stringResource(R.string.roast_code_placeholder),
                            style = RoastText.Code,
                            color = RoastColors.Outline,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StyleChips(
    selected: Style,
    onSelect: (Style) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.roast_style_label),
            style = RoastText.LabelMd,
            color = RoastColors.OnSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StyleChip(R.string.roast_style_plain, selected == Style.PLAIN) {
                onSelect(Style.PLAIN)
            }
            StyleChip(R.string.roast_style_persona, selected == Style.PERSONA) {
                onSelect(Style.PERSONA)
            }
            StyleChip(R.string.roast_style_examples, selected == Style.EXAMPLES) {
                onSelect(Style.EXAMPLES)
            }
        }
    }
}

@Composable
private fun StyleChip(
    @StringRes label: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val base = Modifier
        .height(40.dp)
        .clip(CircleShape)

    val look = if (isSelected) {
        Modifier.background(RoastButtonBrush)
    } else {
        Modifier
            .background(RoastColors.Card)
            .border(1.dp, RoastColors.OutlineVariant.copy(alpha = 0.4f), CircleShape)
    }

    Box(
        modifier = base
            .then(look)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(label),
            style = RoastText.LabelMd,
            color = if (isSelected) Color.White else RoastColors.OnSurfaceVariant,
        )
    }
}

@Composable
internal fun RoastPrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .shadow(
                elevation = 12.dp,
                shape = CircleShape,
                ambientColor = Color.Transparent,
                spotColor = Color(0x595B5FE8),
            )
            .clip(CircleShape)
            .background(RoastButtonBrush)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = RoastText.LabelMd, color = Color.White)
    }
}

@Composable
internal fun RoastStopButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(RoastColors.Background)
            .border(2.dp, RoastAccentBrush, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(10.dp)
                .background(RoastColors.OnAccent, RoundedCornerShape(2.5.dp)),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.roast_button_stop),
            style = RoastText.LabelMd,
            color = RoastColors.OnAccent,
        )
    }
}

/** The pasted code, max 6 lines, with a fade at the bottom. */
@Composable
internal fun CodePreviewCard(code: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoastCardShape)
            .background(RoastColors.Card),
    ) {
        Text(
            text = code,
            style = RoastText.Code,
            color = RoastColors.OnSurfaceVariant,
            maxLines = 6,
            overflow = TextOverflow.Clip,
            modifier = Modifier.padding(24.dp),
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(32.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(RoastColors.Card.copy(alpha = 0f), RoastColors.Card),
                    ),
                ),
        )
    }
}

/** Live text with a sliding gradient line on top and a blinking cursor. */
@Composable
internal fun StreamingCard(text: String, modifier: Modifier = Modifier) {
    var cursorOn by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            cursorOn = !cursorOn
        }
    }

    val transition = rememberInfiniteTransition(label = "streamLine")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "streamLineProgress",
    )

    Column(
        modifier
            .fillMaxWidth()
            .clip(RoastCardShape)
            .background(RoastColors.Card),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(RoastColors.InsetHigh)
                .clipToBounds(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationX = size.width * (progress * 1.2f - 0.6f) }
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, RoastColors.Indigo, RoastColors.Violet),
                        ),
                    ),
            )
        }

        val styled = buildAnnotatedString {
            append(text)
            withStyle(
                SpanStyle(
                    color = if (cursorOn) RoastColors.Violet else Color.Transparent,
                    fontWeight = FontWeight.Bold,
                ),
            ) { append("|") }
        }
        Text(
            text = styled,
            style = RoastText.BodyLg,
            color = RoastColors.OnSurface,
            modifier = Modifier.padding(24.dp),
        )
    }
}

@Composable
internal fun RoastErrorCard(
    message: String,
    showRetry: Boolean,
    onTryAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoastCardShape)
            .background(RoastColors.ErrorTint)
            .border(1.dp, RoastColors.OnErrorTint.copy(alpha = 0.2f), RoastCardShape)
            .padding(24.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(
                imageVector = ErrorIcon,
                contentDescription = null,
                tint = RoastColors.OnErrorTint,
                modifier = Modifier.size(22.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.roast_error_title),
                    style = RoastText.TitleMd,
                    color = RoastColors.OnErrorTint,
                )
                Text(
                    text = message,
                    style = RoastText.BodyMd,
                    color = RoastColors.OnErrorTint.copy(alpha = 0.9f),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (showRetry) {
            Row(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .background(RoastColors.InsetHigh)
                    .clickable(role = Role.Button, onClick = onTryAgain)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = RefreshIcon,
                    contentDescription = null,
                    tint = RoastColors.OnSurface,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.roast_error_retry),
                    style = RoastText.LabelMd,
                    color = RoastColors.OnSurface,
                )
            }
        }
    }
}