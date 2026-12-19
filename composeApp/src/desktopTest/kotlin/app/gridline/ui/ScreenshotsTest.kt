package app.gridline.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import app.gridline.ui.about.AboutContent
import app.gridline.ui.calendar.CalendarList
import app.gridline.ui.common.EmptyView
import app.gridline.ui.common.ErrorView
import app.gridline.ui.common.ListSkeletonForCalendar
import app.gridline.ui.components.GridlineIcons
import app.gridline.ui.components.GridlineNavBar
import app.gridline.ui.components.NavItem
import app.gridline.ui.preview.SampleData
import app.gridline.ui.results.ResultsList
import app.gridline.ui.standings.ConstructorList
import app.gridline.ui.standings.DriverList
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.GridlineTheme
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Renders every screen in both themes to `build/ui-screenshots/<name>-<dark|light>.png` for visual review, and checks
 * each render is non-blank. Fixture data only; the clock is pinned so output is reproducible.
 */
@OptIn(ExperimentalTestApi::class)
class ScreenshotsTest {
    private fun shot(
        name: String,
        widthDp: Int = 412,
        heightDp: Int = 860,
        density: Float = 2f,
        fontScale: Float = 1f,
        content: @Composable () -> Unit,
    ) {
        for (dark in listOf(true, false)) runDesktopComposeUiTest((widthDp * density).toInt(), (heightDp * density).toInt()) {
            mainClock.autoAdvance = false // skeleton shimmer and live pulse loop forever
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                    GridlineTheme(darkTheme = dark) {
                        Surface(Modifier.size(widthDp.dp, heightDp.dp), color = Gridline.colors.background) { content() }
                    }
                }
            }
            mainClock.advanceTimeBy(1500)
            val image = onRoot().captureToImage().toAwtImage()
            val dir = java.io.File("build/ui-screenshots").apply { mkdirs() }
            javax.imageio.ImageIO.write(image, "png", java.io.File(dir, "$name-${if (dark) "dark" else "light"}.png"))
            val distinct = HashSet<Int>().also { s -> for (x in 0 until image.width step 7) for (y in 0 until image.height step 7) s += image.getRGB(x, y) }
            assertTrue(distinct.size > 8, "$name ($dark) rendered blank")
        }
    }

    @Test fun calendar() = shot("calendar") { CalendarList(SampleData.races, {}, nowOverride = SampleData.now) }
    @Test fun calendarLargeFont() = shot("calendar-large-font", fontScale = 1.8f) { CalendarList(SampleData.races, {}, nowOverride = SampleData.now) }
    @Test fun calendarTablet() = shot("calendar-tablet", 840, 900, 1.5f) { CalendarList(SampleData.races, {}, nowOverride = SampleData.now) }
    @Test fun results() = shot("results") { ResultsList(SampleData.raceWithResults, canHideAgain = true) }
    @Test fun resultsHidden() = shot("results-spoiler-cover") { ResultsList(SampleData.raceWithResults, hidden = true) }
    @Test fun drivers() = shot("drivers") { DriverList(SampleData.driverStandings) }
    @Test fun constructors() = shot("constructors") { ConstructorList(SampleData.constructorStandings) }
    @Test fun about() = shot("about") { AboutContent(spoilerSafe = true, onSpoilerSafeChange = {}) }
    @Test fun loading() = shot("loading") { ListSkeletonForCalendar() }
    @Test fun error() = shot("error") { ErrorView("Couldn't load data. Check your connection and try again.", {}) }
    @Test fun empty() = shot("empty") { EmptyView("No results yet. They appear after the race has finished.") }
    @Test fun navBar() = shot("navbar", 412, 140) {
        GridlineNavBar(
            listOf(
                NavItem("Next up", GridlineIcons.Calendar, true) {},
                NavItem("Standings", GridlineIcons.Trophy, false) {},
            ),
        )
    }
}
