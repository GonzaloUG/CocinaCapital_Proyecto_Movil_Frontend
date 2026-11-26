package com.duoc.cocinacapital.model

// ---------- Formulario de registro ----------
data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmarClave: String = "",
    val comuna: String = "",
    val esMayorDeEdad: Boolean = false,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val errores: RegistroErrores = RegistroErrores()
)

data class RegistroErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val clave: String? = null,
    val confirmarClave: String? = null,
    val comuna: String? = null,
    val mayorDeEdad: String? = null
) {
    fun hayErrores(): Boolean =
        listOfNotNull(nombre, correo, clave, confirmarClave, comuna, mayorDeEdad).isNotEmpty()
}

// ---------- Formulario de inicio de sesión ----------
data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val errores: LoginErrores = LoginErrores()
)

data class LoginErrores(
    val correo: String? = null,
    val clave: String? = null
)

// ---------- Formulario de compra de tickets ----------
data class CompraUiState(
    val cantidad: String = "",
    val error: String? = null
)

// ---------- Lista de locales (viene de locales-service) ----------
data class LocalesUiState(
    val cargando: Boolean = false,
    val locales: List<Local> = emptyList(),
    val error: String? = null
)

// ---------- Formulario para crear o editar un local ----------
data class LocalFormUiState(
    val id: Int? = null, // null = local nuevo
    val nombre: String = "",
    val comuna: String = "",
    val tipoCocina: String = "",
    val beneficio: String = "",
    val latitud: String = "",
    val longitud: String = "",
    val guardando: Boolean = false,
    val errorGeneral: String? = null,
    val errores: LocalFormErrores = LocalFormErrores()
) {
    val esEdicion: Boolean get() = id != null
}

data class LocalFormErrores(
    val nombre: String? = null,
    val comuna: String? = null,
    val tipoCocina: String? = null,
    val beneficio: String? = null,
    val latitud: String? = null,
    val longitud: String? = null
) {
    fun hayErrores(): Boolean =
        listOfNotNull(nombre, comuna, tipoCocina, beneficio, latitud, longitud).isNotEmpty()
}

// ---------- Recetas (API externa TheMealDB) ----------
data class RecetasUiState(
    val busqueda: String = "",
    val cargando: Boolean = false,
    val recetas: List<Receta> = emptyList(),
    val error: String? = null
)

// Mensaje animado de éxito o error
data class Aviso(
    val texto: String,
    val esError: Boolean = false
)
