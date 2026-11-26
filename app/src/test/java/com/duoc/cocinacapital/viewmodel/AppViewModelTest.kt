package com.duoc.cocinacapital.viewmodel

import android.graphics.Bitmap
import com.duoc.cocinacapital.model.Compra
import com.duoc.cocinacapital.model.Coordenadas
import com.duoc.cocinacapital.model.Cupon
import com.duoc.cocinacapital.repository.LocalRepository
import com.duoc.cocinacapital.repository.Resultado
import com.duoc.cocinacapital.repository.TicketRepository
import com.duoc.cocinacapital.repository.UsuarioRepository
import com.duoc.cocinacapital.testutil.Datos
import com.duoc.cocinacapital.testutil.Datos.AHORA
import com.duoc.cocinacapital.testutil.FakeSesionStore
import com.duoc.cocinacapital.testutil.usarMainDePrueba
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

// Prepara mocks de los 3 repositorios con respuestas por defecto
private class Escenario(idSesion: Long? = 1L) {
    val usuarios = mockk<UsuarioRepository>()
    val locales = mockk<LocalRepository>()
    val tickets = mockk<TicketRepository>()
    val sesion = FakeSesionStore(idSesion)

    init {
        coEvery { usuarios.obtener(any()) } returns Resultado.exito(Datos.usuario)
        coEvery { locales.listar() } returns Resultado.exito(listOf(Datos.localVilla, Datos.localValpo))
        coEvery { tickets.saldo(any()) } returns Resultado.exito(2)
        coEvery { tickets.cupones(any()) } returns Resultado.exito(emptyList())
        coEvery { tickets.historial(any()) } returns Resultado.exito(emptyList())
    }

    fun crear() = AppViewModel(usuarios, locales, tickets, sesion) { AHORA }
}

class AppViewModelTest : StringSpec({
    usarMainDePrueba()

    // ---------- Sesión y carga inicial ----------
    "sin sesión guardada no carga datos del usuario" {
        val e = Escenario(idSesion = null)
        val vm = e.crear()

        vm.sesionActiva.value shouldBe false
        vm.usuario.value.shouldBeNull()
        coVerify(exactly = 0) { e.usuarios.obtener(any()) }
    }

    "con sesión carga usuario, locales, saldo, cupones y compras" {
        val e = Escenario()
        coEvery { e.tickets.cupones(1) } returns Resultado.exito(listOf(Datos.cupon()))
        coEvery { e.tickets.historial(1) } returns Resultado.exito(listOf(Compra(1, 2, 7980, AHORA)))

        val vm = e.crear()

        vm.sesionActiva.value shouldBe true
        vm.usuario.value shouldBe Datos.usuario
        vm.saldo.value shouldBe 2
        vm.cupones.value.size shouldBe 1
        vm.compras.value.size shouldBe 1
        vm.locales.value.size shouldBe 2
    }

    "si el usuario no se puede cargar se muestra un aviso de error" {
        val e = Escenario()
        coEvery { e.usuarios.obtener(1) } returns Resultado.fallo("Usuario no encontrado")

        val vm = e.crear()

        vm.aviso.value?.texto shouldBe "Usuario no encontrado"
        vm.aviso.value?.esError shouldBe true
    }

    "al iniciar sesión después (login) se cargan los datos" {
        val e = Escenario(idSesion = null)
        val vm = e.crear()

        e.sesion.guardar(1)

        vm.usuario.value shouldBe Datos.usuario
        vm.sesionActiva.value shouldBe false // solo indica si había sesión al abrir la app
    }

    // ---------- Locales ----------
    "con ubicación los locales se ordenan por cercanía" {
        val vm = Escenario().crear()
        vm.locales.value.first().local.id shouldBe 6 // orden que manda el servidor

        vm.onUbicacionObtenida(Coordenadas(-33.0393, -71.6286)) // Valparaíso

        vm.ubicacion.value.shouldNotBeNull()
        vm.locales.value.first().local.id shouldBe 1
        vm.locales.value.first().distanciaKm.shouldNotBeNull()
    }

    "error al listar locales queda en el estado y se puede reintentar" {
        val e = Escenario()
        coEvery { e.locales.listar() } returns Resultado.fallo("No se pudo conectar con el servidor")
        val vm = e.crear()

        vm.localesEstado.value.error shouldBe "No se pudo conectar con el servidor"
        vm.localesEstado.value.cargando shouldBe false

        coEvery { e.locales.listar() } returns Resultado.exito(listOf(Datos.localValpo))
        vm.cargarLocales()
        vm.localesEstado.value.error.shouldBeNull()
        vm.buscarLocal(1) shouldBe Datos.localValpo
        vm.buscarLocal(99).shouldBeNull()
    }

    "eliminarLocal lo saca de la lista; si falla muestra error" {
        val e = Escenario()
        coEvery { e.locales.eliminar(6) } returns Resultado.exito(Unit)
        coEvery { e.locales.eliminar(1) } returns Resultado.fallo("Local no encontrado")
        val vm = e.crear()
        var listo = false

        vm.eliminarLocal(6) { listo = true }
        listo shouldBe true
        vm.locales.value.map { it.local.id } shouldBe listOf(1)

        vm.eliminarLocal(1) { }
        vm.aviso.value?.texto shouldBe "Local no encontrado"
    }

    // ---------- Compra de tickets ----------
    "la cantidad solo acepta 2 dígitos y valida el rango" {
        val e = Escenario()
        val vm = e.crear()

        vm.onCantidadChange("1a5x9")
        vm.compra.value.cantidad shouldBe "15"
        vm.comprarTickets()
        vm.compra.value.error shouldBe "Puedes comprar entre 1 y 10 tickets"
        coVerify(exactly = 0) { e.tickets.comprar(any(), any()) }
    }

    "comprar tickets actualiza el saldo y el historial" {
        val e = Escenario()
        coEvery { e.tickets.comprar(1, 3) } returns Resultado.exito(5)
        val vm = e.crear()
        coEvery { e.tickets.historial(1) } returns Resultado.exito(listOf(Compra(1, 3, 11970, AHORA)))

        vm.onCantidadChange("3")
        vm.comprarTickets()

        vm.saldo.value shouldBe 5
        vm.compras.value.first().cantidad shouldBe 3
        vm.compra.value.cantidad shouldBe ""
        vm.aviso.value?.texto shouldBe "¡Compraste 3 ticket(s)!"
    }

    "si la compra falla se muestra el error" {
        val e = Escenario()
        coEvery { e.tickets.comprar(any(), any()) } returns Resultado.fallo("Error del servidor (500)")
        val vm = e.crear()

        vm.onCantidadChange("2")
        vm.comprarTickets()

        vm.saldo.value shouldBe 2
        vm.aviso.value?.esError shouldBe true
    }

    "sin sesión no se puede comprar" {
        val e = Escenario(idSesion = null)
        val vm = e.crear()

        vm.onCantidadChange("2")
        vm.comprarTickets()

        coVerify(exactly = 0) { e.tickets.comprar(any(), any()) }
    }

    // ---------- Canje de tickets y cupones ----------
    "canjear sin tickets avisa y no llama al servidor" {
        val e = Escenario()
        coEvery { e.tickets.saldo(1) } returns Resultado.exito(0)
        val vm = e.crear()

        vm.canjear(Datos.localValpo)

        vm.aviso.value?.texto shouldContain "No tienes tickets"
        coVerify(exactly = 0) { e.tickets.crearCupon(any(), any()) }
    }

    "canjear crea el cupón y descuenta un ticket" {
        val e = Escenario()
        coEvery { e.tickets.crearCupon(1, Datos.localValpo) } returns Resultado.exito(Datos.cupon())
        val vm = e.crear()

        vm.canjear(Datos.localValpo)

        vm.saldo.value shouldBe 1
        vm.cupones.value.first().codigo shouldBe "ABC234"
        vm.aviso.value?.texto shouldContain "ABC234"
    }

    "si el servidor rechaza el canje se muestra su mensaje" {
        val e = Escenario()
        coEvery { e.tickets.crearCupon(any(), any()) } returns Resultado.fallo("No tienes tickets. Compra en la pestaña Tickets.")
        val vm = e.crear()

        vm.canjear(Datos.localValpo)

        vm.saldo.value shouldBe 2
        vm.aviso.value?.esError shouldBe true
    }

    "validar cupón (comercio): vacío, válido y rechazado" {
        val e = Escenario()
        coEvery { e.tickets.cupones(1) } returns Resultado.exito(listOf(Datos.cupon()))
        coEvery { e.tickets.canjearCupon("ABC234") } returns Resultado.exito(Datos.cupon(canjeado = true))
        coEvery { e.tickets.canjearCupon("ZZZ999") } returns Resultado.fallo("El código ZZZ999 no existe")
        val vm = e.crear()

        vm.canjearCupon("  ")
        vm.aviso.value?.texto shouldBe "Escanea o escribe un código"

        vm.canjearCupon(" abc234 ")
        vm.cupones.value.first().canjeado shouldBe true
        vm.aviso.value?.texto shouldContain "Cupón válido"

        vm.canjearCupon("ZZZ999")
        vm.aviso.value?.texto shouldBe "El código ZZZ999 no existe"
    }

    "cuponesPorCanjear deja fuera los vencidos y los canjeados" {
        val e = Escenario()
        val vigente = Datos.cupon(codigo = "VIGE01", creadoEn = AHORA - 1000)
        val vencido = Datos.cupon(codigo = "VENC01", creadoEn = AHORA - Cupon.DURACION_MS - 1)
        val usado = Datos.cupon(codigo = "USAD01", creadoEn = AHORA, canjeado = true)
        coEvery { e.tickets.cupones(1) } returns Resultado.exito(listOf(vigente, vencido, usado))

        val vm = e.crear()

        vm.cuponesPorCanjear().map { it.codigo } shouldBe listOf("VIGE01")
    }

    // ---------- Perfil ----------
    "actualizarPerfil valida antes de enviar" {
        val e = Escenario()
        val vm = e.crear()

        vm.actualizarPerfil("Al", "Valparaíso") { } shouldBe "Debe tener al menos 3 caracteres"
        vm.actualizarPerfil("Oscar", "Santiago") { } shouldBe "Selecciona una comuna"
        coVerify(exactly = 0) { e.usuarios.actualizar(any(), any(), any()) }
    }

    "actualizarPerfil guarda los cambios o muestra el error" {
        val e = Escenario()
        val editado = Datos.usuario.copy(comuna = "Concón")
        coEvery { e.usuarios.actualizar(1, "Oscar Torres", "Concón") } returns Resultado.exito(editado)
        coEvery { e.usuarios.actualizar(1, "Oscar T", "Concón") } returns Resultado.fallo("Usuario no encontrado")
        val vm = e.crear()
        var listo = false

        vm.actualizarPerfil(" Oscar Torres ", "Concón") { listo = true }.shouldBeNull()
        listo shouldBe true
        vm.usuario.value shouldBe editado

        vm.actualizarPerfil("Oscar T", "Concón") { }
        vm.aviso.value?.texto shouldBe "Usuario no encontrado"
    }

    "sin sesión no se puede editar el perfil" {
        val vm = Escenario(idSesion = null).crear()

        vm.actualizarPerfil("Oscar", "Concón") { } shouldBe "No hay sesión activa"
    }

    "eliminarCuenta borra en ambos microservicios, cierra sesión y limpia datos" {
        val e = Escenario()
        coEvery { e.usuarios.eliminar(1) } returns Resultado.exito(Unit)
        coEvery { e.tickets.eliminarDatosUsuario(1) } returns Resultado.exito(Unit)
        val vm = e.crear()
        var listo = false

        vm.eliminarCuenta { listo = true }

        listo shouldBe true
        e.sesion.flujo.value.shouldBeNull()
        vm.usuario.value.shouldBeNull()
        vm.saldo.value shouldBe 0
        coVerify { e.tickets.eliminarDatosUsuario(1) }
    }

    "si eliminarCuenta falla la sesión sigue activa" {
        val e = Escenario()
        coEvery { e.usuarios.eliminar(1) } returns Resultado.fallo("Error del servidor (500)")
        val vm = e.crear()

        vm.eliminarCuenta { }

        e.sesion.flujo.value shouldBe 1L
        vm.aviso.value?.esError shouldBe true
    }

    // ---------- Recursos nativos, avisos y cierre de sesión ----------
    "foto, error manual y cerrar sesión" {
        val e = Escenario()
        val vm = e.crear()
        val foto = mockk<Bitmap>(relaxed = true)

        vm.onFotoTomada(null)
        vm.foto.value.shouldBeNull()
        vm.onFotoTomada(foto)
        vm.foto.value shouldBe foto

        vm.mostrarError("Permiso de cámara denegado")
        vm.aviso.value?.texto shouldBe "Permiso de cámara denegado"

        var listo = false
        vm.cerrarSesion { listo = true }
        listo shouldBe true
        vm.foto.value.shouldBeNull()
        vm.usuario.value.shouldBeNull()
    }
})
