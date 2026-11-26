package com.duoc.cocinacapital.model

// Cupón que se genera al canjear un ticket. Dura 1 hora y se usa una sola vez.
// Lo crea y guarda tickets-service.
data class Cupon(
    val codigo: String,
    val localNombre: String,
    val beneficio: String,
    val creadoEn: Long,
    val canjeado: Boolean = false,
    val id: Long = 0,
    val localId: Int = 0
) {
    val venceEn: Long get() = creadoEn + DURACION_MS

    // Está por canjear: no se ha usado y aún no vence
    fun vigente(ahora: Long): Boolean = !canjeado && ahora < venceEn

    companion object {
        const val DURACION_MS = 60 * 60 * 1000L // 1 hora
    }
}

// Compra de tickets registrada en tickets-service
data class Compra(
    val id: Long,
    val cantidad: Int,
    val total: Int,
    val fecha: Long
)
