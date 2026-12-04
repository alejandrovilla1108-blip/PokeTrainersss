package com.example.poketrainer.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.poketrainer.PokeTrainerApp

// Atajo para que cada ViewModel pueda pedir sus repositorios
val CreationExtras.appContainer: AppContainer
    get() = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp).container
