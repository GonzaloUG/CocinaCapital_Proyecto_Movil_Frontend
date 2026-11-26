package com.duoc.cocinacapital.testutil

import com.duoc.cocinacapital.data.SesionStore
import com.duoc.cocinacapital.model.Cupon
import com.duoc.cocinacapital.model.Local
import com.duoc.cocinacapital.model.Usuario
import io.kotest.core.TestConfiguration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

// Reemplaza Dispatchers.Main (que usa viewModelScope) por un dispatcher de prueba
@OptIn(ExperimentalCoroutinesApi::class)
fun TestConfiguration.usarMainDePrueba(): TestDispatcher {
    val dispatcher = UnconfinedTestDispatcher()
    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }
    return dispatcher
}

// Sesión en memoria (reemplaza a DataStore en las pruebas)
class FakeSesionStore(inicial: Long? = null) : SesionStore {
    val flujo = MutableStateFlow(inicial)
    override val usuarioId: Flow<Long?> = flujo
    override suspend fun guardar(usuarioId: Long) {
        flujo.value = usuarioId
    }
    override suspend fun cerrar() {
        flujo.value = null
    }
}

// Respuesta de error como la que devuelven los microservicios
fun <T> respuestaError(codigo: Int, json: String): Response<T> =
    Response.error(codigo, json.toResponseBody("application/json".toMediaType()))

// Datos de ejemplo
object Datos {
    const val AHORA = 1_700_000_000_000L

    val usuario = Usuario(id = 1, nombre = "Oscar Torres", correo = "oscar@correo.cl", comuna = "Valparaíso")

    // Café Turri (Valparaíso) y Sabor Andino (Villa Alemana)
    val localValpo = Local(1, "Café Turri", "Valparaíso", "Chilena", "Postre gratis", -33.0429, -71.6276)
    val localVilla = Local(6, "Sabor Andino", "Villa Alemana", "Peruana", "Entrada gratis", -33.0425, -71.3730)

    fun cupon(
        codigo: String = "ABC234",
        creadoEn: Long = AHORA,
        canjeado: Boolean = false
    ) = Cupon(
        codigo = codigo,
        localNombre = "Café Turri",
        beneficio = "Postre gratis",
        creadoEn = creadoEn,
        canjeado = canjeado,
        id = 10,
        localId = 1
    )
}
