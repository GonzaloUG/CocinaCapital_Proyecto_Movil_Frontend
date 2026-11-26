package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.data.remote.TicketApi
import com.duoc.cocinacapital.data.remote.dto.CompraRequest
import com.duoc.cocinacapital.data.remote.dto.CuponRequest
import com.duoc.cocinacapital.model.Compra
import com.duoc.cocinacapital.model.Cupon
import com.duoc.cocinacapital.model.Local

// Tickets (saldo y compras) y cupones contra tickets-service
interface TicketRepository {
    suspend fun saldo(usuarioId: Long): Resultado<Int>
    suspend fun comprar(usuarioId: Long, cantidad: Int): Resultado<Int>
    suspend fun historial(usuarioId: Long): Resultado<List<Compra>>
    suspend fun crearCupon(usuarioId: Long, local: Local): Resultado<Cupon>
    suspend fun cupones(usuarioId: Long): Resultado<List<Cupon>>
    suspend fun canjearCupon(codigo: String): Resultado<Cupon>
    suspend fun eliminarDatosUsuario(usuarioId: Long): Resultado<Unit>
}

class TicketRepositoryImpl(private val api: TicketApi) : TicketRepository {

    override suspend fun saldo(usuarioId: Long): Resultado<Int> =
        llamarApi { api.saldo(usuarioId) }.map { it.saldo ?: 0 }

    // Devuelve el saldo actualizado
    override suspend fun comprar(usuarioId: Long, cantidad: Int): Resultado<Int> =
        llamarApi { api.comprar(CompraRequest(usuarioId, cantidad)) }.map { it.saldo ?: 0 }

    override suspend fun historial(usuarioId: Long): Resultado<List<Compra>> =
        llamarApi { api.historial(usuarioId) }.map { lista -> lista.map { it.toModel() } }

    override suspend fun crearCupon(usuarioId: Long, local: Local): Resultado<Cupon> =
        llamarApi {
            api.crearCupon(CuponRequest(usuarioId, local.id, local.nombre, local.beneficio))
        }.map { it.toModel() }

    override suspend fun cupones(usuarioId: Long): Resultado<List<Cupon>> =
        llamarApi { api.cupones(usuarioId) }.map { lista -> lista.map { it.toModel() } }

    override suspend fun canjearCupon(codigo: String): Resultado<Cupon> =
        llamarApi { api.canjearCupon(codigo) }.map { it.toModel() }

    override suspend fun eliminarDatosUsuario(usuarioId: Long): Resultado<Unit> =
        llamarApiSinCuerpo { api.eliminarDatosUsuario(usuarioId) }
}
