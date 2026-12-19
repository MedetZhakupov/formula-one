package app.gridline.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.gridline.ui.theme.Elevation
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Shapes
import app.gridline.ui.theme.Spacing

/**
 * The base surface for grouped content. Dark theme: raised tone + hairline border. Light theme: white + soft shadow.
 * Pass [onClick] to make it tappable (ripple + subtle press scale). [accent] draws a team-colour edge on the start side.
 */
@Composable
fun GridlineCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = Shapes.medium,
    containerColor: Color = Gridline.colors.surface,
    accent: Color? = null,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(Spacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = Gridline.colors
    val border = BorderStroke(1.dp, colors.hairline)
    val elevation = if (colors.isDark) Elevation.none else Elevation.card
    val inner: @Composable () -> Unit = {
        Box {
            Column(Modifier.fillMaxWidth().padding(contentPadding), content = content)
            if (accent != null) {
                Box(Modifier.align(Alignment.CenterStart).width(4.dp).height(28.dp).clip(Shapes.pill).background(accent))
            }
        }
    }
    if (onClick != null) {
        val source = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick, modifier = modifier.pressScale(source), shape = shape, color = containerColor,
            border = border, shadowElevation = elevation, interactionSource = source, content = inner,
        )
    } else {
        Surface(modifier, shape = shape, color = containerColor, border = border, shadowElevation = elevation, content = inner)
    }
}

/** Upper-case section label with an optional trailing slot. */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, trailing: (@Composable RowScope.() -> Unit)? = null) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = Spacing.xs).padding(top = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title.uppercase(),
            style = Gridline.type.overline,
            color = Gridline.colors.textTertiary,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        trailing?.invoke(this)
    }
}

/** Large screen title with optional subtitle and trailing actions (e.g. About). */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().padding(top = Spacing.sm, bottom = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Text(title, style = Gridline.type.largeTitle, color = Gridline.colors.textPrimary, modifier = Modifier.semantics { heading() })
            if (subtitle != null) Text(subtitle, style = Gridline.type.bodySmall, color = Gridline.colors.textSecondary)
        }
        actions?.invoke(this)
    }
}

/** Round icon button on a raised surface; min 48dp touch target. */
@Composable
fun IconAction(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick, shape = CircleShape, color = Gridline.colors.surface,
        border = BorderStroke(1.dp, Gridline.colors.hairline),
        modifier = modifier.size(Spacing.touch).pressScale(source).semantics { contentDescription = description },
        interactionSource = source,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Gridline.colors.textPrimary, modifier = Modifier.size(22.dp))
        }
    }
}

/** Filled accent call-to-action. Fires a confirm haptic. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val haptic = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = { haptic.performHapticFeedback(HapticFeedbackType.Confirm); onClick() },
        shape = Shapes.pill, color = Gridline.colors.accent, contentColor = Gridline.colors.onAccent,
        modifier = modifier.heightIn(min = Spacing.touch).pressScale(source), interactionSource = source,
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.xxl, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
        ) {
            if (icon != null) Icon(icon, null, Modifier.size(20.dp))
            Text(text, style = Gridline.type.bodyStrong, color = Gridline.colors.onAccent)
        }
    }
}

/** Quiet text-style action, e.g. "Try again" or "Hide results again". */
@Composable
fun TextAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick, shape = Shapes.pill, color = Gridline.colors.surfaceHigh,
        modifier = modifier.heightIn(min = 40.dp).pressScale(source), interactionSource = source,
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            if (icon != null) Icon(icon, null, Modifier.size(18.dp), tint = Gridline.colors.textPrimary)
            Text(text, style = Gridline.type.label, color = Gridline.colors.textPrimary)
        }
    }
}

/** Small rounded status label. */
@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = Gridline.colors.accentSoft,
    content: Color = Gridline.colors.onAccentSoft,
    icon: ImageVector? = null,
) {
    Row(
        modifier.clip(Shapes.pill).background(background).padding(horizontal = Spacing.sm + 2.dp, vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(14.dp), tint = content)
        Text(text, style = Gridline.type.label, color = content)
    }
}
