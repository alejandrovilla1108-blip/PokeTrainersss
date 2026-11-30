package com.example.poketrainer.data

import com.example.poketrainer.data.repository.ApiResult
import com.example.poketrainer.data.repository.safeApiCall
import java.io.IOException
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ApiResultTest {

    @Test
    fun sinConexion_devuelveErrorSinCodigoHttp() = runBlocking {
        // Simula una petición que falla antes de recibir respuesta HTTP.
        val resultado = safeApiCall<Unit> {
            throw IOException("Sin conexión de prueba")
        }

        assertTrue(resultado is ApiResult.Error)
        val error = resultado as ApiResult.Error

        assertNull(error.code)
        assertTrue(error.message.contains("Sin conexión", ignoreCase = true))
    }

    @Test
    fun correoDuplicado_devuelve422YErrorEnEmail() = runBlocking {
        // Simula el JSON que devuelve la API al registrar un correo repetido.
        val json = """
            {
                "message": "Error de validación",
                "errors": {
                    "email": ["Este correo ya está registrado."]
                }
            }
        """.trimIndent()

        val cuerpo = json.toResponseBody("application/json".toMediaType())
        val respuesta = Response.error<Unit>(422, cuerpo)

        val resultado = safeApiCall<Unit> {
            throw HttpException(respuesta)
        }

        assertTrue(resultado is ApiResult.Error)
        val error = resultado as ApiResult.Error

        assertEquals(422, error.code)
        assertEquals(
            "Este correo ya está registrado.",
            error.fieldErrors["email"]?.firstOrNull()
        )
    }
}