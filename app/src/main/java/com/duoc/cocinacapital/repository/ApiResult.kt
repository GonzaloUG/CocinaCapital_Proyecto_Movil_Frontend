package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.data.remote.dto.ErrorDto
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

// Error con un mensaje listo para mostrar en pantalla
class ApiError(mensaje: String) : Exception(mensaje)

// Resultado de una llamada: Exito con los datos o Fallo con el error.
// (Se usa en vez de kotlin.Result porque MockK simula mejor una clase normal.)
sealed class Resultado<out T> {
    data class Exito<out T>(val datos: T) : Resultado<T>()
    data class Fallo(val error: ApiError) : Resultado<Nothing>()

    inline fun <R> map(transformar: (T) -> R): Resultado<R> = when (this) {
        is Exito -> Exito(transformar(datos))
        is Fallo -> this
    }

    inline fun onSuccess(accion: (T) -> Unit): Resultado<T> {
        if (this is Exito) accion(datos)
        return this
    }

    inline fun onFailure(accion: (ApiError) -> Unit): Resultado<T> {
        if (this is Fallo) accion(error)
        return this
    }

    companion object {
        fun <T> exito(datos: T): Resultado<T> = Exito(datos)
        fun fallo(mensaje: String): Resultado<Nothing> = Fallo(ApiError(mensaje))
    }
}

const val MENSAJE_SIN_CONEXION =
    "No se pudo conectar con el servidor. Revisa que los microservicios estén encendidos."

// Ejecuta una llamada Retrofit y la convierte en Resultado:
// éxito con el cuerpo, o fallo con el mensaje que mandó el microservicio.
suspend fun <T> llamarApi(llamada: suspend () -> Response<T>): Resultado<T> =
    ejecutar(llamada) { cuerpo ->
        if (cuerpo != null) Resultado.exito(cuerpo)
        else Resultado.fallo("Respuesta vacía del servidor")
    }

// Para endpoints que no devuelven cuerpo (DELETE -> 204 No Content)
suspend fun llamarApiSinCuerpo(llamada: suspend () -> Response<Unit>): Resultado<Unit> =
    ejecutar(llamada) { Resultado.exito(Unit) }

private suspend fun <T, R> ejecutar(
    llamada: suspend () -> Response<T>,
    alExito: (T?) -> Resultado<R>
): Resultado<R> = try {
    val respuesta = llamada()
    if (respuesta.isSuccessful) alExito(respuesta.body())
    else Resultado.fallo(mensajeDeError(respuesta))
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    Resultado.fallo(MENSAJE_SIN_CONEXION)
} catch (e: Exception) {
    Resultado.fallo("Error inesperado: ${e.message}")
}

private val gson = Gson()

// Lee {"mensaje": "..."} del cuerpo de error; si no viene, usa el código HTTP
internal fun mensajeDeError(respuesta: Response<*>): String {
    val texto = try {
        respuesta.errorBody()?.string()
    } catch (e: IOException) {
        null
    }
    val mensaje = try {
        texto?.let { gson.fromJson(it, ErrorDto::class.java)?.mensaje }
    } catch (e: Exception) {
        null
    }
    return mensaje ?: "Error del servidor (${respuesta.code()})"
}
