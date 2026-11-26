package com.duoc.cocinacapital.data.remote.dto

import com.duoc.cocinacapital.model.Compra
import com.duoc.cocinacapital.model.Cupon
import com.duoc.cocinacapital.model.Local
import com.duoc.cocinacapital.model.Usuario

// Objetos que viajan en JSON entre la app y los microservicios.
// Los campos de respuesta son nullables porque Gson no respeta los tipos no nulos de Kotlin.

// ---------- usuarios-service ----------
data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val comuna: String
)

data class LoginRequest(val correo: String, val clave: String)

data class ActualizarUsuarioRequest(val nombre: String, val comuna: String)

data class UsuarioDto(
    val id: Long?,
    val nombre: String?,
    val correo: String?,
    val comuna: String?
) {
    fun toModel() = Usuario(
        id = id ?: 0,
        nombre = nombre.orEmpty(),
        correo = correo.orEmpty(),
        comuna = comuna.orEmpty()
    )
}

// ---------- locales-service ----------
data class LocalDto(
    val id: Int?,
    val nombre: String?,
    val comuna: String?,
    val tipoCocina: String?,
    val beneficio: String?,
    val latitud: Double?,
    val longitud: Double?
) {
    fun toModel() = Local(
        id = id ?: 0,
        nombre = nombre.orEmpty(),
        comuna = comuna.orEmpty(),
        tipoCocina = tipoCocina.orEmpty(),
        beneficio = beneficio.orEmpty(),
        latitud = latitud ?: 0.0,
        longitud = longitud ?: 0.0
    )
}

data class LocalRequest(
    val nombre: String,
    val comuna: String,
    val tipoCocina: String,
    val beneficio: String,
    val latitud: Double,
    val longitud: Double
) {
    companion object {
        fun desde(local: Local) = LocalRequest(
            nombre = local.nombre,
            comuna = local.comuna,
            tipoCocina = local.tipoCocina,
            beneficio = local.beneficio,
            latitud = local.latitud,
            longitud = local.longitud
        )
    }
}

// ---------- tickets-service ----------
data class SaldoDto(val usuarioId: Long?, val saldo: Int?)

data class CompraRequest(val usuarioId: Long, val cantidad: Int)

data class CompraDto(
    val id: Long?,
    val usuarioId: Long?,
    val cantidad: Int?,
    val total: Int?,
    val fecha: Long?
) {
    fun toModel() = Compra(
        id = id ?: 0,
        cantidad = cantidad ?: 0,
        total = total ?: 0,
        fecha = fecha ?: 0
    )
}

data class CuponRequest(
    val usuarioId: Long,
    val localId: Int,
    val localNombre: String,
    val beneficio: String
)

data class CuponDto(
    val id: Long?,
    val codigo: String?,
    val usuarioId: Long?,
    val localId: Int?,
    val localNombre: String?,
    val beneficio: String?,
    val creadoEn: Long?,
    val canjeado: Boolean?
) {
    fun toModel() = Cupon(
        codigo = codigo.orEmpty(),
        localNombre = localNombre.orEmpty(),
        beneficio = beneficio.orEmpty(),
        creadoEn = creadoEn ?: 0,
        canjeado = canjeado ?: false,
        id = id ?: 0,
        localId = localId ?: 0
    )
}

// ---------- Errores: todos los microservicios responden {"mensaje": "..."} ----------
data class ErrorDto(val mensaje: String?)

// ---------- API externa TheMealDB ----------
// Cada receta llega como un objeto con claves strMeal, strIngredient1..20, etc.
data class MealsResponse(val meals: List<Map<String, String?>>?)
