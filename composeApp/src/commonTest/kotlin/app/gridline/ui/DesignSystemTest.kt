package app.gridline.ui

import androidx.compose.ui.graphics.Color
import app.gridline.shared.domain.Constructor
import app.gridline.shared.domain.Driver
import app.gridline.shared.domain.RaceResult
import app.gridline.ui.calendar.countdownParts
import app.gridline.ui.calendar.dayAndMonth
import app.gridline.ui.calendar.formatSessionTime
import app.gridline.ui.results.positionDelta
import app.gridline.ui.theme.DarkGridlineColors
import app.gridline.ui.theme.GridlineColors
import app.gridline.ui.theme.LightGridlineColors
import app.gridline.ui.theme.contrastRatio
import app.gridline.ui.theme.readableOn
import app.gridline.ui.theme.teamColor
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class DesignSystemTest {
    private fun GridlineColors.textPairs(): List<Triple<String, Color, Color>> = listOf(
        Triple("primary on background", textPrimary, background),
        Triple("primary on surface", textPrimary, surface),
        Triple("secondary on background", textSecondary, background),
        Triple("secondary on surface", textSecondary, surface),
        Triple("secondary on surfaceHigh", textSecondary, surfaceHigh),
        Triple("tertiary on background", textTertiary, background),
        Triple("tertiary on surface", textTertiary, surface),
        Triple("accent as text on surface", accent, surface),
        Triple("accent as text on background", accent, background),
        Triple("onAccent on accent", onAccent, accent),
        Triple("onAccentSoft on accentSoft", onAccentSoft, accentSoft),
        Triple("onHero on heroStart", onHero, heroStart),
        Triple("onHero on heroEnd", onHero, heroEnd),
        Triple("onHeroMuted on heroEnd", onHeroMuted, heroEnd),
        Triple("onHeroMuted on heroStart", onHeroMuted, heroStart),
        Triple("heroAccent on heroStart", heroAccent, heroStart),
        Triple("onMedal on gold", onMedal, gold),
        Triple("onMedal on silver", onMedal, silver),
        Triple("onMedal on bronze", onMedal, bronze),
        Triple("positive on surface", positive, surface),
        Triple("negative on surface", negative, surface),
        Triple("warning on surface", warning, surface),
        Triple("fastestLap on surface", fastestLap, surface),
    )

    private fun assertAccessible(name: String, colors: GridlineColors) {
        colors.textPairs().forEach { (label, fg, bg) ->
            val ratio = contrastRatio(fg, bg)
            assertTrue(ratio >= 4.5f, "$name: $label contrast is $ratio, needs >= 4.5")
        }
    }

    @Test fun darkThemeMeetsWcagAA() = assertAccessible("dark", DarkGridlineColors)

    @Test fun lightThemeMeetsWcagAA() = assertAccessible("light", LightGridlineColors)

    @Test fun contrastRatioMatchesWcagReferenceValues() {
        assertEquals(21f, contrastRatio(Color.Black, Color.White), 0.01f)
        assertEquals(1f, contrastRatio(Color.White, Color.White), 0.001f)
    }

    @Test fun readableOnPicksTheBetterInk() {
        assertEquals(Color.White, readableOn(Color(0xFF101010)))
        assertNotEquals(Color.White, readableOn(Color(0xFFFFE066)))
    }

    @Test fun everyTeamHasADistinctAccentAndUnknownTeamsAreStable() {
        val ids = listOf("red_bull", "ferrari", "mercedes", "mclaren", "aston_martin", "alpine", "williams", "haas", "sauber", "rb")
        assertEquals(ids.size, ids.map { teamColor(it) }.toSet().size)
        assertEquals(teamColor("some_new_team"), teamColor("some_new_team"))
    }

    @Test fun countdownPartsSplitTheRemainingTime() {
        val now = Instant.parse("2099-03-06T10:00:00Z")
        val parts = countdownParts(Instant.parse("2099-03-08T13:04:05Z"), now)!!
        assertEquals(listOf(2, 3, 4, 5), listOf(parts.days, parts.hours, parts.minutes, parts.seconds))
        assertNull(countdownParts(now, now))
        assertNull(countdownParts(Instant.parse("2099-03-06T09:59:59Z"), now))
    }

    @Test fun dayAndMonthSplitsTheDateTile() {
        assertEquals("8" to "Mar", dayAndMonth("2099-03-08"))
        assertNull(dayAndMonth("not a date"))
    }

    @Test fun sessionTimeSplitsWeekdayFromClock() {
        val start = Instant.parse("2099-03-08T15:00:00Z")
        assertEquals("Sun 8 Mar" to "15:00", formatSessionTime(start, true, TimeZone.UTC))
        assertEquals("Sun 8 Mar" to "3:00 PM", formatSessionTime(start, false, TimeZone.UTC))
    }

    private fun result(positionText: String, grid: Int) = RaceResult(
        position = positionText.toIntOrNull() ?: 20, positionText = positionText,
        driver = Driver("d", "ABC", "1", "A", "B", "X"), constructor = Constructor("c", "C", "X"),
        grid = grid, laps = 1, status = "Finished", time = null, points = 0.0, fastestLapRank = null, fastestLapTime = null,
    )

    @Test fun positionDeltaIsGridMinusFinish() {
        assertEquals(3, positionDelta(result("2", 5)))
        assertEquals(-2, positionDelta(result("4", 2)))
        assertEquals(0, positionDelta(result("7", 7)))
    }

    @Test fun positionDeltaIsAbsentForNonFinishersAndPitLaneStarts() {
        assertNull(positionDelta(result("R", 5)))
        assertNull(positionDelta(result("3", 0)))
    }
}
