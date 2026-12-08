package mx.gpcore.ikamoney

import android.app.Application
import mx.gpcore.ikamoney.core.di.AppContainer

/** Punto de arranque: crea una sola vez el contenedor con la API, la base local y los repositorios. */
class IkaMoneyApp : Application() {
    lateinit var contenedor: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        contenedor = AppContainer(this)
    }
}
