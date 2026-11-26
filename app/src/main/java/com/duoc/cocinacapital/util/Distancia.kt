package com.duoc.cocinacapital.util

import com.duoc.cocinacapital.model.Coordenadas
import com.duoc.cocinacapital.model.Local
import com.duoc.cocinacapital.model.LocalItem
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// Cálculo de distancias en Kotlin puro (fórmula de Haversine), testeable sin Android
object Distancia {

    private const val RADIO_TIERRA_KM = 6371.0

    fun km(desde: Coordenadas, hastaLat: Double, hastaLon: Double): Float {
        val dLat = Math.toRadians(hastaLat - desde.latitud)
        val dLon = Math.toRadians(hastaLon - desde.longitud)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(desde.latitud)) * cos(Math.toRadians(hastaLat)) *
                sin(dLon / 2).pow(2)
        return (2 * RADIO_TIERRA_KM * asin(sqrt(a))).toFloat()
    }

    // Sin ubicación: orden original. Con ubicación: del más cercano al más lejano.
    fun ordenarPorCercania(locales: List<Local>, ubicacion: Coordenadas?): List<LocalItem> {
        if (ubicacion == null) return locales.map { LocalItem(it) }
        return locales
            .map { LocalItem(it, km(ubicacion, it.latitud, it.longitud)) }
            .sortedBy { it.distanciaKm }
    }
}
