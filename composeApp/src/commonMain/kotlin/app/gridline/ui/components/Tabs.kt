package app.gridline.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Shapes

/** Segmented control (iOS-style) with a sliding indicator; used for Drivers/Constructors and calendar filters. */
@Composable
fun SegmentedTabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    val colors = Gridline.colors
    BoxWithConstraints(
        modifier.fillMaxWidth().clip(Shapes.pill).background(colors.surfaceHigh).padding(3.dp),
    ) {
        val segment = maxWidth / options.size
        val offset by animateDpAsState(segment * selected, spring(stiffness = 500f), label = "segmentOffset")
        Box(
            Modifier.offset(x = offset).width(segment).height(40.dp).clip(Shapes.pill)
                .background(if (colors.isDark) colors.accent else colors.surface),
        )
        Row(Modifier.selectableGroup()) {
            options.forEachIndexed { index, label ->
                val isSelected = index == selected
                val textColor by animateColorAsState(
                    if (isSelected) (if (colors.isDark) colors.onAccent else colors.textPrimary) else colors.textSecondary,
                    label = "segmentText",
                )
                Box(
                    Modifier.weight(1f).heightIn(min = 40.dp).clip(Shapes.pill).selectable(
                        selected = isSelected, role = Role.Tab,
                        onClick = {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                onSelect(index)
                            }
                        },
                    ).padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label, style = Gridline.type.label, color = textColor, textAlign = TextAlign.Center,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Filter chip. */
@Composable
fun GridlineChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = Gridline.colors
    val background by animateColorAsState(if (selected) colors.accentSoft else colors.surface, label = "chipBg")
    val content = if (selected) colors.onAccentSoft else colors.textSecondary
    Surface(
        onClick = onClick, modifier = modifier.heightIn(min = 40.dp), shape = Shapes.pill, color = background,
        border = BorderStroke(1.dp, if (selected) colors.accent.copy(alpha = 0.5f) else colors.hairline),
    ) {
        Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
            Text(label, style = Gridline.type.label, color = content)
        }
    }
}
