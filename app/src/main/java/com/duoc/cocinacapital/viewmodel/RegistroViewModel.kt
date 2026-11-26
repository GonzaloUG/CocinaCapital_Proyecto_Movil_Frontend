package com.duoc.cocinacapital.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.cocinacapital.model.RegistroErrores
import com.duoc.cocinacapital.model.RegistroUiState
import com.duoc.cocinacapital.repository.UsuarioRepository
import com.duoc.cocinacapital.util.Validador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Registro de usuario: valida en la app y crea la cuenta en usuarios-service (POST /usuarios)
class RegistroViewModel(private val usuarios: UsuarioRepository) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado.asStateFlow()

    fun onNombreChange(valor: String) =
        _estado.update { it.copy(nombre = valor, errorGeneral = null, errores = it.errores.copy(nombre = null)) }

    fun onCorreoChange(valor: String) =
        _estado.update { it.copy(correo = valor, errorGeneral = null, errores = it.errores.copy(correo = null)) }

    fun onClaveChange(valor: String) =
        _estado.update { it.copy(clave = valor, errores = it.errores.copy(clave = null)) }

    fun onConfirmarClaveChange(valor: String) =
        _estado.update { it.copy(confirmarClave = valor, errores = it.errores.copy(confirmarClave = null)) }

    fun onComunaChange(valor: String) =
        _estado.update { it.copy(comuna = valor, errores = it.errores.copy(comuna = null)) }

    fun onMayorDeEdadChange(valor: Boolean) =
        _estado.update { it.copy(esMayorDeEdad = valor, errores = it.errores.copy(mayorDeEdad = null)) }

    private fun validarFormulario(): Boolean {
        val e = _estado.value
        val errores = RegistroErrores(
            nombre = Validador.validarNombre(e.nombre),
            correo = Validador.validarCorreo(e.correo),
            clave = Validador.validarClave(e.clave),
            confirmarClave = Validador.validarConfirmacion(e.clave, e.confirmarClave),
            comuna = Validador.validarComuna(e.comuna),
            mayorDeEdad = Validador.validarMayorDeEdad(e.esMayorDeEdad)
        )
        _estado.update { it.copy(errores = errores) }
        return !errores.hayErrores()
    }

    fun registrar(onExito: () -> Unit) {
        if (!validarFormulario()) return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            val e = _estado.value
            usuarios.registrar(
                nombre = e.nombre.trim(),
                correo = e.correo.trim().lowercase(),
                clave = e.clave,
                comuna = e.comuna
            ).onSuccess {
                _estado.update { it.copy(cargando = false) }
                onExito()
            }.onFailure { error ->
                // Ej: "Ya existe una cuenta con ese correo" (409 desde el microservicio)
                _estado.update { it.copy(cargando = false, errorGeneral = error.message) }
            }
        }
    }
}
