package com.duoc.cocinacapital.di

import android.content.Context
import com.duoc.cocinacapital.data.SesionStore
import com.duoc.cocinacapital.data.UsuarioDataStore
import com.duoc.cocinacapital.data.remote.ApiConfig
import com.duoc.cocinacapital.data.remote.LocalApi
import com.duoc.cocinacapital.data.remote.MealApi
import com.duoc.cocinacapital.data.remote.RetrofitClient
import com.duoc.cocinacapital.data.remote.TicketApi
import com.duoc.cocinacapital.data.remote.UsuarioApi
import com.duoc.cocinacapital.repository.LocalRepository
import com.duoc.cocinacapital.repository.LocalRepositoryImpl
import com.duoc.cocinacapital.repository.RecetaRepository
import com.duoc.cocinacapital.repository.RecetaRepositoryImpl
import com.duoc.cocinacapital.repository.TicketRepository
import com.duoc.cocinacapital.repository.TicketRepositoryImpl
import com.duoc.cocinacapital.repository.UsuarioRepository
import com.duoc.cocinacapital.repository.UsuarioRepositoryImpl

// Inyección de dependencias manual: se crea una sola vez en CocinaCapitalApp.
// Los ViewModels reciben los repositorios por constructor, así en las pruebas se usan mocks.
class AppContainer(context: Context) {

    val sesionStore: SesionStore = UsuarioDataStore(context)

    val usuarioRepository: UsuarioRepository by lazy {
        UsuarioRepositoryImpl(RetrofitClient.crear(ApiConfig.USUARIOS_URL).create(UsuarioApi::class.java))
    }

    val localRepository: LocalRepository by lazy {
        LocalRepositoryImpl(RetrofitClient.crear(ApiConfig.LOCALES_URL).create(LocalApi::class.java))
    }

    val ticketRepository: TicketRepository by lazy {
        TicketRepositoryImpl(RetrofitClient.crear(ApiConfig.TICKETS_URL).create(TicketApi::class.java))
    }

    val recetaRepository: RecetaRepository by lazy {
        RecetaRepositoryImpl(RetrofitClient.crear(ApiConfig.MEALDB_URL).create(MealApi::class.java))
    }
}
