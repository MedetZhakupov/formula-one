package app.gridline.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.runComposeUiTest
import app.gridline.shared.domain.Circuit
import app.gridline.shared.domain.Constructor
import app.gridline.shared.domain.Driver
import app.gridline.shared.domain.Race
import app.gridline.shared.domain.RaceResult
import app.gridline.shared.domain.RaceWithResults
import app.gridline.shared.domain.Session
import app.gridline.shared.domain.SessionType
import app.gridline.ui.calendar.CalendarList
import app.gridline.ui.results.ResultsList
import app.gridline.ui.theme.GridlineTheme
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Instant

/** Headless Compose UI tests (JVM, no display needed). */
@OptIn(ExperimentalTestApi::class)
class ScreensUiTest {
    private val race = Race(
        season = "2099", round = 1, name = "Test Grand Prix",
        circuit = Circuit("c", "Test Circuit", "Town", "Land"),
        startUtc = Instant.parse("2099-03-08T13:00:00Z"), date = "2099-03-08",
        sessions = listOf(
            Session(SessionType.FirstPractice, Instant.parse("2099-03-06T10:00:00Z")),
            Session(SessionType.Qualifying, Instant.parse("2099-03-07T13:00:00Z")),
            Session(SessionType.Race, Instant.parse("2099-03-08T13:00:00Z")),
        ),
    )
    private val withResults = RaceWithResults(
        race,
        listOf(
            RaceResult(
                position = 1, positionText = "1",
                driver = Driver("d", "ABC", "7", "Ada", "Lovelace", "British"),
                constructor = Constructor("team", "Team One", "British"),
                grid = 1, laps = 50, status = "Finished", time = "1:30:00.000",
                points = 25.0, fastestLapRank = 1, fastestLapTime = "1:20.000",
            ),
        ),
    )

    @Test
    fun calendarShowsNextUpCardAndWeekendSchedule() = runComposeUiTest {
        setContent { GridlineTheme { CalendarList(listOf(race), onRaceClick = {}) } }
        onNodeWithText("NEXT UP", substring = true).assertIsDisplayed()
        onNodeWithText("THIS WEEKEND'S SCHEDULE").assertIsDisplayed()
        saveScreenshot("calendar-next-up")
        // "Practice 1" is the next unfinished session, shown in the highlight card and in the weekend list.
        assertTrue(onAllNodesWithTextCount("Practice 1") >= 2)
    }

    /** Writes a render of the root node to build/ui-screenshots for visual review. */
    private fun androidx.compose.ui.test.ComposeUiTest.saveScreenshot(name: String) {
        val image = onRoot().captureToImage().toAwtImage()
        val dir = java.io.File("build/ui-screenshots").apply { mkdirs() }
        javax.imageio.ImageIO.write(image, "png", java.io.File(dir, "$name.png"))
    }

    private fun androidx.compose.ui.test.ComposeUiTest.onAllNodesWithTextCount(text: String) =
        onAllNodes(androidx.compose.ui.test.hasText(text)).fetchSemanticsNodes().size

    @Test
    fun hiddenResultsShowCoverAndNoDriverNames() = runComposeUiTest {
        var revealed = false
        setContent { GridlineTheme { ResultsList(withResults, hidden = !revealed, onReveal = { revealed = true }) } }
        onNodeWithText("Show results").assertIsDisplayed()
        saveScreenshot("results-spoiler-cover")
        assertTrue(onAllNodes(androidx.compose.ui.test.hasText("Ada Lovelace")).fetchSemanticsNodes().isEmpty())
        onNodeWithText("Show results").performClick()
        assertTrue(revealed)
    }

    @Test
    fun visibleResultsShowDrivers() = runComposeUiTest {
        setContent { GridlineTheme { ResultsList(withResults, hidden = false, canHideAgain = true) } }
        onNodeWithText("Ada Lovelace").assertIsDisplayed()
        onNodeWithText("Hide results again").assertIsDisplayed()
    }
}
