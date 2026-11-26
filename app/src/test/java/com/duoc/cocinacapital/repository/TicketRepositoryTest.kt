package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.data.remote.TicketApi
import com.duoc.cocinacapital.data.remote.dto.CompraDto
import com.duoc.cocinacapital.data.remote.dto.CompraRequest
import com.duoc.cocinacapital.data.remote.dto.CuponDto
import com.duoc.cocinacapital.data.remote.dto.CuponRequest
import com.duoc.cocinacapital.data.remote.dto.SaldoDto
import com.duoc.cocinacapital.model.Compra
import com.duoc.cocinacapital.testutil.Datos
import com.duoc.cocinacapital.testutil.respuestaError
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import retrofit2.Response

class TicketRepositoryTest : StringSpec({

    val cuponDto = CuponDto(10, "ABC234", 1, 1, "Café Turri", "Postre gratis", Datos.AHORA, false)

    "saldo y comprar devuelven el número de tickets" {
        val api = mockk<TicketApi>()
        coEvery { api.saldo(1) } returns Response.success(SaldoDto(1, 2))
        coEvery { api.comprar(CompraRequest(1, 3)) } returns Response.success(SaldoDto(1, 5))
        val repo = TicketRepositoryImpl(api)

        repo.saldo(1) shouldBe Resultado.Exito(2)
        repo.comprar(1, 3) shouldBe Resultado.Exito(5)
    }

    "saldo nulo se interpreta como 0" {
        val api = mockk<TicketApi>()
        coEvery { api.saldo(1) } returns Response.success(SaldoDto(1, null))

        TicketRepositoryImpl(api).saldo(1) shouldBe Resultado.Exito(0)
    }

    "historial convierte las compras" {
        val api = mockk<TicketApi>()
        coEvery { api.historial(1) } returns Response.success(listOf(CompraDto(7, 1, 2, 7980, 5)))

        TicketRepositoryImpl(api).historial(1) shouldBe Resultado.Exito(listOf(Compra(7, 2, 7980, 5)))
    }

    "crearCupon envía usuario y local, y devuelve el cupón" {
        val api = mockk<TicketApi>()
        coEvery { api.crearCupon(any()) } returns Response.success(cuponDto)

        TicketRepositoryImpl(api).crearCupon(1, Datos.localValpo) shouldBe Resultado.Exito(Datos.cupon())
        coVerify { api.crearCupon(CuponRequest(1, 1, "Café Turri", "Postre gratis")) }
    }

    "crearCupon sin saldo devuelve el mensaje del servidor" {
        val api = mockk<TicketApi>()
        coEvery { api.crearCupon(any()) } returns
                respuestaError(409, """{"mensaje":"No tienes tickets. Compra en la pestaña Tickets."}""")

        (TicketRepositoryImpl(api).crearCupon(1, Datos.localValpo) as Resultado.Fallo).error.message shouldBe
                "No tienes tickets. Compra en la pestaña Tickets."
    }

    "cupones, canjearCupon y eliminarDatosUsuario" {
        val api = mockk<TicketApi>()
        coEvery { api.cupones(1) } returns Response.success(listOf(cuponDto))
        coEvery { api.canjearCupon("ABC234") } returns Response.success(cuponDto.copy(canjeado = true))
        coEvery { api.eliminarDatosUsuario(1) } returns Response.success(Unit)
        val repo = TicketRepositoryImpl(api)

        repo.cupones(1) shouldBe Resultado.Exito(listOf(Datos.cupon()))
        repo.canjearCupon("ABC234") shouldBe Resultado.Exito(Datos.cupon(canjeado = true))
        repo.eliminarDatosUsuario(1) shouldBe Resultado.Exito(Unit)
    }
})
