package com.example.proyecto_evaluacion.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_evaluacion.components.BannerMensaje
import com.example.proyecto_evaluacion.components.BotonAnimado
import com.example.proyecto_evaluacion.components.CampoValidado
import com.example.proyecto_evaluacion.components.EncabezadoSeccion
import com.example.proyecto_evaluacion.components.EstadoVacio
import com.example.proyecto_evaluacion.components.FilaIcono
import com.example.proyecto_evaluacion.components.IconoBurbuja
import com.example.proyecto_evaluacion.components.SeccionFormulario
import com.example.proyecto_evaluacion.components.SelectorDesplegable
import com.example.proyecto_evaluacion.components.Tarjeta
import com.example.proyecto_evaluacion.components.TipoMensaje
import com.example.proyecto_evaluacion.data.Organizacion
import com.example.proyecto_evaluacion.validation.OrganizacionValidator
import com.example.proyecto_evaluacion.viewmodel.OrganizacionViewModel

@Composable
fun OrganizacionFormScreen(
    modifier: Modifier = Modifier,
    viewModel: OrganizacionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val organizaciones by viewModel.organizaciones.collectAsStateWithLifecycle()

    // Organización que el usuario pidió eliminar y está esperando confirmación
    var organizacionAEliminar by remember { mutableStateOf<Organizacion?>(null) }
    val editando = uiState.organizacionEditandoId != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        AnimatedVisibility(
            visible = editando,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            BannerMensaje(texto = "Editando organización", tipo = TipoMensaje.INFO)
        }

        SeccionFormulario(titulo = "Datos de la organización", icono = Icons.Default.Business) {
            CampoValidado(
                label = "Nombre de la organización",
                value = uiState.nombre,
                onValueChange = { viewModel.cambiarNombre(it) },
                error = uiState.errorNombre,
                leadingIcon = Icons.Default.Business
            )

            // Lista cerrada: antes había que escribir uno de los tipos válidos a mano
            SelectorDesplegable(
                label = "Tipo de organización",
                seleccion = uiState.tipo,
                opciones = OrganizacionValidator.tiposValidos,
                onSeleccionar = { indice ->
                    viewModel.cambiarTipo(OrganizacionValidator.tiposValidos[indice])
                },
                error = uiState.errorTipo
            )

            CampoValidado(
                label = "Rubro",
                value = uiState.rubro,
                onValueChange = { viewModel.cambiarRubro(it) },
                error = uiState.errorRubro,
                leadingIcon = Icons.Default.Work
            )
        }

        SeccionFormulario(titulo = "Ubicación", icono = Icons.Default.Place) {
            CampoValidado(
                label = "Comuna",
                value = uiState.comuna,
                onValueChange = { viewModel.cambiarComuna(it) },
                error = uiState.errorComuna,
                leadingIcon = Icons.Default.Place
            )

            CampoValidado(
                label = "Región",
                value = uiState.region,
                onValueChange = { viewModel.cambiarRegion(it) },
                error = uiState.errorRegion,
                leadingIcon = Icons.Default.Place
            )
        }

        SeccionFormulario(titulo = "Información adicional", icono = Icons.Default.Info) {
            CampoValidado(
                label = "Sitio web ficticio (opcional)",
                value = uiState.sitioWeb,
                onValueChange = { viewModel.cambiarSitioWeb(it) },
                error = uiState.errorSitioWeb,
                leadingIcon = Icons.Default.Language
            )

            CampoValidado(
                label = "Observaciones (opcional)",
                value = uiState.observaciones,
                onValueChange = { viewModel.cambiarObservaciones(it) },
                error = uiState.errorObservaciones,
                leadingIcon = Icons.Default.Description,
                lineas = 3
            )
        }

        AnimatedVisibility(
            visible = uiState.mensajeExito != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            BannerMensaje(texto = uiState.mensajeExito ?: "", tipo = TipoMensaje.EXITO)
        }

        AnimatedVisibility(
            visible = uiState.errorOperacion != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            BannerMensaje(texto = uiState.errorOperacion ?: "", tipo = TipoMensaje.ERROR)
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BotonAnimado(
                texto = if (editando) "Actualizar organización" else "Guardar organización",
                onClick = { viewModel.guardar() },
                exito = uiState.guardadoExitoso,
                icono = Icons.Default.Save,
                modifier = Modifier.fillMaxWidth()
            )

            if (editando) {
                BotonAnimado(
                    texto = "Cancelar edición",
                    onClick = { viewModel.cancelarEdicion() },
                    contorno = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Tarjeta(espaciado = 14.dp) {
            EncabezadoSeccion(
                titulo = "Organizaciones registradas",
                icono = Icons.Default.Business,
                color = MaterialTheme.colorScheme.secondary,
                cantidad = organizaciones.size
            )

            if (organizaciones.isEmpty()) {
                EstadoVacio(texto = "Aún no hay organizaciones registradas.")
            } else {
                organizaciones.forEachIndexed { posicion, organizacion ->
                    if (posicion > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconoBurbuja(
                            icono = Icons.Default.Business,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = organizacion.nombre,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${organizacion.tipo} · ${organizacion.rubro}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilaIcono(
                                icono = Icons.Default.Place,
                                texto = "${organizacion.comuna}, ${organizacion.region}"
                            )
                            if (organizacion.sitioWeb.isNotBlank()) {
                                FilaIcono(
                                    icono = Icons.Default.Language,
                                    texto = organizacion.sitioWeb
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { viewModel.editar(organizacion) }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Editar")
                                }
                                TextButton(onClick = { organizacionAEliminar = organizacion }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }

    // Confirmación antes de eliminar
    organizacionAEliminar?.let { organizacion ->
        AlertDialog(
            onDismissRequest = { organizacionAEliminar = null },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("¿Eliminar organización?") },
            text = {
                Text("Se eliminará \"${organizacion.nombre}\". Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(organizacion)
                        organizacionAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { organizacionAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
