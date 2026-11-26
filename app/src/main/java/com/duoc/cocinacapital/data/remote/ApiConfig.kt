package com.duoc.cocinacapital.data.remote

// URLs base de cada servicio. Retrofit exige que terminen en "/".
object ApiConfig {

    // 10.0.2.2 es el "localhost" del PC visto desde el emulador de Android.
    // En un celular físico, cámbialo por la IP del PC en la red Wi-Fi (ej: http://192.168.1.20).
    private const val HOST = "http://10.0.2.2"

    const val USUARIOS_URL = "$HOST:8081/api/"
    const val LOCALES_URL = "$HOST:8082/api/"
    const val TICKETS_URL = "$HOST:8083/api/"

    // API externa (pública, sin clave): https://www.themealdb.com/api.php
    const val MEALDB_URL = "https://www.themealdb.com/api/json/v1/1/"
}
