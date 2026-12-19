# Gridline

An ad-free Formula 1 companion app built with Kotlin Multiplatform and Compose Multiplatform (Android + iOS).
Features: a "Next up" card with the next session (practice, qualifying, sprint, race) in your local time and a live countdown, the weekend schedule, race results, driver and constructor standings, and **spoiler-safe mode** (on by default: results and standings stay hidden until you tap to reveal; toggle under About & settings). Data from [Jolpica-F1](https://github.com/jolpica/jolpica-f1).
Unofficial; not affiliated with Formula 1, the FIA or FOM. No F1 logos, images or branding are used.

**Status:** free, ad-free, non-commercial (the data sources are CC BY-NC-SA; see `docs/DATA_SOURCES.md` before adding anything paid). "Gridline" is a neutral working name chosen to avoid F1 trademarks; it has not been checked for conflicts in the app stores.

Redesign (design system, both themes, before/after): see [docs/DESIGN.md](docs/DESIGN.md) and [docs/screenshots/redesign](docs/screenshots/redesign).

Screenshots: Android emulator (earlier build, pre-redesign):  [calendar](docs/screenshots/android-calendar.png), [results](docs/screenshots/android-race-results.png), [standings](docs/screenshots/android-standings.png), [error state](docs/screenshots/android-error-state.png). Desktop renders from UI tests (fixture data): [next up + schedule](docs/screenshots/desktop-render-next-up-and-schedule.png), [spoiler cover](docs/screenshots/desktop-render-spoiler-cover.png).

## Layout

| Module | What |
|---|---|
| `shared` | KMP, no UI. `domain` (models, `F1Repository` interface), `data` (Ktor client, DTOs, mappers, cache, `JolpicaF1Repository`), `di` (Koin module). |
| `composeApp` | KMP + Compose Multiplatform UI: theme, navigation, view models, screens. Android library, iOS framework (`ComposeApp`), and a JVM desktop target for quick UI iteration. |
| `androidApp` | Thin Android application (Activity + Application that starts Koin). |
| `iosApp` | Thin SwiftUI host. The Xcode project is generated from `iosApp/project.yml` with XcodeGen. |

## Decisions

* **Clean architecture:** UI → view models → `F1Repository` (domain interface) → `JolpicaF1Repository` → `JolpicaApi` (Ktor). Swapping the provider = a new `F1Repository` implementation bound in `sharedModule`. The raw response (not the domain model) is cached, so mapper fixes apply to existing cache.
* **DI: Koin.** Multiplatform with first-class Compose/ViewModel integration, no code generation or compiler plugin, tiny. (Alternatives: kotlin-inject is compile-time safe but needs KSP per target; manual DI scales poorly with ViewModels.)
* **Navigation: JetBrains `navigation-compose`** with type-safe `@Serializable` routes. Same API as Android Jetpack Navigation, official, supports iOS back gesture and state restoration. (Alternatives such as Voyager/Decompose are good but add a second paradigm.)
* **Caching:** cache-first with TTLs, persisted via multiplatform-settings (SharedPreferences / NSUserDefaults), stale-on-error fallback. Right-sized for a few small JSON documents; move to SQLDelight when we store laps/telemetry.
* **Networking:** Ktor 3 (OkHttp on Android/JVM, Darwin on iOS), kotlinx.serialization.

## Build and test

```
./gradlew :shared:testAndroidHostTest :shared:desktopTest :composeApp:testAndroidHostTest :composeApp:desktopTest   # unit tests
./gradlew :androidApp:assembleDebug                                                                                  # APK
./gradlew :composeApp:run                                                                                            # desktop preview (needs a display)
```

iOS (macOS only): `brew install xcodegen && cd iosApp && xcodegen generate && open iosApp.xcodeproj`.

Desktop UI tests need `libgl1` on Linux (Skiko). Screens are rendered to `composeApp/build/ui-screenshots` by `ScreenshotsTest`.

Requires JDK 17 and the Android SDK (compileSdk 37.2).

User pain-point research on the official app and the roadmap derived from it: [docs/MARKET_RESEARCH.md](docs/MARKET_RESEARCH.md).

See [docs/DATA_SOURCES.md](docs/DATA_SOURCES.md) for API verification, limits, licensing and the live-timing feasibility note.
