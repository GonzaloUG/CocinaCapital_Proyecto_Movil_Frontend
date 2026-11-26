package com.duoc.cocinacapital.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Sesión del usuario. Es una interfaz para poder reemplazarla por un fake en las pruebas.
interface SesionStore {
    // id del usuario logueado, o null si no hay sesión
    val usuarioId: Flow<Long?>
    suspend fun guardar(usuarioId: Long)
    suspend fun cerrar()
}

// DataStore con nombre 'cocina_capital' (persistencia local).
// Ahora solo guarda la sesión: los datos viven en los microservicios.
val Context.dataStore by preferencesDataStore(name = "cocina_capital")

class UsuarioDataStore(private val context: Context) : SesionStore {

    private val USUARIO_ID = longPreferencesKey("usuario_id")

    override val usuarioId: Flow<Long?> = context.dataStore.data.map { it[USUARIO_ID] }

    override suspend fun guardar(usuarioId: Long) {
        context.dataStore.edit { it[USUARIO_ID] = usuarioId }
    }

    override suspend fun cerrar() {
        context.dataStore.edit { it.remove(USUARIO_ID) }
    }
}
