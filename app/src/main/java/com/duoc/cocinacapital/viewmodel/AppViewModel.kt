package com.duoc.cocinacapital.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.cocinacapital.data.SesionStore
import com.duoc.cocinacapital.model.Aviso
import com.duoc.cocinacapital.model.CompraUiState
import com.duoc.cocinacapital.model.Compra
import com.duoc.cocinacapital.model.Coordenadas
import com.duoc.cocinacapital.model.Cupon
import com.duoc.cocinacapital.model.Local
import com.duoc.cocinacapital.model.LocalItem
import com.duoc.cocinacapital.model.LocalesUiState
import com.duoc.cocinacapital.model.Usuario
import com.duoc.cocinacapital.repository.LocalRepository
import com.duoc.cocinacapital.repository.TicketRepository
import com.duoc.cocinacapital.repository.UsuarioRepository
import com.duoc.cocinacapital.util.Distancia
import com.duoc.cocinacapital.util.Validador
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ViewModel compartido por las pantallas de la sesión.
// Habla con los 3 microservicios a través de los repositorios.
class AppViewModel(
    private val usuarios: UsuarioRepository,
    private val localesRepo: LocalRepository,
    private val tickets: TicketRepository,
    private val sesion: SesionStore,
    private val reloj: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    companion object {
        const val PRECIO_TICKET = 3990
        const val DURACION_AVISO_MS = 3000L
    }

    // null = cargando; true/false = había sesión guardada al abrir la app
    private val _sesionActiva = MutableStateFlow<Boolean?>(null)
    val sesionActiva: StateFlow<Boolean?> = _sesionActiva.asStateFlow()

    private var usuarioId: Long? = null

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _saldo = MutableStateFlow(0)
    val saldo: StateFlow<Int> = _saldo.asStateFlow()

    // Registro de cupones del usuario (por canjear, canjeados y vencidos)
    private val _cupones = MutableStateFlow<List<Cupon>>(emptyList())
    val cupones: StateFlow<List<Cupon>> = _cupones.asStateFlow()

    private val _compras = MutableStateFlow<List<Compra>>(emptyList())
    val compras: StateFlow<List<Compra>> = _compras.asStateFlow()

    private val _ubicacion = MutableStateFlow<Coordenadas?>(null)
    val ubicacion: StateFlow<Coordenadas?> = _ubicacion.asStateFlow()

    private val _localesEstado = MutableStateFlow(LocalesUiState())
    val localesEstado: StateFlow<LocalesUiState> = _localesEstado.asStateFlow()

    // Lista de locales, ordenada por cercanía cuando hay ubicación
    val locales: StateFlow<List<LocalItem>> =
        combine(_localesEstado, _ubicacion) { estado, ubicacion ->
            Distancia.ordenarPorCercania(estado.locales, ubicacion)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _foto = MutableStateFlow<Bitmap?>(null)
    val foto: StateFlow<Bitmap?> = _foto.asStateFlow()

    private val _compra = MutableStateFlow(CompraUiState())
    val compra: StateFlow<CompraUiState> = _compra.asStateFlow()

    private val _aviso = MutableStateFlow<Aviso?>(null)
    val aviso: StateFlow<Aviso?> = _aviso.asStateFlow()
    private var avisoJob: Job? = null

    init {
        // Escucha la sesión guardada: al iniciar o cerrar sesión se cargan o limpian los datos
        viewModelScope.launch {
            sesion.usuarioId.collect { id ->
                if (_sesionActiva.value == null) _sesionActiva.value = id != null
                usuarioId = id
                if (id != null) cargarDatosUsuario(id) else limpiarDatosUsuario()
            }
        }
    }

    // ---------- Carga de datos ----------
    private suspend fun cargarDatosUsuario(id: Long) {
        usuarios.obtener(id)
            .onSuccess { _usuario.value = it }
            .onFailure { mostrarAviso(Aviso(it.message ?: "Error", esError = true)) }
        cargarLocalesInterno()
        refrescarTickets(id)
    }

    private suspend fun refrescarTickets(id: Long) {
        tickets.saldo(id).onSuccess { _saldo.value = it }
        tickets.cupones(id).onSuccess { _cupones.value = it }
        tickets.historial(id).onSuccess { _compras.value = it }
    }

    private fun limpiarDatosUsuario() {
        _usuario.value = null
        _saldo.value = 0
        _cupones.value = emptyList()
        _compras.value = emptyList()
        _foto.value = null
        _ubicacion.value = null
    }

    // ---------- Locales (locales-service) ----------
    fun cargarLocales() {
        viewModelScope.launch { cargarLocalesInterno() }
    }

    private suspend fun cargarLocalesInterno() {
        _localesEstado.update { it.copy(cargando = true, error = null) }
        localesRepo.listar()
            .onSuccess { lista -> _localesEstado.value = LocalesUiState(locales = lista) }
            .onFailure { e -> _localesEstado.update { it.copy(cargando = false, error = e.message) } }
    }

    fun buscarLocal(id: Int): Local? = _localesEstado.value.locales.find { it.id == id }

    fun eliminarLocal(id: Int, onListo: () -> Unit) {
        viewModelScope.launch {
            localesRepo.eliminar(id)
                .onSuccess {
                    _localesEstado.update { e -> e.copy(locales = e.locales.filterNot { it.id == id }) }
                    mostrarAviso(Aviso("Local eliminado"))
                    onListo()
                }
                .onFailure { mostrarAviso(Aviso(it.message ?: "Error", esError = true)) }
        }
    }

    // ---------- Compra de tickets (tickets-service) ----------
    fun onCantidadChange(valor: String) =
        _compra.update {
            it.copy(
                cantidad = valor.filter { c -> c.isDigit() }.take(2),
                error = null
            )
        }

    fun comprarTickets() {
        val error = Validador.validarCantidad(_compra.value.cantidad)
        if (error != null) {
            _compra.update { it.copy(error = error) }
            return
        }
        val id = usuarioId ?: return
        val cantidad = _compra.value.cantidad.toInt()
        viewModelScope.launch {
            tickets.comprar(id, cantidad)
                .onSuccess { nuevoSaldo ->
                    _saldo.value = nuevoSaldo
                    _compra.value = CompraUiState()
                    tickets.historial(id).onSuccess { _compras.value = it }
                    mostrarAviso(Aviso("¡Compraste $cantidad ticket(s)!"))
                }
                .onFailure { mostrarAviso(Aviso(it.message ?: "Error", esError = true)) }
        }
    }

    // ---------- Canje (RN-01: un ticket se usa una sola vez) ----------
    // Al canjear un ticket, tickets-service genera un cupón (código + QR) que dura 1 hora
    fun canjear(local: Local) {
        if (_saldo.value <= 0) {
            mostrarAviso(Aviso("No tienes tickets. Compra en la pestaña Tickets.", esError = true))
            return
        }
        val id = usuarioId ?: return
        viewModelScope.launch {
            tickets.crearCupon(id, local)
                .onSuccess { cupon ->
                    _cupones.update { listOf(cupon) + it }
                    _saldo.update { (it - 1).coerceAtLeast(0) }
                    mostrarAviso(
                        Aviso("¡Cupón listo! Búscalo en tu Perfil, vale por 1 hora. Código: ${cupon.codigo}")
                    )
                }
                .onFailure { mostrarAviso(Aviso(it.message ?: "Error", esError = true)) }
        }
    }

    // El comercio escanea el QR (o escribe el código) para canjear el cupón (PUT)
    fun canjearCupon(codigoLeido: String?) {
        val codigo = codigoLeido?.trim()?.uppercase().orEmpty()
        if (codigo.isEmpty()) {
            mostrarAviso(Aviso("Escanea o escribe un código", esError = true))
            return
        }
        viewModelScope.launch {
            tickets.canjearCupon(codigo)
                .onSuccess { cupon ->
                    _cupones.update { lista ->
                        lista.map { if (it.codigo == cupon.codigo) cupon else it }
                    }
                    mostrarAviso(Aviso("Cupón válido: ${cupon.beneficio} en ${cupon.localNombre}"))
                }
                .onFailure { mostrarAviso(Aviso(it.message ?: "Error", esError = true)) }
        }
    }

    fun cuponesPorCanjear(): List<Cupon> = _cupones.value.filter { it.vigente(reloj()) }

    // ---------- Perfil (usuarios-service) ----------
    // Devuelve el error de validación, o null si los datos son válidos y se envían al servidor
    fun actualizarPerfil(nombre: String, comuna: String, onListo: () -> Unit): String? {
        val error = Validador.validarNombre(nombre) ?: Validador.validarComuna(comuna)
        if (error != null) return error
        val id = usuarioId ?: return "No hay sesión activa"
        viewModelScope.launch {
            usuarios.actualizar(id, nombre.trim(), comuna)
                .onSuccess {
                    _usuario.value = it
                    mostrarAviso(Aviso("Perfil actualizado"))
                    onListo()
                }
                .onFailure { mostrarAviso(Aviso(it.message ?: "Error", esError = true)) }
        }
        return null
    }

    // Elimina la cuenta en usuarios-service y sus tickets/cupones en tickets-service
    fun eliminarCuenta(onListo: () -> Unit) {
        val id = usuarioId ?: return
        viewModelScope.launch {
            usuarios.eliminar(id)
                .onSuccess {
                    tickets.eliminarDatosUsuario(id)
                    sesion.cerrar()
                    onListo()
                }
                .onFailure { mostrarAviso(Aviso(it.message ?: "Error", esError = true)) }
        }
    }

    fun mostrarError(texto: String) = mostrarAviso(Aviso(texto, esError = true))

    // ---------- Recursos nativos ----------
    fun onUbicacionObtenida(coordenadas: Coordenadas?) {
        _ubicacion.value = coordenadas
    }

    fun onFotoTomada(bitmap: Bitmap?) {
        if (bitmap != null) _foto.value = bitmap
    }

    fun cerrarSesion(onListo: () -> Unit) {
        viewModelScope.launch {
            sesion.cerrar()
            onListo()
        }
    }

    // Muestra un mensaje y lo oculta tras 3 segundos
    private fun mostrarAviso(aviso: Aviso) {
        avisoJob?.cancel()
        avisoJob = viewModelScope.launch {
            _aviso.value = aviso
            delay(DURACION_AVISO_MS)
            _aviso.value = null
        }
    }
}
