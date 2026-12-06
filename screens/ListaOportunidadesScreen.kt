package com.example.proyecto_evaluacion.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_evaluacion.components.EstadoVacio
import com.example.proyecto_evaluacion.components.EtiquetaColor
import com.example.proyecto_evaluacion.components.FilaIcono
import com.example.proyecto_evaluacion.components.Tarjeta
import com.example.proyecto_evaluacion.components.coloresCampo
import com.example.proyecto_evaluacion.data.SessionManager
import com.example.proyecto_evaluacion.ui.theme.colorEstado
import com.example.proyecto_evaluacion.ui.theme.colorPrioridad
import com.example.proyecto_evaluacion.ui.theme.textoEstado
import com.example.proyecto_evaluacion.viewmodel.ListaOportunidadesViewModel
import com.example.proyecto_evaluacion.viewmodel.OportunidadItem
import com.example.proyecto_evaluacion.viewmodel.TODOS

@Composable
fun ListaOportunidadesScreen(
    modifier: Modifier = Modifier,
    onNuevaOportunidad: () -> Unit = {},
    onAbrirDetalle: (Int) -> Unit = {},
    viewModel: ListaOportunidadesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filtros by viewModel.filtros.collectAsStateWithLifecycle()
    val usuario by SessionManager.usuarioActual.collectAsStateWithLifecycle()
    val esSupervisor = usuario?.rol == "SUPERVISOR"
    val hayFiltros = filtros.busqueda.isNotEmpty() ||
            filtros.estado != TODOS ||
            filtros.prioridad != TODOS

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (esSupervisor) {
                        "Todas las oportunidades (${uiState.totalSinFiltrar})"
                    } else {
                        "Mis oportunidades (${uiState.totalSinFiltrar})"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                if (!uiState.cargando && uiState.totalSinFiltrar > 0 && hayFiltros) {
                    Text(
                        text = "Mostrando ${uiState.items.size} de ${uiState.totalSinFiltrar}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = filtros.busqueda,
                onValueChange = { viewModel.cambiarBusqueda(it) },
                label = { Text("Buscar por nombre u organización") },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                colors = coloresCampo(),
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar")
                },
                trailingIcon = {
                    if (filtros.busqueda.isNotEmpty()) {
                        IconButton(onClick = { viewModel.cambiarBusqueda("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar búsqueda"
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            FilaFiltros(
                titulo = "Estado",
                opciones = listOf(
                    TODOS to "Todos",
                    "NUEVA" to "Nueva",
                    "EN_GESTION" to "En gestión",
                    "CONFIRMADA" to "Confirmada",
                    "DESCARTADA" to "Descartada"
                ),
                seleccionado = filtros.estado,
                onSeleccionar = { viewModel.cambiarEstado(it) }
            )

            FilaFiltros(
                titulo = "Prioridad",
                opciones = listOf(
                    TODOS to "Todas",
                    "ALTA" to "Alta",
                    "MEDIA" to "Media",
                    "BAJA" to "Baja"
                ),
                seleccionado = filtros.prioridad,
                onSeleccionar = { viewModel.cambiarPrioridad(it) }
            )

            when {
                uiState.cargando -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.totalSinFiltrar == 0 -> {
                    EstadoVacio(
                        icono = Icons.Default.Event,
                        titulo = "Sin oportunidades",
                        texto = if (esSupervisor) {
                            "No hay oportunidades registradas todavía."
                        } else {
                            "Aún no tienes oportunidades asignadas. Crea una con el botón Nueva."
                        },
                        compacto = false
                    )
                }

                uiState.items.isEmpty() -> {
                    EstadoVacio(
                        icono = Icons.Default.Search,
                        titulo = "Sin resultados",
                        texto = "Ninguna oportunidad coincide con la búsqueda o los filtros.",
                        compacto = false,
                        accion = {
                            OutlinedButton(
                                onClick = { viewModel.limpiarFiltros() },
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Limpiar filtros")
                            }
                        }
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        // Espacio al final para que el botón flotante no tape la última tarjeta
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(uiState.items, key = { it.oportunidad.id }) { item ->
                            TarjetaOportunidad(
                                item = item,
                                esSupervisor = esSupervisor,
                                onClick = { onAbrirDetalle(item.oportunidad.id) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onNuevaOportunidad,
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Nueva") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

@Composable
private fun FilaFiltros(
    titulo: String,
    opciones: List<Pair<String, String>>,
    seleccionado: String,
    onSeleccionar: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            opciones.forEach { (valor, etiqueta) ->
                val activo = seleccionado == valor
                FilterChip(
                    selected = activo,
                    onClick = { onSeleccionar(valor) },
                    label = { Text(etiqueta) },
                    shape = MaterialTheme.shapes.large,
                    leadingIcon = if (activo) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                            )
                        }
                    } else {
                        null
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }
    }
}

@Composable
private fun TarjetaOportunidad(
    item: OportunidadItem,
    esSupervisor: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oportunidad = item.oportunidad

    Tarjeta(
        onClick = onClick,
        modifier = modifier,
        acento = colorEstado(oportunidad.estado),
        espaciado = 6.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = oportunidad.titulo,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        FilaIcono(icono = Icons.Default.Business, texto = item.organizacionNombre)
        FilaIcono(
            icono = Icons.Default.Event,
            texto = "${oportunidad.tipoEvento} · ${oportunidad.fechaEvento} ${oportunidad.horario}"
        )
        FilaIcono(icono = Icons.Default.Place, texto = oportunidad.lugarEvento)

        Spacer(Modifier.height(2.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EtiquetaColor(
                texto = textoEstado(oportunidad.estado),
                color = colorEstado(oportunidad.estado)
            )
            EtiquetaColor(
                texto = "Prioridad ${oportunidad.prioridad.lowercase()}",
                color = colorPrioridad(oportunidad.prioridad)
            )
        }

        if (esSupervisor) {
            FilaIcono(icono = Icons.Default.Badge, texto = "Responsable: ${item.responsable}")
        }
    }
}
