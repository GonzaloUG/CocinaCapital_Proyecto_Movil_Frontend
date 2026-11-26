package com.duoc.cocinacapital.data.remote

import com.duoc.cocinacapital.data.remote.dto.ActualizarUsuarioRequest
import com.duoc.cocinacapital.data.remote.dto.CompraDto
import com.duoc.cocinacapital.data.remote.dto.CompraRequest
import com.duoc.cocinacapital.data.remote.dto.CuponDto
import com.duoc.cocinacapital.data.remote.dto.CuponRequest
import com.duoc.cocinacapital.data.remote.dto.LocalDto
import com.duoc.cocinacapital.data.remote.dto.LocalRequest
import com.duoc.cocinacapital.data.remote.dto.LoginRequest
import com.duoc.cocinacapital.data.remote.dto.MealsResponse
import com.duoc.cocinacapital.data.remote.dto.RegistroRequest
import com.duoc.cocinacapital.data.remote.dto.SaldoDto
import com.duoc.cocinacapital.data.remote.dto.UsuarioDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Microservicio 1: usuarios-service (puerto 8081)
interface UsuarioApi {
    @POST("usuarios")
    suspend fun registrar(@Body body: RegistroRequest): Response<UsuarioDto>

    @POST("usuarios/login")
    suspend fun login(@Body body: LoginRequest): Response<UsuarioDto>

    @GET("usuarios/{id}")
    suspend fun obtener(@Path("id") id: Long): Response<UsuarioDto>

    @PUT("usuarios/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body body: ActualizarUsuarioRequest
    ): Response<UsuarioDto>

    @DELETE("usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

// Microservicio 2: locales-service (puerto 8082)
interface LocalApi {
    @GET("locales")
    suspend fun listar(): Response<List<LocalDto>>

    @POST("locales")
    suspend fun crear(@Body body: LocalRequest): Response<LocalDto>

    @PUT("locales/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body body: LocalRequest): Response<LocalDto>

    @DELETE("locales/{id}")
    suspend fun eliminar(@Path("id") id: Int): Response<Unit>
}

// Microservicio 3: tickets-service (puerto 8083)
interface TicketApi {
    @GET("tickets/saldo/{usuarioId}")
    suspend fun saldo(@Path("usuarioId") usuarioId: Long): Response<SaldoDto>

    @POST("tickets/compras")
    suspend fun comprar(@Body body: CompraRequest): Response<SaldoDto>

    @GET("tickets/compras/usuario/{usuarioId}")
    suspend fun historial(@Path("usuarioId") usuarioId: Long): Response<List<CompraDto>>

    @DELETE("tickets/usuario/{usuarioId}")
    suspend fun eliminarDatosUsuario(@Path("usuarioId") usuarioId: Long): Response<Unit>

    @POST("cupones")
    suspend fun crearCupon(@Body body: CuponRequest): Response<CuponDto>

    @GET("cupones/usuario/{usuarioId}")
    suspend fun cupones(@Path("usuarioId") usuarioId: Long): Response<List<CuponDto>>

    @PUT("cupones/{codigo}/canjear")
    suspend fun canjearCupon(@Path("codigo") codigo: String): Response<CuponDto>
}

// API externa: TheMealDB (recetas)
interface MealApi {
    @GET("random.php")
    suspend fun aleatoria(): Response<MealsResponse>

    @GET("search.php")
    suspend fun buscar(@Query("s") nombre: String): Response<MealsResponse>
}
