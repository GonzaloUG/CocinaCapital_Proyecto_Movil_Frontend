package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.data.remote.LocalApi
import com.duoc.cocinacapital.data.remote.dto.LocalRequest
import com.duoc.cocinacapital.model.Local

// CRUD de locales contra locales-service (antes la lista estaba escrita en la app)
interface LocalRepository {
    suspend fun listar(): Resultado<List<Local>>
    suspend fun crear(local: Local): Resultado<Local>
    suspend fun actualizar(local: Local): Resultado<Local>
    suspend fun eliminar(id: Int): Resultado<Unit>
}

class LocalRepositoryImpl(private val api: LocalApi) : LocalRepository {

    override suspend fun listar(): Resultado<List<Local>> =
        llamarApi { api.listar() }.map { lista -> lista.map { it.toModel() } }

    override suspend fun crear(local: Local): Resultado<Local> =
        llamarApi { api.crear(LocalRequest.desde(local)) }.map { it.toModel() }

    override suspend fun actualizar(local: Local): Resultado<Local> =
        llamarApi { api.actualizar(local.id, LocalRequest.desde(local)) }.map { it.toModel() }

    override suspend fun eliminar(id: Int): Resultado<Unit> =
        llamarApiSinCuerpo { api.eliminar(id) }
}
