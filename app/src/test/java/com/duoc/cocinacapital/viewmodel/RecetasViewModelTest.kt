package com.duoc.cocinacapital.viewmodel

import com.duoc.cocinacapital.model.Receta
import com.duoc.cocinacapital.repository.RecetaRepository
import com.duoc.cocinacapital.repository.Resultado
import com.duoc.cocinacapital.testutil.usarMainDePrueba
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class RecetasViewModelTest : StringSpec({
    usarMainDePrueba()

    val receta = Receta("1", "Pastel de choclo", "Beef", "Chilean", "Hornear", "https://img", listOf("choclo"))

    "al abrir carga una receta al azar" {
        val repo = mockk<RecetaRepository>()
        coEvery { repo.aleatoria() } returns Resultado.exito(receta)

        val vm = RecetasViewModel(repo)

        vm.estado.value.recetas shouldBe listOf(receta)
        vm.estado.value.cargando shouldBe false
    }

    "si la API no manda receta o falla, se muestra un error" {
        val repo = mockk<RecetaRepository>()
        coEvery { repo.aleatoria() } returnsMany listOf(
            Resultado.exito(null),
            Resultado.fallo("No se pudo conectar con el servidor")
        )

        val vm = RecetasViewModel(repo)
        vm.estado.value.error shouldBe "No llegó ninguna receta"

        vm.recetaAleatoria()
        vm.estado.value.error shouldBe "No se pudo conectar con el servidor"
    }

    "buscar sin texto pide escribir un plato" {
        val repo = mockk<RecetaRepository>()
        coEvery { repo.aleatoria() } returns Resultado.exito(receta)
        val vm = RecetasViewModel(repo)

        vm.onBusquedaChange("   ")
        vm.buscar()

        vm.estado.value.error shouldContain "Escribe el nombre"
        coVerify(exactly = 0) { repo.buscar(any()) }
    }

    "buscar muestra resultados, sin resultados o error" {
        val repo = mockk<RecetaRepository>()
        coEvery { repo.aleatoria() } returns Resultado.exito(receta)
        coEvery { repo.buscar("pastel") } returns Resultado.exito(listOf(receta))
        coEvery { repo.buscar("zzz") } returns Resultado.exito(emptyList())
        coEvery { repo.buscar("caido") } returns Resultado.fallo("Error del servidor (500)")
        val vm = RecetasViewModel(repo)

        vm.onBusquedaChange("pastel")
        vm.buscar()
        vm.estado.value.recetas shouldBe listOf(receta)
        vm.estado.value.error.shouldBeNull()

        vm.onBusquedaChange("zzz")
        vm.buscar()
        vm.estado.value.error shouldBe "Sin resultados para \"zzz\""

        vm.onBusquedaChange("caido")
        vm.buscar()
        vm.estado.value.error shouldBe "Error del servidor (500)"
    }
})
