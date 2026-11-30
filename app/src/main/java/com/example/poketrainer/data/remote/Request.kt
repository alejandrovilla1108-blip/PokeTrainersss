package com.example.poketrainer.data.remote

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String,
    @SerializedName("device_name") val deviceName: String = "android",
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
    val region: String = "Kanto",
    @SerializedName("device_name") val deviceName: String = "android"
)

data class UpdateTrainerRequest(
    val name: String? = null,
    val email: String? = null,
    val region: String? = null
)

data class UpdatePokemonRequest(
    val name: String? = null,
    val type: String? = null,
    val level: Int? = null
)

data class StorePokemonRequest(
    val nombre: String,
    val tipo: String,
    val nivel: Int = 1,
)