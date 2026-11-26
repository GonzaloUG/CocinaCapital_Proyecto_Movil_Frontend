package com.duoc.cocinacapital.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.cocinacapital.model.Local
import com.duoc.cocinacapital.model.LocalFormErrores
import com.duoc.cocinacapital.model.LocalFormUiState
import com.duoc.cocinacapital.repository.LocalRepository
import com.duoc.cocinacapital.util.Validador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Formulario para crear (POST) o editar (PUT) un local en locales-service
class LocalFormViewModel(private val locales: LocalRepository) : ViewModel() {

    private val _estado = MutableStateFlow(LocalFormUiState())
    val estado: StateFlow<LocalFormUiState> = _estado.asStateFlow()

    // Precarga los datos al editar; con null deja el formulario vacío (local nuevo)
    fun cargar(local: Local?) {
        _estado.value = if (local == null) {
            LocalFormUiState()
        } else {
            LocalFormUiState(
                id = local.id,
                nombre = local.nombre,
                comuna = local.comuna,
                tipoCocina = local.tipoCocina,
                beneficio = local.beneficio,
                latitud = local.latitud.toString(),
                longitud = local.longitud.toString()
            )
        }
    }

    fun onNombreChange(v: String) =
        _estado.update { it.copy(nombre = v, errores = it.errores.copy(nombre = null)) }

    fun onComunaChange(v: String) =
        _estado.update { it.copy(comuna = v, errores = it.errores.copy(comuna = null)) }

    fun onTipoCocinaChange(v: String) =
        _estado.update { it.copy(tipoCocina = v, errores = it.errores.copy(tipoCocina = null)) }

    fun onBeneficioChange(v: String) =
        _estado.update { it.copy(beneficio = v, errores = it.errores.copy(beneficio = null)) }

    fun onLatitudChange(v: String) =
        _estado.update { it.copy(latitud = v, errores = it.errores.copy(latitud = null)) }

    fun onLongitudChange(v: String) =
        _estado.update { it.copy(longitud = v, errores = it.errores.copy(longitud = null)) }

    private fun validar(): Boolean {
        val e = _estado.value
        val errores = LocalFormErrores(
            nombre = Validador.validarTexto(e.nombre),
            comuna = Validador.validarComuna(e.comuna),
            tipoCocina = Validador.validarTexto(e.tipoCocina, minimo = 3, maximo = 40),
            beneficio = Validador.validarTexto(e.beneficio, minimo = 3, maximo = 80),
            latitud = Validador.validarLatitud(e.latitud),
            longitud = Validador.validarLongitud(e.longitud)
        )
        _estado.update { it.copy(errores = errores, errorGeneral = null) }
        return !errores.hayErrores()
    }

    fun guardar(onExito: () -> Unit) {
        if (!validar()) return
        val e = _estado.value
        val local = Local(
            id = e.id ?: 0,
            nombre = e.nombre.trim(),
            comuna = e.comuna,
            tipoCocina = e.tipoCocina.trim(),
            beneficio = e.beneficio.trim(),
            latitud = e.latitud.trim().replace(',', '.').toDouble(),
            longitud = e.longitud.trim().replace(',', '.').toDouble()
        )
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true) }
            val resultado = if (e.esEdicion) locales.actualizar(local) else locales.crear(local)
            resultado
                .onSuccess {
                    _estado.update { it.copy(guardando = false) }
                    onExito()
                }
                .onFailure { error ->
                    _estado.update { it.copy(guardando = false, errorGeneral = error.message) }
                }
        }
    }
}
