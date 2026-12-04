package com.example.poketrainer

import android.app.Application
import com.example.poketrainer.di.AppContainer

// Clase que Android crea antes que cualquier pantalla
class PokeTrainerApp : Application() {
    // Aquí se guardan los repositorios para que toda la app los use
    lateinit var container: AppContainer
    private set

    // Al iniciar la app crea el contenedor una sola vez
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}