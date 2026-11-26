package com.duoc.cocinacapital.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.cocinacapital.data.SesionStore
import com.duoc.cocinacapital.model.LoginErrores
import com.duoc.cocinacapital.model.LoginUiState
import com.duoc.cocinacapital.repository.UsuarioRepository
import com.duoc.cocinacapital.util.Validador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Inicio de sesión contra usuarios-service. Si es correcto, guarda el id en DataStore.
class LoginViewModel(
    private val usuarios: UsuarioRepository,
    private val sesion: SesionStore
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun onCorreoChange(valor: String) = _estado.update {
        it.copy(correo = valor, errorGeneral = null, errores = it.errores.copy(correo = null))
    }

    fun onClaveChange(valor: String) = _estado.update {
        it.copy(clave = valor, errorGeneral = null, errores = it.errores.copy(clave = null))
    }

    private fun validarFormulario(): Boolean {
        val e = _estado.value
        val errores = LoginErrores(
            correo = Validador.validarCorreo(e.correo),
            clave = if (e.clave.isBlank()) "Campo obligatorio" else null
        )
        _estado.update { it.copy(errores = errores) }
        return errores.correo == null && errores.clave == null
    }

    fun iniciarSesion(onExito: () -> Unit) {
        if (!validarFormulario()) return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            val e = _estado.value
            usuarios.login(e.correo.trim().lowercase(), e.clave)
                .onSuccess { usuario ->
                    sesion.guardar(usuario.id)
                    _estado.value = LoginUiState()
                    onExito()
                }
                .onFailure { error ->
                    _estado.update { it.copy(cargando = false, errorGeneral = error.message) }
                }
        }
    }
}
