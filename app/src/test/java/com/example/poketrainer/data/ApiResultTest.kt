package com.example.poketrainer.data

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

// Pruebas de la función que maneja los errores del servidor
class ApiResultTest {

    // Prueba: sin internet debe regresar un error sin código
    @Test
    fun sinConexion_devuelveErrorSinCodigoHttp() = runBlocking {
        val resultado = safeApiCall<Unit> {
            throw IOException("Sin conexión de prueba")
        }

        assertTrue(resultado is ApiResult.Error)
        val error = resultado as ApiResult.Error

        assertNull(error.code)
        assertTrue(error.message.contains("Sin conexión", ignoreCase = true))
    }

    // Prueba: un correo repetido debe regresar 422 con el error en el campo email
    @Test
    fun correoDuplicado_devuelve422YErrorEnEmail() = runBlocking {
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