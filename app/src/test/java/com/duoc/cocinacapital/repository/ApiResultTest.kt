package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.testutil.respuestaError
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import retrofit2.Response
import java.io.IOException

class ApiResultTest : StringSpec({

    "respuesta exitosa con cuerpo devuelve Exito" {
        llamarApi { Response.success("hola") } shouldBe Resultado.Exito("hola")
    }

    "respuesta exitosa sin cuerpo devuelve Fallo" {
        val r = llamarApi<String> { Response.success(null) }
        r.shouldBeInstanceOf<Resultado.Fallo>().error.message shouldBe "Respuesta vacía del servidor"
    }

    "error HTTP usa el mensaje que manda el microservicio" {
        val r = llamarApi<String> { respuestaError(409, """{"mensaje":"Ya existe una cuenta con ese correo"}""") }
        (r as Resultado.Fallo).error.message shouldBe "Ya existe una cuenta con ese correo"
    }

    "error HTTP sin JSON usa el código" {
        val r = llamarApi<String> { respuestaError(500, "<html>caído</html>") }
        (r as Resultado.Fallo).error.message shouldBe "Error del servidor (500)"
    }

    "sin conexión devuelve un mensaje claro" {
        val r = llamarApi<String> { throw IOException("timeout") }
        (r as Resultado.Fallo).error.message shouldBe MENSAJE_SIN_CONEXION
    }

    "otra excepción se informa como error inesperado" {
        val r = llamarApi<String> { throw IllegalStateException("raro") }
        (r as Resultado.Fallo).error.message shouldContain "raro"
    }

    "llamarApiSinCuerpo: 204 es éxito y un 404 es fallo" {
        llamarApiSinCuerpo { Response.success(Unit) } shouldBe Resultado.Exito(Unit)
        val r = llamarApiSinCuerpo { respuestaError(404, """{"mensaje":"Local no encontrado"}""") }
        (r as Resultado.Fallo).error.message shouldBe "Local no encontrado"
    }

    "Resultado: map, onSuccess y onFailure" {
        var visto = ""
        Resultado.exito(2).map { it * 10 }.onSuccess { visto = "ok $it" }.onFailure { visto = "mal" }
        visto shouldBe "ok 20"

        Resultado.fallo("sin saldo").map { "nunca" }.onSuccess { visto = "mal" }.onFailure { visto = it.message!! }
        visto shouldBe "sin saldo"
    }
})
