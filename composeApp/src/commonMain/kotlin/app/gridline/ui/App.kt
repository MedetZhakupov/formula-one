package app.gridline.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.gridline.ui.about.AboutScreen
import app.gridline.ui.calendar.CalendarScreen
import app.gridline.ui.common.UiPlatform
import app.gridline.ui.common.currentPlatform
import app.gridline.ui.components.GridlineIcons
import app.gridline.ui.components.GridlineMark
import app.gridline.ui.components.GridlineNavBar
import app.gridline.ui.components.GridlineNavRail
import app.gridline.ui.components.IconAction
import app.gridline.ui.components.NavItem
import app.gridline.ui.results.RaceResultsScreen
import app.gridline.ui.standings.StandingsScreen
import app.gridline.ui.theme.Gridline
import app.gridline.ui.theme.GridlineTheme
import app.gridline.ui.theme.Motion
import app.gridline.ui.theme.Spacing
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.foundation.layout.Row as LayoutRow

// Type-safe navigation routes.
@Serializable
data object CalendarRoute

@Serializable
data object StandingsRoute

@Serializable
data object AboutRoute

@Serializable
data class ResultsRoute(val season: String, val round: Int, val title: String)

/** Windows at least this wide get a side rail instead of the bottom bar (tablets, unfolded foldables, desktop). */
private val RailBreakpoint = 720.dp

@Composable
fun App() {
    GridlineTheme {
        val nav = rememberNavController()
        val backStack by nav.currentBackStackEntryAsState()
        val destination = backStack?.destination
        val onCalendar = destination?.hasRoute<CalendarRoute>() == true
        val onStandings = destination?.hasRoute<StandingsRoute>() == true
        val isTopLevel = destination == null || onCalendar || onStandings
        val items = listOf(
            NavItem("Next up", GridlineIcons.Calendar, onCalendar || destination == null) { nav.navigateTopLevel(CalendarRoute) },
            NavItem("Standings", GridlineIcons.Trophy, onStandings) { nav.navigateTopLevel(StandingsRoute) },
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= RailBreakpoint
            Surface(Modifier.fillMaxSize(), color = Gridline.colors.background) {
                Row(Modifier.fillMaxSize()) {
                    if (wide && isTopLevel) {
                        GridlineNavRail(items, header = { GridlineMark(Modifier.padding(bottom = Spacing.lg)) })
                    }
                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = Gridline.colors.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        topBar = {
                            if (destination?.hasRoute<ResultsRoute>() == true || destination?.hasRoute<AboutRoute>() == true) {
                                DetailTopBar(onBack = { nav.popBackStack() })
                            }
                        },
                        bottomBar = { if (!wide && isTopLevel) GridlineNavBar(items) },
                    ) { padding ->
                        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                            NavHost(
                                nav, startDestination = CalendarRoute,
                                modifier = Modifier.widthIn(max = Spacing.contentMaxWidth).fillMaxSize(),
                                enterTransition = { fadeIn(tween(Motion.Standard)) },
                                exitTransition = { fadeOut(tween(Motion.Quick)) },
                                popEnterTransition = { fadeIn(tween(Motion.Standard)) },
                                popExitTransition = { fadeOut(tween(Motion.Quick)) },
                            ) {
                                composable<CalendarRoute>(
                                    exitTransition = { pushExit(ResultsRoute::class.simpleName!!, AboutRoute::class.simpleName!!) },
                                    popEnterTransition = { popEnter() },
                                ) {
                                    CalendarScreen(
                                        viewModel = koinViewModel(),
                                        onRaceClick = { nav.navigate(ResultsRoute(it.season, it.round, it.name)) },
                                        onAbout = { nav.navigate(AboutRoute) },
                                    )
                                }
                                composable<StandingsRoute>(
                                    exitTransition = { pushExit(ResultsRoute::class.simpleName!!, AboutRoute::class.simpleName!!) },
                                    popEnterTransition = { popEnter() },
                                ) {
                                    StandingsScreen(
                                        drivers = koinViewModel(), constructors = koinViewModel(),
                                        onAbout = { nav.navigate(AboutRoute) },
                                    )
                                }
                                composable<ResultsRoute>(
                                    enterTransition = { pushEnter() },
                                    popExitTransition = { popExit() },
                                ) { entry ->
                                    val route = entry.toRoute<ResultsRoute>()
                                    RaceResultsScreen(koinViewModel(parameters = { parametersOf(route.season, route.round) }))
                                }
                                composable<AboutRoute>(
                                    enterTransition = { slideInVertically(tween(Motion.Emphasized, easing = Motion.Decelerate)) { it / 6 } + fadeIn(tween(Motion.Standard)) },
                                    popExitTransition = { slideOutVertically(tween(Motion.Standard)) { it / 6 } + fadeOut(tween(Motion.Standard)) },
                                ) { AboutScreen() }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** iOS slides the whole screen across; Android moves it a shorter distance with a fade. */
private fun slideDistance(width: Int) = if (currentPlatform == UiPlatform.Ios) width else width / 5

private fun AnimatedContentTransitionScope<NavBackStackEntry>.pushEnter(): EnterTransition =
    slideInHorizontally(tween(Motion.Emphasized, easing = Motion.Decelerate)) { slideDistance(it) } + fadeIn(tween(Motion.Standard))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.popExit(): ExitTransition =
    slideOutHorizontally(tween(Motion.Standard, easing = Motion.Accelerate)) { slideDistance(it) } + fadeOut(tween(Motion.Standard))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.popEnter(): EnterTransition =
    if (currentPlatform == UiPlatform.Ios) slideInHorizontally(tween(Motion.Emphasized, easing = Motion.Decelerate)) { -it / 4 } + fadeIn(tween(Motion.Standard))
    else fadeIn(tween(Motion.Standard))

/** Parallax-style exit of the screen underneath a pushed detail screen; plain fade for sibling tabs. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.pushExit(vararg detailRoutes: String): ExitTransition {
    val target = targetState.destination.route.orEmpty()
    val toDetail = detailRoutes.any { target.contains(it) }
    return if (toDetail && currentPlatform == UiPlatform.Ios) {
        slideOutHorizontally(tween(Motion.Emphasized, easing = Motion.Decelerate)) { -it / 4 } + fadeOut(tween(Motion.Standard))
    } else {
        fadeOut(tween(Motion.Quick))
    }
}

/** Back affordance for pushed screens. Chevron on iOS, same glyph in a circular button on Android. */
@Composable
private fun DetailTopBar(onBack: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = Spacing.md, vertical = Spacing.xs), contentAlignment = Alignment.CenterStart) {
        IconAction(GridlineIcons.Back, "Back", onBack)
    }
}

private fun NavController.navigateTopLevel(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
