package com.duoc.cocinacapital.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.cocinacapital.model.Local
import com.duoc.cocinacapital.ui.components.CampoFormulario
import com.duoc.cocinacapital.ui.components.TextoError
import com.duoc.cocinacapital.util.Validador
import com.duoc.cocinacapital.viewmodel.AppViewModelProvider
import com.duoc.cocinacapital.viewmodel.LocalFormViewModel

// Formulario para crear (local = null) o editar un local
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalFormScreen(
    local: Local?,
    onGuardado: () -> Unit,
    onVolver: () -> Unit,
    viewModel: LocalFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    // Precarga el formulario una sola vez por local
    LaunchedEffect(local?.id) { viewModel.cargar(local) }
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (estado.esEdicion) "Editar local" else "Nuevo local") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CampoFormulario(
                valor = estado.nombre,
                onValorChange = viewModel::onNombreChange,
                etiqueta = "Nombre del local",
                icono = Icons.Default.Home,
                error = estado.errores.nombre
            )
            CampoFormulario(
                valor = estado.tipoCocina,
                onValorChange = viewModel::onTipoCocinaChange,
                etiqueta = "Tipo de cocina (ej: Chilena)",
                icono = Icons.Default.Info,
                error = estado.errores.tipoCocina
            )
            CampoFormulario(
                valor = estado.beneficio,
                onValorChange = viewModel::onBeneficioChange,
                etiqueta = "Beneficio con ticket (ej: Postre gratis)",
                icono = Icons.Default.Star,
                error = estado.errores.beneficio
            )

            Text("Comuna", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Validador.COMUNAS.forEach { comuna ->
                    val seleccionada = estado.comuna == comuna
                    FilterChip(
                        selected = seleccionada,
                        onClick = { viewModel.onComunaChange(comuna) },
                        label = { Text(comuna) },
                        leadingIcon = if (seleccionada) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        } else null
                    )
                }
            }
            TextoError(estado.errores.comuna)

            CampoFormulario(
                valor = estado.latitud,
                onValorChange = viewModel::onLatitudChange,
                etiqueta = "Latitud (ej: -33.0429)",
                icono = Icons.Default.LocationOn,
                error = estado.errores.latitud,
                tipoTeclado = KeyboardType.Text
            )
            CampoFormulario(
                valor = estado.longitud,
                onValorChange = viewModel::onLongitudChange,
                etiqueta = "Longitud (ej: -71.6276)",
                icono = Icons.Default.LocationOn,
                error = estado.errores.longitud,
                tipoTeclado = KeyboardType.Text
            )

            TextoError(estado.errorGeneral)

            Button(
                onClick = { viewModel.guardar(onGuardado) },
                enabled = !estado.guardando,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(52.dp)
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (estado.esEdicion) "Guardar cambios" else "Crear local")
                }
            }
        }
    }
}
