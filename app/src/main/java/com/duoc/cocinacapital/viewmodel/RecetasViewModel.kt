package com.duoc.cocinacapital.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.cocinacapital.model.RecetasUiState
import com.duoc.cocinacapital.repository.RecetaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Pestaña "Recetas": consume la API externa TheMealDB vía Retrofit
class RecetasViewModel(private val recetas: RecetaRepository) : ViewModel() {

    private val _estado = MutableStateFlow(RecetasUiState())
    val estado: StateFlow<RecetasUiState> = _estado.asStateFlow()

    init {
        recetaAleatoria()
    }

    fun onBusquedaChange(valor: String) =
        _estado.update { it.copy(busqueda = valor, error = null) }

    // "Receta del día": una receta al azar
    fun recetaAleatoria() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            recetas.aleatoria()
                .onSuccess { receta ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            recetas = listOfNotNull(receta),
                            error = if (receta == null) "No llegó ninguna receta" else null
                        )
                    }
                }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    fun buscar() {
        val texto = _estado.value.busqueda.trim()
        if (texto.isEmpty()) {
            _estado.update { it.copy(error = "Escribe el nombre de un plato (ej: chicken)") }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            recetas.buscar(texto)
                .onSuccess { lista ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            recetas = lista,
                            error = if (lista.isEmpty()) "Sin resultados para \"$texto\"" else null
                        )
                    }
                }
                .onFailure { e -> _estado.update { it.copy(cargando = false, error = e.message) } }
        }
    }
}
