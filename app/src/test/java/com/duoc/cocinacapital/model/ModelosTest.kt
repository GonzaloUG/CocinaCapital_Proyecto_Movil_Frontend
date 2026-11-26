package com.duoc.cocinacapital.model

import com.duoc.cocinacapital.data.remote.dto.CompraDto
import com.duoc.cocinacapital.data.remote.dto.CuponDto
import com.duoc.cocinacapital.data.remote.dto.LocalDto
import com.duoc.cocinacapital.data.remote.dto.LocalRequest
import com.duoc.cocinacapital.data.remote.dto.UsuarioDto
import com.duoc.cocinacapital.testutil.Datos
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ModelosTest : StringSpec({

    "un cupón vence 1 hora después de creado" {
        val c = Datos.cupon(creadoEn = 0)
        c.venceEn shouldBe Cupon.DURACION_MS
        c.vigente(Cupon.DURACION_MS - 1) shouldBe true
        c.vigente(Cupon.DURACION_MS) shouldBe false
    }

    "un cupón canjeado ya no está vigente" {
        Datos.cupon(creadoEn = 0, canjeado = true).vigente(1) shouldBe false
    }

    "los errores de formularios detectan si hay algún mensaje" {
        RegistroErrores().hayErrores() shouldBe false
        RegistroErrores(correo = "Campo obligatorio").hayErrores() shouldBe true
        LocalFormErrores().hayErrores() shouldBe false
        LocalFormErrores(latitud = "Campo obligatorio").hayErrores() shouldBe true
    }

    "el formulario de local sabe si es edición" {
        LocalFormUiState().esEdicion shouldBe false
        LocalFormUiState(id = 3).esEdicion shouldBe true
    }

    "los DTO se convierten a modelo y toleran campos nulos" {
        UsuarioDto(5, "Ana", "ana@correo.cl", "Concón").toModel() shouldBe
                Usuario(5, "Ana", "ana@correo.cl", "Concón")
        UsuarioDto(null, null, null, null).toModel() shouldBe Usuario(0, "", "", "")

        LocalDto(null, null, null, null, null, null, null).toModel().latitud shouldBe 0.0
        LocalDto(1, "Café Turri", "Valparaíso", "Chilena", "Postre gratis", -33.0429, -71.6276)
            .toModel() shouldBe Datos.localValpo

        CompraDto(1, 1, 2, 7980, 99).toModel() shouldBe Compra(1, 2, 7980, 99)
        CompraDto(null, null, null, null, null).toModel() shouldBe Compra(0, 0, 0, 0)

        CuponDto(10, "ABC234", 1, 1, "Café Turri", "Postre gratis", Datos.AHORA, false)
            .toModel() shouldBe Datos.cupon()
        CuponDto(null, null, null, null, null, null, null, null).toModel().canjeado shouldBe false
    }

    "LocalRequest copia los datos del local" {
        LocalRequest.desde(Datos.localValpo) shouldBe
                LocalRequest("Café Turri", "Valparaíso", "Chilena", "Postre gratis", -33.0429, -71.6276)
    }
})
