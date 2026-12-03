package com.example.poketrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.poketrainer.ui.navigation.AppNavigation
import com.example.poketrainer.ui.theme.PokeTrainerTheme
import com.example.poketrainer.ui.screens.auth.LoginScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as PokeTrainerApp).container
        setContent { PokeTrainerTheme { AppNavigation(container) } }
    }
}

@Preview(showBackground = true)
@Composable
fun ver() {
    PokeTrainerTheme {
        LoginScreen(
            onLoginClick = { _, _ -> },
            onNavigateToRegister = {}
        )
    }
}