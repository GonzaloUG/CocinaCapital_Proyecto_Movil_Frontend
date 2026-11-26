package com.duoc.cocinacapital.util

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

class ValidadorTest : StringSpec({

    "validarNombre: obligatorio, mínimo 3 caracteres" {
        Validador.validarNombre("") shouldBe "Campo obligatorio"
        Validador.validarNombre(" Al ") shouldBe "Debe tener al menos 3 caracteres"
        Validador.validarNombre("Oscar").shouldBeNull()
    }

    "validarCorreo: formato nombre@dominio" {
        Validador.validarCorreo("") shouldBe "Campo obligatorio"
        Validador.validarCorreo("oscar@") shouldContain "Correo inválido"
        Validador.validarCorreo(" oscar@duocuc.cl ").shouldBeNull()
    }

    "validarClave: mínimo 6 caracteres y al menos un número" {
        Validador.validarClave("") shouldBe "Campo obligatorio"
        Validador.validarClave("ab1") shouldBe "Debe tener al menos 6 caracteres"
        Validador.validarClave("abcdefg") shouldBe "Debe incluir al menos un número"
        Validador.validarClave("clave123").shouldBeNull()
    }

    "validarConfirmacion: las claves deben coincidir" {
        Validador.validarConfirmacion("clave123", "") shouldBe "Campo obligatorio"
        Validador.validarConfirmacion("clave123", "clave124") shouldBe "Las contraseñas no coinciden"
        Validador.validarConfirmacion("clave123", "clave123").shouldBeNull()
    }

    "validarComuna y validarMayorDeEdad" {
        Validador.validarComuna("Santiago") shouldBe "Selecciona una comuna"
        Validador.validarComuna("Concón").shouldBeNull()
        Validador.validarMayorDeEdad(false) shouldBe "Debes ser mayor de 18 años"
        Validador.validarMayorDeEdad(true).shouldBeNull()
    }

    "validarCantidad: entre 1 y 10 tickets" {
        Validador.validarCantidad("") shouldBe "Campo obligatorio"
        Validador.validarCantidad("dos") shouldBe "Ingresa solo números"
        Validador.validarCantidad("11") shouldBe "Puedes comprar entre 1 y 10 tickets"
        Validador.validarCantidad("0") shouldBe "Puedes comprar entre 1 y 10 tickets"
        Validador.validarCantidad("10").shouldBeNull()
    }

    "validarTexto respeta mínimo y máximo" {
        Validador.validarTexto("  ") shouldBe "Campo obligatorio"
        Validador.validarTexto("ab") shouldBe "Debe tener al menos 3 caracteres"
        Validador.validarTexto("a".repeat(41), maximo = 40) shouldBe "No puede superar 40 caracteres"
        Validador.validarTexto("Chilena").shouldBeNull()
    }

    "validarLatitud y validarLongitud aceptan coma o punto y revisan el rango" {
        Validador.validarLatitud("") shouldBe "Campo obligatorio"
        Validador.validarLatitud("abc") shouldContain "Ingresa un número"
        Validador.validarLatitud("-91") shouldContain "Debe estar entre"
        Validador.validarLatitud("-33,0429").shouldBeNull()
        Validador.validarLongitud("181") shouldContain "Debe estar entre"
        Validador.validarLongitud("-71.6276").shouldBeNull()
    }
})
