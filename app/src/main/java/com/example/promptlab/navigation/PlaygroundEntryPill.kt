package com.example.promptlab.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.promptlab.R
import com.example.promptlab.sampling.ui.SamplerColors
import com.example.promptlab.sampling.ui.SamplerText
import com.example.promptlab.ui.theme.TuneIcon

/** Small pill on the Idle screen that opens the Sampling playground. */
@Composable
fun PlaygroundEntryPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(SamplerColors.Surface)
                .border(1.dp, SamplerColors.OutlineVariant.copy(alpha = 0.4f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = TuneIcon,
                contentDescription = null,
                tint = SamplerColors.Primary,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = stringResource(R.string.sampler_title),
                style = SamplerText.MonoSm,
                color = SamplerColors.OnSurfaceVariant,
            )
        }
    }
}