package app.gridline.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.gridline.ui.components.GridlineCard
import app.gridline.ui.components.GridlineIcons
import app.gridline.ui.components.PrimaryButton
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Shapes
import app.gridline.ui.theme.Spacing

/** Shown instead of results/standings while spoiler-safe mode is on and the user has not revealed them. */
@Composable
fun SpoilerCover(message: String, onReveal: () -> Unit, modifier: Modifier = Modifier) {
    GridlineCard(modifier.fillMaxWidth(), shape = Shapes.large, contentPadding = androidx.compose.foundation.layout.PaddingValues(Spacing.xxl)) {
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Gridline.colors.accentSoft),
                contentAlignment = Alignment.Center,
            ) { Icon(GridlineIcons.EyeOff, null, Modifier.size(30.dp), tint = Gridline.colors.onAccentSoft) }
            Text("Spoiler-safe mode", style = Gridline.type.title, color = Gridline.colors.textPrimary)
            Text(message, textAlign = TextAlign.Center, style = Gridline.type.body, color = Gridline.colors.textSecondary)
            PrimaryButton("Show results", onReveal, Modifier.padding(top = Spacing.sm), icon = GridlineIcons.Eye)
            Text(
                "You can turn this off under About & settings.",
                style = Gridline.type.caption, color = Gridline.colors.textTertiary, textAlign = TextAlign.Center,
            )
        }
    }
}
