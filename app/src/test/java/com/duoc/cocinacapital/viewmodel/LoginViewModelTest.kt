package com.duoc.cocinacapital.viewmodel

import com.duoc.cocinacapital.repository.Resultado
import com.duoc.cocinacapital.repository.UsuarioRepository
import com.duoc.cocinacapital.testutil.Datos
import com.duoc.cocinacapital.testutil.FakeSesionStore
import com.duoc.cocinacapital.testutil.usarMainDePrueba
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class LoginViewModelTest : StringSpec({
    usarMainDePrueba()

    "con campos vacíos muestra errores y no llama al servidor" {
        val repo = mockk<UsuarioRepository>()
        val vm = LoginViewModel(repo, FakeSesionStore())
        var exito = false

        vm.iniciarSesion { exito = true }

        vm.estado.value.errores.correo shouldBe "Campo obligatorio"
        vm.estado.value.errores.clave shouldBe "Campo obligatorio"
        exito shouldBe false
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    "login correcto guarda la sesión y avisa a la pantalla" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.login("oscar@correo.cl", "clave123") } returns Resultado.exito(Datos.usuario)
        val sesion = FakeSesionStore()
        val vm = LoginViewModel(repo, sesion)
        var exito = false

        vm.onCorreoChange(" OSCAR@correo.cl ")
        vm.onClaveChange("clave123")
        vm.iniciarSesion { exito = true }

        exito shouldBe true
        sesion.flujo.value shouldBe 1L
        vm.estado.value.correo shouldBe "" // el formulario queda limpio
    }

    "login incorrecto muestra el mensaje del servidor" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.login(any(), any()) } returns Resultado.fallo("Correo o contraseña incorrectos")
        val vm = LoginViewModel(repo, FakeSesionStore())

        vm.onCorreoChange("oscar@correo.cl")
        vm.onClaveChange("mala123")
        vm.iniciarSesion { }

        vm.estado.value.cargando shouldBe false
        vm.estado.value.errorGeneral shouldBe "Correo o contraseña incorrectos"

        // Al volver a escribir se limpia el error
        vm.onClaveChange("otra123")
        vm.estado.value.errorGeneral.shouldBeNull()
    }
})
