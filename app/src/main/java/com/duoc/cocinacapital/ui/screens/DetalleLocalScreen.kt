package com.duoc.cocinacapital.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.duoc.cocinacapital.R
import com.duoc.cocinacapital.ui.components.AvisoAnimado
import com.duoc.cocinacapital.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleLocalScreen(
    localId: Int,
    viewModel: AppViewModel,
    onVolver: () -> Unit,
    onEditar: (Int) -> Unit
) {
    // El local se busca en la lista que llegó desde locales-service
    val estadoLocales by viewModel.localesEstado.collectAsState()
    val local = estadoLocales.locales.find { it.id == localId }
    var confirmarEliminar by remember { mutableStateOf(false) }
    val saldo by viewModel.saldo.collectAsState()
    val aviso by viewModel.aviso.collectAsState()

    // El botón cambia de color con animación según haya o no tickets
    val colorBoton by animateColorAsState(
        targetValue = if (saldo > 0) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(500),
        label = "colorCanje"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(local?.nombre ?: "Local") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    if (local != null) {
                        IconButton(onClick = { onEditar(local.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar local")
                        }
                        IconButton(onClick = { confirmarEliminar = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar local")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (local == null) {
            Box(
                Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Local no encontrado")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.logo_cocina_capital),
                contentDescription = "Logo Cocina Capital",
                modifier = Modifier.size(160.dp)
            )

            Text(
                local.nombre,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Cocina ${local.tipoCocina}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                local.comuna,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Beneficio con tu ticket",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        "★ ${local.beneficio}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text("Tienes $saldo ticket(s) disponibles")

            Button(
                onClick = { viewModel.canjear(local) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorBoton
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    "Canjear ticket",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            AvisoAnimado(aviso)
        }
    }

    // Confirmación antes de borrar (DELETE /api/locales/{id})
    if (confirmarEliminar && local != null) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar local") },
            text = { Text("¿Seguro que quieres eliminar \"${local.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarEliminar = false
                    viewModel.eliminarLocal(local.id, onVolver)
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") }
            }
        )
    }
}