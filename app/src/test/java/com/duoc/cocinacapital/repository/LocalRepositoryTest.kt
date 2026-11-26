package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.data.remote.LocalApi
import com.duoc.cocinacapital.data.remote.dto.LocalDto
import com.duoc.cocinacapital.data.remote.dto.LocalRequest
import com.duoc.cocinacapital.testutil.Datos
import com.duoc.cocinacapital.testutil.respuestaError
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import retrofit2.Response

class LocalRepositoryTest : StringSpec({

    val dto = LocalDto(1, "Café Turri", "Valparaíso", "Chilena", "Postre gratis", -33.0429, -71.6276)

    "listar convierte cada DTO en Local" {
        val api = mockk<LocalApi>()
        coEvery { api.listar() } returns Response.success(listOf(dto))

        LocalRepositoryImpl(api).listar() shouldBe Resultado.Exito(listOf(Datos.localValpo))
    }

    "crear envía un LocalRequest (POST)" {
        val api = mockk<LocalApi>()
        coEvery { api.crear(any()) } returns Response.success(dto)

        LocalRepositoryImpl(api).crear(Datos.localValpo.copy(id = 0)) shouldBe Resultado.Exito(Datos.localValpo)
        coVerify { api.crear(LocalRequest.desde(Datos.localValpo)) }
    }

    "actualizar usa el id del local (PUT)" {
        val api = mockk<LocalApi>()
        coEvery { api.actualizar(1, any()) } returns Response.success(dto.copy(beneficio = "2x1"))

        LocalRepositoryImpl(api).actualizar(Datos.localValpo.copy(beneficio = "2x1")) shouldBe
                Resultado.Exito(Datos.localValpo.copy(beneficio = "2x1"))
    }

    "eliminar devuelve el error del servidor si el local no existe" {
        val api = mockk<LocalApi>()
        coEvery { api.eliminar(99) } returns respuestaError(404, """{"mensaje":"Local no encontrado"}""")

        (LocalRepositoryImpl(api).eliminar(99) as Resultado.Fallo).error.message shouldBe "Local no encontrado"
    }
})
