package app.formulaone.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.formulaone.ui.calendar.CalendarScreen
import app.formulaone.ui.results.RaceResultsScreen
import app.formulaone.ui.standings.StandingsScreen
import app.formulaone.ui.theme.FormulaOneTheme
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

// Type-safe navigation routes.
@Serializable
data object CalendarRoute

@Serializable
data object StandingsRoute

@Serializable
data class ResultsRoute(val season: String, val round: Int, val title: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    FormulaOneTheme {
        val nav = rememberNavController()
        val backStack by nav.currentBackStackEntryAsState()
        val destination = backStack?.destination
        val onCalendar = destination?.hasRoute<CalendarRoute>() == true
        val onStandings = destination?.hasRoute<StandingsRoute>() == true
        val onResults = destination?.hasRoute<ResultsRoute>() == true

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            when {
                                onStandings -> "Standings"
                                onResults -> backStack?.toRoute<ResultsRoute>()?.title ?: "Results"
                                else -> "Calendar"
                            },
                        )
                    },
                    navigationIcon = {
                        if (onResults) {
                            androidx.compose.material3.TextButton(onClick = { nav.popBackStack() }) { Text("‹ Back") }
                        }
                    },
                )
            },
            bottomBar = {
                if (!onResults) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = onCalendar,
                            onClick = { nav.navigateTopLevel(CalendarRoute) },
                            icon = { Text("📅") },
                            label = { Text("Calendar") },
                        )
                        NavigationBarItem(
                            selected = onStandings,
                            onClick = { nav.navigateTopLevel(StandingsRoute) },
                            icon = { Text("🏆") },
                            label = { Text("Standings") },
                        )
                    }
                }
            },
        ) { padding ->
            NavHost(nav, startDestination = CalendarRoute, modifier = Modifier.padding(padding)) {
                composable<CalendarRoute> {
                    CalendarScreen(
                        viewModel = koinViewModel(),
                        onRaceClick = { nav.navigate(ResultsRoute(it.season, it.round, it.name)) },
                    )
                }
                composable<StandingsRoute> {
                    StandingsScreen(drivers = koinViewModel(), constructors = koinViewModel())
                }
                composable<ResultsRoute> { entry ->
                    val route = entry.toRoute<ResultsRoute>()
                    RaceResultsScreen(koinViewModel(parameters = { parametersOf(route.season, route.round) }))
                }
            }
        }
    }
}

private fun androidx.navigation.NavController.navigateTopLevel(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
