package com.duoc.cocinacapital.viewmodel

import com.duoc.cocinacapital.model.Local
import com.duoc.cocinacapital.repository.LocalRepository
import com.duoc.cocinacapital.repository.Resultado
import com.duoc.cocinacapital.testutil.Datos
import com.duoc.cocinacapital.testutil.usarMainDePrueba
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class LocalFormViewModelTest : StringSpec({
    usarMainDePrueba()

    fun LocalFormViewModel.llenar() {
        onNombreChange("Café Turri")
        onComunaChange("Valparaíso")
        onTipoCocinaChange("Chilena")
        onBeneficioChange("Postre gratis")
        onLatitudChange("-33,0429") // con coma también vale
        onLongitudChange("-71.6276")
    }

    "formulario vacío no se envía" {
        val repo = mockk<LocalRepository>()
        val vm = LocalFormViewModel(repo)

        vm.guardar { }

        vm.estado.value.errores.hayErrores() shouldBe true
        vm.estado.value.errores.latitud shouldBe "Campo obligatorio"
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    "local nuevo se crea con POST" {
        val repo = mockk<LocalRepository>()
        coEvery { repo.crear(any()) } returns Resultado.exito(Datos.localValpo)
        val vm = LocalFormViewModel(repo)
        var guardado = false

        vm.cargar(null)
        vm.llenar()
        vm.guardar { guardado = true }

        guardado shouldBe true
        coVerify { repo.crear(Datos.localValpo.copy(id = 0)) }
    }

    "al editar precarga los datos y usa PUT" {
        val repo = mockk<LocalRepository>()
        val editado = Datos.localValpo.copy(beneficio = "2x1 en café")
        coEvery { repo.actualizar(any()) } returns Resultado.exito(editado)
        val vm = LocalFormViewModel(repo)

        vm.cargar(Datos.localValpo)
        vm.estado.value.esEdicion shouldBe true
        vm.estado.value.latitud shouldBe "-33.0429"

        vm.onBeneficioChange("2x1 en café")
        vm.guardar { }

        coVerify { repo.actualizar(editado) }
        vm.estado.value.guardando shouldBe false
    }

    "si el servidor falla se muestra el error general" {
        val repo = mockk<LocalRepository>()
        coEvery { repo.crear(any<Local>()) } returns Resultado.fallo("No se pudo conectar con el servidor")
        val vm = LocalFormViewModel(repo)

        vm.llenar()
        vm.guardar { }

        vm.estado.value.errorGeneral shouldBe "No se pudo conectar con el servidor"
        vm.estado.value.errores.nombre.shouldBeNull()
    }
})
