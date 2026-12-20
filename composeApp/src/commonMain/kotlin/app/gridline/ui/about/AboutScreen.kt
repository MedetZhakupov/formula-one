package app.gridline.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import app.gridline.shared.domain.UserPreferences
import app.gridline.ui.components.GridlineCard
import app.gridline.ui.components.GridlineMark
import app.gridline.ui.components.ScreenHeader
import app.gridline.ui.components.SectionHeader
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.Spacing
import org.koin.compose.koinInject

@Composable
fun AboutScreen(modifier: Modifier = Modifier, prefs: UserPreferences = koinInject()) {
    val spoilerSafe by prefs.spoilerSafe.collectAsState()
    AboutContent(spoilerSafe, prefs::setSpoilerSafe, modifier)
}

@Composable
internal fun AboutContent(spoilerSafe: Boolean, onSpoilerSafeChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colors = Gridline.colors
    val haptic = LocalHapticFeedback.current
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item {
            ScreenHeader("About & settings", subtitle = "Gridline · free, ad-free, unofficial", leading = { GridlineMark() })
        }
        item { SectionHeader("Settings") }
        item {
            GridlineCard {
                Row(
                    Modifier.fillMaxWidth().toggleable(
                        value = spoilerSafe, role = Role.Switch,
                        onValueChange = {
                            haptic.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                            onSpoilerSafeChange(it)
                        },
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text("Spoiler-safe mode", style = Gridline.type.titleSmall, color = colors.textPrimary)
                        Text(
                            "Hide race results and standings until you tap to reveal them.",
                            style = Gridline.type.bodySmall, color = colors.textSecondary,
                        )
                    }
                    Switch(
                        checked = spoilerSafe, onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = colors.accent, checkedThumbColor = colors.onAccent,
                            uncheckedTrackColor = colors.surfaceHigh, uncheckedThumbColor = colors.textSecondary,
                            uncheckedBorderColor = colors.hairline,
                        ),
                    )
                }
            }
        }
        item { SectionHeader("About") }
        item {
            GridlineCard {
                Text(
                    "Gridline is an unofficial, free and ad-free fan app. It is not associated with Formula 1, the FIA, " +
                        "Formula One Management or any team.",
                    style = Gridline.type.body, color = colors.textPrimary,
                )
            }
        }
        item { SectionHeader("Data & credits") }
        item {
            GridlineCard {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Text(
                        "Race data comes from Jolpica-F1 (jolpi.ca) and is licensed under CC BY-NC-SA 4.0. " +
                            "It is provided as is, without any guarantee of accuracy or availability.",
                        style = Gridline.type.bodySmall, color = colors.textSecondary,
                    )
                    Text(
                        "Typeface: Inter by Rasmus Andersson, used under the SIL Open Font License 1.1. " +
                            "Team colours are our own and are not official.",
                        style = Gridline.type.bodySmall, color = colors.textSecondary,
                    )
                }
            }
        }
    }
}
