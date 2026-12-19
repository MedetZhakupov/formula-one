package app.gridline.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import app.gridline.shared.domain.UserPreferences
import org.koin.compose.koinInject
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.gridline.ui.calendar.CalendarScreen
import app.gridline.ui.results.RaceResultsScreen
import app.gridline.ui.standings.StandingsScreen
import app.gridline.ui.theme.GridlineTheme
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
    GridlineTheme {
        val nav = rememberNavController()
        val backStack by nav.currentBackStackEntryAsState()
        val destination = backStack?.destination
        val onCalendar = destination?.hasRoute<CalendarRoute>() == true
        val onStandings = destination?.hasRoute<StandingsRoute>() == true
        val onResults = destination?.hasRoute<ResultsRoute>() == true
        var showAbout by remember { mutableStateOf(false) }
        if (showAbout) AboutDialog(onDismiss = { showAbout = false })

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
                    actions = { TextButton(onClick = { showAbout = true }) { Text("About") } },
                    navigationIcon = {
                        if (onResults) {
                            TextButton(onClick = { nav.popBackStack() }) { Text("‹ Back") }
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

@Composable
private fun AboutDialog(onDismiss: () -> Unit, prefs: UserPreferences = koinInject()) {
    val spoilerSafe by prefs.spoilerSafe.collectAsState()
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        title = { Text("About & settings") },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Spoiler-safe mode", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Hide race results and standings until you tap to reveal them.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(checked = spoilerSafe, onCheckedChange = prefs::setSpoilerSafe)
            }
            Text(
                "Gridline is an unofficial, free and ad-free fan app. It is not associated with " +
                    "Formula 1, the FIA, Formula One Management or any team.\n\n" +
                    "Race data comes from Jolpica-F1 (jolpi.ca) and is licensed under CC BY-NC-SA 4.0. " +
                    "It is provided as is, without any guarantee of accuracy or availability.",
                style = MaterialTheme.typography.bodySmall,
            )
          }
        },
    )
}
