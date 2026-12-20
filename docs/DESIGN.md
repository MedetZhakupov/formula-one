# Gridline design system

Code lives in `composeApp/src/commonMain/kotlin/app/gridline/ui/{theme,components}`.

* **Tokens** (`theme/`): `Gridline.colors` (dark-first palette + polished light theme; every text pair >= WCAG AA 4.5:1,
  enforced by `DesignSystemTest`), `Gridline.type` (Inter, bundled under the SIL OFL; numeric styles use tabular figures),
  `Spacing` (4-pt scale), `Shapes`, `Elevation` (dark: tone + hairline; light: soft shadow), `Motion`, `teamColor()`.
* **Components** (`components/`, `common/`): `GridlineCard`, `SectionHeader`, `ScreenHeader`, `SegmentedTabs`, `GridlineChip`,
  `PrimaryButton`, `TextAction`, `Pill`, `IconAction`, skeleton loaders, `StatePanel`/`ErrorView`/`EmptyView`/`StaleBanner`,
  `SpoilerCover`, `CountdownTiles`, `PositionBadge`, `PositionDelta`, `PointsBar`, `GridlineNavBar`/`GridlineNavRail`.
* **Platform feel**: bottom bar is a flat tab bar on iOS and a pill-indicator bar on Android; pushed screens slide the full
  width on iOS (with parallax) and a shorter distance on Android; windows >= 720dp get a side rail and a centred 720dp column.
  Haptics use Compose's common `LocalHapticFeedback` (segment ticks, toggle, confirm).
* **Insets**: edge-to-edge; `Scaffold` consumes `WindowInsets.safeDrawing`, nav bars extend under the gesture area.
* **Previews / screenshots**: `ui/preview/Previews.kt` (`@Preview`s) and `ScreenshotsTest` (renders every screen in both
  themes, a 1.8x font-scale run and a tablet-width run to `composeApp/build/ui-screenshots`). Fixture data is fictional.
* Team colours are our own stylised hues (see `TeamColors.kt`); no team or F1 imagery is used.

## Choices that need a human's taste

1. **Accent colour**: electric "volt" lime (`#C8F23D` dark / `#3F5B00` light). Deliberately not F1 red. Alternatives: ice blue, coral.
2. **Typeface**: Inter (neutral, excellent tabular figures). A more characterful display face for titles is possible.
3. **Team colours**: stylised, not official livery colours; accuracy vs. trademark-safety trade-off.
4. **Hero card is dark in light theme too** (so the countdown always pops); could follow the theme instead.
5. **Calendar defaults to "Upcoming"** (finished rounds are one tap away under Completed/All).
6. Not added: a manual theme override (System/Light/Dark). It needs a new preference in `shared`; easy follow-up.
