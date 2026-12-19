package app.formulaone.ui

import androidx.compose.ui.window.ComposeUIViewController
import app.formulaone.ui.di.initKoin
import platform.UIKit.UIViewController

/** Entry point called from Swift (`MainViewControllerKt.MainViewController()`). */
fun MainViewController(): UIViewController {
    initKoin()
    return ComposeUIViewController { App() }
}
