package app.gridline.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.gridline.ui.common.UiPlatform
import app.gridline.ui.common.currentPlatform
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Shapes
import app.gridline.ui.theme.Spacing

data class NavItem(val label: String, val icon: ImageVector, val selected: Boolean, val onClick: () -> Unit)

@Composable
private fun navTint(selected: Boolean) = animateColorAsState(
    if (selected) Gridline.colors.accent else Gridline.colors.textTertiary, label = "navTint",
).value

/**
 * Bottom navigation. Android: Material-style pill indicator behind the icon. iOS: flat tab bar, tinted icon + label,
 * hairline on top. Both extend under the system navigation bar / home indicator.
 */
@Composable
fun GridlineNavBar(items: List<NavItem>, modifier: Modifier = Modifier) {
    val colors = Gridline.colors
    val ios = currentPlatform == UiPlatform.Ios
    Column(modifier.background(colors.surface)) {
        HorizontalDivider(color = colors.hairline)
        Row(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .padding(horizontal = Spacing.lg),
        ) {
            items.forEach { item -> NavBarItem(item, ios, Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun NavBarItem(item: NavItem, ios: Boolean, modifier: Modifier) {
    val haptic = LocalHapticFeedback.current
    val tint = navTint(item.selected)
    val indicator by animateColorAsState(
        if (item.selected && !ios) Gridline.colors.accentSoft else androidx.compose.ui.graphics.Color.Transparent, label = "indicator",
    )
    Column(
        modifier.heightIn(min = if (ios) 52.dp else 64.dp).selectable(
            selected = item.selected, role = Role.Tab,
            onClick = { if (!item.selected) { haptic.performHapticFeedback(HapticFeedbackType.SegmentTick); item.onClick() } },
        ).padding(vertical = Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Box(Modifier.clip(Shapes.pill).background(indicator).padding(horizontal = if (ios) 0.dp else 20.dp, vertical = 4.dp)) {
            Icon(item.icon, contentDescription = null, tint = if (item.selected && !ios) Gridline.colors.onAccentSoft else tint, modifier = Modifier.size(24.dp))
        }
        Text(item.label, style = Gridline.type.caption, color = if (item.selected && !ios) Gridline.colors.textPrimary else tint)
    }
}

/** Side navigation for wide windows (tablets, unfolded foldables, desktop). */
@Composable
fun GridlineNavRail(items: List<NavItem>, modifier: Modifier = Modifier, header: @Composable () -> Unit = {}) {
    val colors = Gridline.colors
    Row(modifier.fillMaxHeight().background(colors.surface)) {
        Column(
            Modifier.width(88.dp).fillMaxHeight()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                .padding(vertical = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            header()
            items.forEach { item ->
                val tint = navTint(item.selected)
                val haptic = LocalHapticFeedback.current
                Column(
                    Modifier.fillMaxWidth().clip(Shapes.medium).selectable(
                        selected = item.selected, role = Role.Tab,
                        onClick = { if (!item.selected) { haptic.performHapticFeedback(HapticFeedbackType.SegmentTick); item.onClick() } },
                    ).background(if (item.selected) colors.accentSoft else androidx.compose.ui.graphics.Color.Transparent).padding(vertical = Spacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(item.icon, null, tint = if (item.selected) colors.onAccentSoft else tint, modifier = Modifier.size(24.dp))
                    Text(item.label, style = Gridline.type.caption, color = if (item.selected) colors.onAccentSoft else tint)
                }
            }
        }
        VerticalHairline()
    }
}

@Composable
private fun VerticalHairline() {
    Box(Modifier.width(1.dp).fillMaxHeight().background(Gridline.colors.hairline))
}
