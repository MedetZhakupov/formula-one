package app.gridline

import android.app.Application
import app.gridline.ui.di.initKoin
import org.koin.android.ext.koin.androidContext

class GridlineApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@GridlineApplication) }
    }
}
