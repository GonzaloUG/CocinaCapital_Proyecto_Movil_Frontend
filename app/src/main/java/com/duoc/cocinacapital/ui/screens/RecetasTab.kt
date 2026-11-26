package com.duoc.cocinacapital.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.duoc.cocinacapital.model.Receta
import com.duoc.cocinacapital.ui.components.CampoFormulario
import com.duoc.cocinacapital.ui.components.TextoError
import com.duoc.cocinacapital.viewmodel.AppViewModelProvider
import com.duoc.cocinacapital.viewmodel.RecetasViewModel

// API externa (TheMealDB): inspiración de recetas. No usa ni modifica los datos de los microservicios.
@Composable
fun RecetasTab(
    viewModel: RecetasViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.estado.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Inspírate con recetas del mundo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Datos de TheMealDB (API externa, en inglés)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            CampoFormulario(
                valor = estado.busqueda,
                onValorChange = viewModel::onBusquedaChange,
                etiqueta = "Buscar plato (ej: chicken, pasta)",
                icono = Icons.Default.Search,
                error = null
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = viewModel::buscar,
                    enabled = !estado.cargando,
                    modifier = Modifier.weight(1f)
                ) { Text("Buscar") }
                OutlinedButton(
                    onClick = viewModel::recetaAleatoria,
                    enabled = !estado.cargando,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Al azar")
                }
            }
            TextoError(estado.error)
        }

        if (estado.cargando) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        items(estado.recetas, key = { it.id }) { receta ->
            TarjetaReceta(receta)
        }
    }
}

@Composable
private fun TarjetaReceta(receta: Receta) {
    var expandida by remember { mutableStateOf(false) }

    Card(onClick = { expandida = !expandida }, modifier = Modifier.fillMaxWidth()) {
        Column {
            AsyncImage(
                model = receta.imagenUrl,
                contentDescription = receta.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            )
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    receta.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    listOf(receta.categoria, receta.area).filter { it.isNotBlank() }.joinToString(" · "),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (expandida) "Toca para ocultar" else "Toca para ver ingredientes y preparación",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                AnimatedVisibility(visible = expandida) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Ingredientes", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        receta.ingredientes.forEach { Text("• $it") }
                        Text("Preparación", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        Text(receta.instrucciones, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
