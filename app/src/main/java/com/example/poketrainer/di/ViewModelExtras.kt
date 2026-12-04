package com.example.poketrainer.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.poketrainer.PokeTrainerApp

/** Acceso al AppContainer desde las factories de los ViewModel. */
val CreationExtras.appContainer: AppContainer
    get() = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp).container
