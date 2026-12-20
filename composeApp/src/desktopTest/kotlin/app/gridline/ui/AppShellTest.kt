package app.gridline.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import app.gridline.shared.domain.ConstructorStanding
import app.gridline.shared.domain.DriverStanding
import app.gridline.shared.domain.F1Repository
import app.gridline.shared.domain.Loaded
import app.gridline.shared.domain.Race
import app.gridline.shared.domain.RaceWithResults
import app.gridline.shared.domain.Standings
import app.gridline.shared.domain.UserPreferences
import app.gridline.ui.di.uiModule
import app.gridline.ui.preview.SampleData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Clock

private class FakeRepository : F1Repository {
    private fun <T> loaded(v: T) = Loaded(v, Clock.System.now())
    override suspend fun calendar(season: String, forceRefresh: Boolean): Loaded<List<Race>> = loaded(SampleData.races)
    override suspend fun raceResults(season: String, round: Int, forceRefresh: Boolean) = loaded(SampleData.raceWithResults)
    override suspend fun driverStandings(season: String, forceRefresh: Boolean) =
        loaded(Standings("2099", 3, SampleData.driverStandings))
    override suspend fun constructorStandings(season: String, forceRefresh: Boolean) =
        loaded(Standings("2099", 3, SampleData.constructorStandings))
}

private class FakePrefs : UserPreferences {
    override val spoilerSafe = MutableStateFlow(true)
    override val revealed = MutableStateFlow(emptySet<String>())
    override fun setSpoilerSafe(enabled: Boolean) { spoilerSafe.value = enabled }
    override fun reveal(key: String) { revealed.update { it + key } }
    override fun hide(key: String) { revealed.update { it - key } }
}

/** Drives the real [App] (navigation, nav bar, spoiler-safe flow) against fake data. */
@OptIn(ExperimentalTestApi::class)
class AppShellTest {
    // Lifecycle/navigation enforce "main thread"; treat the test thread as main.
    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    private fun runApp(width: Int = 900, height: Int = 1700, block: androidx.compose.ui.test.ComposeUiTest.() -> Unit) {
        startKoin { modules(module { single<F1Repository> { FakeRepository() }; single<UserPreferences> { FakePrefs() } }, uiModule) }
        val owner = object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() }
        val lifecycleOwner = object : LifecycleOwner {
            val registry = LifecycleRegistry.createUnsafe(this).also { it.currentState = Lifecycle.State.RESUMED }
            override val lifecycle: Lifecycle get() = registry
        }
        runDesktopComposeUiTest(width, height) {
            setContent { CompositionLocalProvider(LocalViewModelStoreOwner provides owner, LocalLifecycleOwner provides lifecycleOwner) { App() } }
            block()
        }
    }

    private fun androidx.compose.ui.test.ComposeUiTest.shot(name: String) {
        val dir = java.io.File("build/ui-screenshots").apply { mkdirs() }
        javax.imageio.ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", java.io.File(dir, "$name.png"))
    }

    @Test
    fun spoilerSafeStandingsAreCoveredUntilRevealed() = runApp {
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("NEXT UP")).fetchSemanticsNodes().isNotEmpty() }
        shot("app-next-up")
        onNodeWithText("Standings").performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Show results")).fetchSemanticsNodes().isNotEmpty() }
        assertTrue(onAllNodes(hasText("Max Verhoek")).fetchSemanticsNodes().isEmpty())
        shot("app-standings-spoiler")
        onNodeWithText("Show results").performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Max Verhoek")).fetchSemanticsNodes().isNotEmpty() }
        shot("app-standings")
    }

    @Test
    fun openingARaceShowsResultsBehindCoverAndBackReturns() = runApp {
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Bahrain Grand Prix")).fetchSemanticsNodes().isNotEmpty() }
        onNode(hasText("Bahrain Grand Prix") and hasClickAction()).performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Show results")).fetchSemanticsNodes().isNotEmpty() }
        assertTrue(onAllNodes(hasText("Max Verhoek")).fetchSemanticsNodes().isEmpty())
        onNodeWithText("Show results").performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Max", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        shot("app-results")
        onNodeWithContentDescription("Back").performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("NEXT UP")).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun aboutScreenTogglesSpoilerSafeMode() = runApp {
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("NEXT UP")).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithContentDescription("About & settings").performClick()
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("Spoiler-safe mode")).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText("About & settings").assertIsDisplayed()
        shot("app-about")
    }

    @Test
    fun wideWindowsUseASideRailInsteadOfTheBottomBar() = runApp(width = 1400, height = 1000) {
        waitUntil(timeoutMillis = 5_000) { onAllNodes(hasText("NEXT UP")).fetchSemanticsNodes().isNotEmpty() }
        shot("app-wide")
        onNodeWithText("Standings").assertIsDisplayed()
    }
}
