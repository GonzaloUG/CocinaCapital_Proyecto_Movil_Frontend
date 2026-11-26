package com.duoc.cocinacapital.viewmodel

import com.duoc.cocinacapital.repository.Resultado
import com.duoc.cocinacapital.repository.UsuarioRepository
import com.duoc.cocinacapital.testutil.Datos
import com.duoc.cocinacapital.testutil.usarMainDePrueba
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class RegistroViewModelTest : StringSpec({
    usarMainDePrueba()

    fun RegistroViewModel.llenarValido() {
        onNombreChange(" Oscar Torres ")
        onCorreoChange("OSCAR@correo.cl")
        onClaveChange("clave123")
        onConfirmarClaveChange("clave123")
        onComunaChange("Valparaíso")
        onMayorDeEdadChange(true)
    }

    "formulario vacío marca todos los errores" {
        val repo = mockk<UsuarioRepository>()
        val vm = RegistroViewModel(repo)

        vm.registrar { }

        vm.estado.value.errores.hayErrores() shouldBe true
        vm.estado.value.errores.mayorDeEdad shouldBe "Debes ser mayor de 18 años"
        coVerify(exactly = 0) { repo.registrar(any(), any(), any(), any()) }
    }

    "registro válido envía nombre limpio y correo en minúsculas" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.registrar(any(), any(), any(), any()) } returns Resultado.exito(Datos.usuario)
        val vm = RegistroViewModel(repo)
        var exito = false

        vm.llenarValido()
        vm.registrar { exito = true }

        exito shouldBe true
        vm.estado.value.cargando shouldBe false
        coVerify { repo.registrar("Oscar Torres", "oscar@correo.cl", "clave123", "Valparaíso") }
    }

    "correo repetido muestra el error del servidor y se limpia al editar" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.registrar(any(), any(), any(), any()) } returns
                Resultado.fallo("Ya existe una cuenta con ese correo")
        val vm = RegistroViewModel(repo)

        vm.llenarValido()
        vm.registrar { }
        vm.estado.value.errorGeneral shouldBe "Ya existe una cuenta con ese correo"

        vm.onCorreoChange("otro@correo.cl")
        vm.estado.value.errorGeneral.shouldBeNull()
        vm.onNombreChange("Oscar")
        vm.estado.value.errores.nombre.shouldBeNull()
    }
})
