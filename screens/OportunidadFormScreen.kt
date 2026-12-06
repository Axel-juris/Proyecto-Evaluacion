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
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_evaluacion.components.BannerMensaje
import com.example.proyecto_evaluacion.components.BotonAnimado
import com.example.proyecto_evaluacion.components.EstadoVacio
import com.example.proyecto_evaluacion.components.SeccionFormulario
import com.example.proyecto_evaluacion.components.TipoMensaje
import com.example.proyecto_evaluacion.components.CampoValidado
import com.example.proyecto_evaluacion.components.SelectorDesplegable
import com.example.proyecto_evaluacion.data.SessionManager
import com.example.proyecto_evaluacion.validation.EventoValidator
import com.example.proyecto_evaluacion.validation.OportunidadValidator
import com.example.proyecto_evaluacion.viewmodel.OportunidadViewModel
import kotlinx.coroutines.delay

@Composable
fun OportunidadFormScreen(
    modifier: Modifier = Modifier,
    oportunidadId: Int? = null,
    onGuardado: () -> Unit = {},
    viewModel: OportunidadViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val organizaciones by viewModel.organizaciones.collectAsStateWithLifecycle()
    val contactos by viewModel.contactos.collectAsStateWithLifecycle()
    val usuario by SessionManager.usuarioActual.collectAsStateWithLifecycle()
    val esSupervisor = usuario?.rol == "SUPERVISOR"
    val editando = oportunidadId != null

    // En modo edición, se cargan los datos guardados al abrir la pantalla
    LaunchedEffect(oportunidadId) {
        if (oportunidadId != null) viewModel.cargarParaEdicion(oportunidadId)
    }

    // Al editar, se deja ver la confirmación un momento y se vuelve al detalle
    LaunchedEffect(uiState.guardadoExitoso) {
        if (editando && uiState.guardadoExitoso) {
            delay(900)
            onGuardado()
        }
    }

    if (uiState.cargandoEdicion) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (uiState.mensajeBloqueo != null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            EstadoVacio(
                icono = Icons.Default.Lock,
                texto = uiState.mensajeBloqueo ?: "",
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

            BannerMensaje(
                texto = if (editando) {
                    "Estás editando esta oportunidad. El estado, el responsable y la foto se gestionan desde el detalle."
                } else if (esSupervisor) {
                    "Quedará sin asignar hasta que la asignes a un ejecutivo."
                } else {
                    "Esta oportunidad quedará asignada a ti."
                },
                tipo = TipoMensaje.INFO
            )

            if (organizaciones.isEmpty()) {
                BannerMensaje(
                    texto = "No hay organizaciones registradas. Primero registra una desde Inicio.",
                    tipo = TipoMensaje.ADVERTENCIA
                )
            }

            SeccionFormulario(titulo = "Información general", icono = Icons.Default.Info) {
                CampoValidado(
                    label = "Nombre de la oportunidad",
                    value = uiState.titulo,
                    onValueChange = { viewModel.cambiarTitulo(it) },
                    error = uiState.errorTitulo,
                    leadingIcon = Icons.Default.Event
                )

                CampoValidado(
                    label = "Descripción",
                    value = uiState.descripcion,
                    onValueChange = { viewModel.cambiarDescripcion(it) },
                    error = uiState.errorDescripcion,
                    leadingIcon = Icons.Default.Description,
                    lineas = 3
                )

                SelectorDesplegable(
                    label = "Tipo de evento",
                    seleccion = uiState.tipoEvento,
                    opciones = EventoValidator.tiposValidos,
                    onSeleccionar = { indice ->
                        viewModel.cambiarTipo(EventoValidator.tiposValidos[indice])
                    },
                    error = uiState.errorTipo
                )

                SelectorDesplegable(
                    label = "Prioridad",
                    seleccion = uiState.prioridad,
                    opciones = OportunidadValidator.prioridades,
                    onSeleccionar = { indice ->
                        viewModel.cambiarPrioridad(OportunidadValidator.prioridades[indice])
                    },
                    error = uiState.errorPrioridad,
                    leadingIcon = Icons.Default.Flag
                )
            }

            SeccionFormulario(titulo = "Cliente", icono = Icons.Default.Business) {
                SelectorDesplegable(
                    label = "Organización",
                    seleccion = uiState.organizacionNombre,
                    opciones = organizaciones.map { it.nombre },
                    onSeleccionar = { indice ->
                        val organizacion = organizaciones[indice]
                        viewModel.seleccionarOrganizacion(organizacion.id, organizacion.nombre)
                    },
                    error = uiState.errorOrganizacion,
                    leadingIcon = Icons.Default.Business
                )

                if (uiState.organizacionId != null) {
                    val opcionesContacto = listOf("Sin contacto") +
                            contactos.map { "${it.nombre} (${it.cargo})" }

                    SelectorDesplegable(
                        label = "Contacto (opcional)",
                        seleccion = uiState.contactoNombre,
                        opciones = opcionesContacto,
                        onSeleccionar = { indice ->
                            if (indice == 0) {
                                viewModel.seleccionarContacto(null, "Sin contacto")
                            } else {
                                val contacto = contactos[indice - 1]
                                viewModel.seleccionarContacto(
                                    contacto.id,
                                    "${contacto.nombre} (${contacto.cargo})"
                                )
                            }
                        },
                        error = null,
                        leadingIcon = Icons.Default.Person
                    )

                    if (contactos.isEmpty()) {
                        Text(
                            text = "Esta organización aún no tiene contactos registrados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            SeccionFormulario(titulo = "Fecha y lugar", icono = Icons.Default.CalendarMonth) {
                CampoValidado(
                    label = "Fecha de inicio",
                    placeholder = "dd/mm/aaaa",
                    value = uiState.fechaInicio,
                    onValueChange = { viewModel.cambiarFechaInicio(it) },
                    error = uiState.errorFechaInicio,
                    leadingIcon = Icons.Default.CalendarMonth
                )

                CampoValidado(
                    label = "Fecha de término",
                    placeholder = "dd/mm/aaaa",
                    value = uiState.fechaTermino,
                    onValueChange = { viewModel.cambiarFechaTermino(it) },
                    error = uiState.errorFechaTermino,
                    leadingIcon = Icons.Default.CalendarMonth
                )

                CampoValidado(
                    label = "Horario de inicio",
                    placeholder = "HH:mm",
                    value = uiState.horario,
                    onValueChange = { viewModel.cambiarHorario(it) },
                    error = uiState.errorHorario,
                    leadingIcon = Icons.Default.Schedule
                )

                CampoValidado(
                    label = "Lugar del evento (comuna y región)",
                    value = uiState.lugar,
                    onValueChange = { viewModel.cambiarLugar(it) },
                    error = uiState.errorLugar,
                    leadingIcon = Icons.Default.Place
                )
            }

            SeccionFormulario(titulo = "Datos comerciales", icono = Icons.Default.AttachMoney) {
                CampoValidado(
                    label = "Público esperado (cantidad de asistentes)",
                    value = uiState.publico,
                    onValueChange = { viewModel.cambiarPublico(it) },
                    error = uiState.errorPublico,
                    keyboardType = KeyboardType.Number,
                    leadingIcon = Icons.Default.Groups
                )

                CampoValidado(
                    label = "Costo referencial en pesos (ficticio)",
                    value = uiState.costo,
                    onValueChange = { viewModel.cambiarCosto(it) },
                    error = uiState.errorCosto,
                    keyboardType = KeyboardType.Number,
                    leadingIcon = Icons.Default.AttachMoney
                )
            }

            AnimatedVisibility(
                visible = uiState.guardadoExitoso,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                BannerMensaje(
                    texto = if (editando) {
                        "Cambios guardados correctamente"
                    } else {
                        "Oportunidad guardada correctamente"
                    },
                    tipo = TipoMensaje.EXITO
                )
            }

            AnimatedVisibility(
                visible = uiState.errorOperacion != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                BannerMensaje(
                    texto = uiState.errorOperacion ?: "",
                    tipo = TipoMensaje.ERROR
                )
            }

            BotonAnimado(
                texto = if (editando) "Guardar cambios" else "Guardar oportunidad",
                onClick = { viewModel.guardar() },
                exito = uiState.guardadoExitoso,
                icono = Icons.Default.Save,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}
