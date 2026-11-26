package com.duoc.cocinacapital.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.duoc.cocinacapital.CocinaCapitalApp

// Fábrica de ViewModels: les entrega los repositorios del AppContainer.
// Uso en Compose: viewModel(factory = AppViewModelProvider.Factory)
object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer {
            val c = app().container
            AppViewModel(c.usuarioRepository, c.localRepository, c.ticketRepository, c.sesionStore)
        }
        initializer {
            val c = app().container
            LoginViewModel(c.usuarioRepository, c.sesionStore)
        }
        initializer {
            RegistroViewModel(app().container.usuarioRepository)
        }
        initializer {
            LocalFormViewModel(app().container.localRepository)
        }
        initializer {
            RecetasViewModel(app().container.recetaRepository)
        }
    }

    private fun CreationExtras.app(): CocinaCapitalApp =
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CocinaCapitalApp
}
