package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.data.remote.UsuarioApi
import com.duoc.cocinacapital.data.remote.dto.ActualizarUsuarioRequest
import com.duoc.cocinacapital.data.remote.dto.LoginRequest
import com.duoc.cocinacapital.data.remote.dto.RegistroRequest
import com.duoc.cocinacapital.model.Usuario

// CRUD de usuarios contra usuarios-service
interface UsuarioRepository {
    suspend fun registrar(nombre: String, correo: String, clave: String, comuna: String): Resultado<Usuario>
    suspend fun login(correo: String, clave: String): Resultado<Usuario>
    suspend fun obtener(id: Long): Resultado<Usuario>
    suspend fun actualizar(id: Long, nombre: String, comuna: String): Resultado<Usuario>
    suspend fun eliminar(id: Long): Resultado<Unit>
}

class UsuarioRepositoryImpl(private val api: UsuarioApi) : UsuarioRepository {

    override suspend fun registrar(
        nombre: String,
        correo: String,
        clave: String,
        comuna: String
    ): Resultado<Usuario> =
        llamarApi { api.registrar(RegistroRequest(nombre, correo, clave, comuna)) }
            .map { it.toModel() }

    override suspend fun login(correo: String, clave: String): Resultado<Usuario> =
        llamarApi { api.login(LoginRequest(correo, clave)) }.map { it.toModel() }

    override suspend fun obtener(id: Long): Resultado<Usuario> =
        llamarApi { api.obtener(id) }.map { it.toModel() }

    override suspend fun actualizar(id: Long, nombre: String, comuna: String): Resultado<Usuario> =
        llamarApi { api.actualizar(id, ActualizarUsuarioRequest(nombre, comuna)) }
            .map { it.toModel() }

    override suspend fun eliminar(id: Long): Resultado<Unit> =
        llamarApiSinCuerpo { api.eliminar(id) }
}
