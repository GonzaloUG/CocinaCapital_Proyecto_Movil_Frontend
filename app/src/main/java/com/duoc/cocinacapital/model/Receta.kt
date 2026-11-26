package com.duoc.cocinacapital.model

// Receta obtenida desde la API externa TheMealDB
data class Receta(
    val id: String,
    val nombre: String,
    val categoria: String,
    val area: String,
    val instrucciones: String,
    val imagenUrl: String,
    val ingredientes: List<String>
)
