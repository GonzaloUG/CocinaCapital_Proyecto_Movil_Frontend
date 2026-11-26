package com.duoc.cocinacapital.util

import com.duoc.cocinacapital.model.Coordenadas
import com.duoc.cocinacapital.testutil.Datos
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

class DistanciaTest : StringSpec({

    // Plaza Sotomayor, Valparaíso
    val valparaiso = Coordenadas(-33.0393, -71.6286)

    "la distancia a uno mismo es 0" {
        Distancia.km(valparaiso, valparaiso.latitud, valparaiso.longitud).toDouble() shouldBe (0.0 plusOrMinus 0.001)
    }

    "Valparaíso a Villa Alemana son cerca de 24 km" {
        val km = Distancia.km(valparaiso, Datos.localVilla.latitud, Datos.localVilla.longitud)
        km.toDouble() shouldBe (23.9 plusOrMinus 1.0)
    }

    "sin ubicación mantiene el orden y no calcula distancias" {
        val items = Distancia.ordenarPorCercania(listOf(Datos.localVilla, Datos.localValpo), null)
        items.map { it.local.id } shouldBe listOf(6, 1)
        items.first().distanciaKm.shouldBeNull()
    }

    "con ubicación ordena del más cercano al más lejano" {
        val items = Distancia.ordenarPorCercania(listOf(Datos.localVilla, Datos.localValpo), valparaiso)
        items.map { it.local.id } shouldBe listOf(1, 6)
    }
})
