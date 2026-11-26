package com.duoc.cocinacapital.model

// Usuario que devuelve usuarios-service (la clave nunca viaja de vuelta a la app)
data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val comuna: String
)
