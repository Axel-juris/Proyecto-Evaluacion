package com.example.proyecto_evaluacion.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_evaluacion.components.EncabezadoSeccion
import com.example.proyecto_evaluacion.components.EstadoVacio
import com.example.proyecto_evaluacion.components.Tarjeta
import com.example.proyecto_evaluacion.ui.theme.colorAdvertencia
import com.example.proyecto_evaluacion.ui.theme.colorEstado
import com.example.proyecto_evaluacion.ui.theme.textoEstado
import com.example.proyecto_evaluacion.viewmodel.PanelSupervisorViewModel

@Composable
fun PanelSupervisorScreen(
    modifier: Modifier = Modifier,
    onAbrirDetalle: (Int) -> Unit = {},
    viewModel: PanelSupervisorViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.cargando) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (!uiState.autorizado) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            EstadoVacio(
                icono = Icons.Default.Lock,
                titulo = "Acceso restringido",
                texto = "Esta sección es solo para el supervisor comercial.",
                compacto = false
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            val estados = listOf("NUEVA", "EN_GESTION", "CONFIRMADA", "DESCARTADA")

            Tarjeta(espaciado = 14.dp) {
                EncabezadoSeccion(
                    titulo = "Total de oportunidades: ${uiState.totalOportunidades}",
                    subtitulo = "Distribución por estado",
                    icono = Icons.Default.Dashboard
                )

                // Barra apilada: cada tramo es proporcional a la cantidad de ese estado
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    estados.forEach { estado ->
                        val cantidad = uiState.porEstado[estado] ?: 0
                        if (cantidad > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(cantidad.toFloat())
                                    .fillMaxHeight()
                                    .background(colorEstado(estado))
                            )
                        }
                    }
                }

                estados.forEach { estado ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(colorEstado(estado))
                        )
                        Text(
                            text = textoEstado(estado),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${uiState.porEstado[estado] ?: 0}",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }

            Tarjeta(espaciado = 14.dp) {
                EncabezadoSeccion(
                    titulo = "Carga por ejecutivo",
                    icono = Icons.Default.Groups,
                    color = MaterialTheme.colorScheme.tertiary,
                    cantidad = uiState.cargaEjecutivos.size
                )

                if (uiState.cargaEjecutivos.isEmpty()) {
                    EstadoVacio(texto = "No hay ejecutivos registrados.")
                } else {
                    val mayorCarga = uiState.cargaEjecutivos.maxOf { it.total }.coerceAtLeast(1)

                    uiState.cargaEjecutivos.forEach { carga ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = carga.nombre,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${carga.activas} activas · ${carga.total} en total",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            // La barra muestra el total del ejecutivo respecto al que más tiene
                            LinearProgressIndicator(
                                progress = { carga.total.toFloat() / mayorCarga },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.tertiary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                gapSize = 0.dp,
                                drawStopIndicator = {}
                            )
                        }
                    }
                }
            }

            Tarjeta(
                acento = if (uiState.sinAsignar.isNotEmpty()) colorAdvertencia() else null,
                espaciado = 12.dp
            ) {
                EncabezadoSeccion(
                    titulo = "Sin asignar (${uiState.sinAsignar.size})",
                    subtitulo = "Toca una oportunidad para asignarle un responsable.",
                    icono = Icons.Default.PersonAdd,
                    color = colorAdvertencia()
                )

                if (uiState.sinAsignar.isEmpty()) {
                    EstadoVacio(texto = "Todas las oportunidades tienen responsable.")
                } else {
                    uiState.sinAsignar.forEachIndexed { posicion, item ->
                        if (posicion > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable { onAbrirDetalle(item.oportunidadId) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(text = item.titulo, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = item.organizacion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = item.detalle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Asignar",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
