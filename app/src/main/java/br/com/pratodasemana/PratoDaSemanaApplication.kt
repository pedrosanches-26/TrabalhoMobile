package br.com.pratodasemana

import android.app.Application
import br.com.pratodasemana.di.AppContainer

/** Cria o container de dependências uma vez, junto com o processo do app. */
class PratoDaSemanaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
