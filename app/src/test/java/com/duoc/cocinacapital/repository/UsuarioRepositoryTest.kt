package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.data.remote.UsuarioApi
import com.duoc.cocinacapital.data.remote.dto.ActualizarUsuarioRequest
import com.duoc.cocinacapital.data.remote.dto.LoginRequest
import com.duoc.cocinacapital.data.remote.dto.RegistroRequest
import com.duoc.cocinacapital.data.remote.dto.UsuarioDto
import com.duoc.cocinacapital.testutil.Datos
import com.duoc.cocinacapital.testutil.respuestaError
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import retrofit2.Response

class UsuarioRepositoryTest : StringSpec({

    val dto = UsuarioDto(1, "Oscar Torres", "oscar@correo.cl", "Valparaíso")

    "registrar envía los datos y devuelve el usuario creado" {
        val api = mockk<UsuarioApi>()
        coEvery { api.registrar(any()) } returns Response.success(dto)

        UsuarioRepositoryImpl(api).registrar("Oscar Torres", "oscar@correo.cl", "clave123", "Valparaíso") shouldBe
                Resultado.Exito(Datos.usuario)
        coVerify { api.registrar(RegistroRequest("Oscar Torres", "oscar@correo.cl", "clave123", "Valparaíso")) }
    }

    "login correcto devuelve el usuario y uno incorrecto el mensaje del servidor" {
        val api = mockk<UsuarioApi>()
        coEvery { api.login(LoginRequest("oscar@correo.cl", "clave123")) } returns Response.success(dto)
        coEvery { api.login(LoginRequest("oscar@correo.cl", "mala")) } returns
                respuestaError(401, """{"mensaje":"Correo o contraseña incorrectos"}""")
        val repo = UsuarioRepositoryImpl(api)

        repo.login("oscar@correo.cl", "clave123") shouldBe Resultado.Exito(Datos.usuario)
        (repo.login("oscar@correo.cl", "mala") as Resultado.Fallo).error.message shouldBe
                "Correo o contraseña incorrectos"
    }

    "obtener, actualizar y eliminar llaman al endpoint correcto" {
        val api = mockk<UsuarioApi>()
        coEvery { api.obtener(1) } returns Response.success(dto)
        coEvery { api.actualizar(1, any()) } returns Response.success(dto.copy(comuna = "Concón"))
        coEvery { api.eliminar(1) } returns Response.success(Unit)
        val repo = UsuarioRepositoryImpl(api)

        repo.obtener(1) shouldBe Resultado.Exito(Datos.usuario)
        repo.actualizar(1, "Oscar Torres", "Concón") shouldBe Resultado.Exito(Datos.usuario.copy(comuna = "Concón"))
        repo.eliminar(1) shouldBe Resultado.Exito(Unit)
        coVerify { api.actualizar(1, ActualizarUsuarioRequest("Oscar Torres", "Concón")) }
    }
})
