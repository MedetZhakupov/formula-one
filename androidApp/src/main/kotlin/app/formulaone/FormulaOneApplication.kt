package app.formulaone

import android.app.Application
import app.formulaone.ui.di.initKoin
import org.koin.android.ext.koin.androidContext

class FormulaOneApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@FormulaOneApplication) }
    }
}
