package app.gridline.ui

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import app.gridline.ui.di.initKoin

/** Desktop host used for fast UI iteration; the shipping targets are Android and iOS. */
fun main() {
    initKoin()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Gridline",
            state = WindowState(size = DpSize(420.dp, 860.dp)),
        ) { App() }
    }
}
