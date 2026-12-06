package com.example.proyecto_evaluacion.screens

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.proyecto_evaluacion.components.CampoValidado
import com.example.proyecto_evaluacion.components.EncabezadoSeccion
import com.example.proyecto_evaluacion.components.EstadoVacio
import com.example.proyecto_evaluacion.components.FilaDato
import com.example.proyecto_evaluacion.components.IconoBurbuja
import com.example.proyecto_evaluacion.components.Tarjeta
import com.example.proyecto_evaluacion.components.EtiquetaColor
import com.example.proyecto_evaluacion.components.SelectorDesplegable
import com.example.proyecto_evaluacion.data.Oportunidad
import com.example.proyecto_evaluacion.ui.theme.colorEstado
import com.example.proyecto_evaluacion.ui.theme.colorPrioridad
import com.example.proyecto_evaluacion.ui.theme.textoEstado
import com.example.proyecto_evaluacion.fechas.Calendario
import com.example.proyecto_evaluacion.fechas.Evidencias
import com.example.proyecto_evaluacion.fechas.Fechas
import com.example.proyecto_evaluacion.validation.SeguimientoValidator
import com.example.proyecto_evaluacion.viewmodel.DetalleOportunidadUiState
import com.example.proyecto_evaluacion.viewmodel.DetalleOportunidadViewModel

@Composable
fun DetalleOportunidadScreen(
    oportunidadId: Int,
    modifier: Modifier = Modifier,
    onEditar: (Int) -> Unit = {},
    onEliminada: () -> Unit = {},
    viewModel: DetalleOportunidadViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(oportunidadId) {
        viewModel.cargar(oportunidadId)
    }

    // Tras eliminar, se vuelve a la pantalla anterior
    LaunchedEffect(uiState.form.oportunidadEliminada) {
        if (uiState.form.oportunidadEliminada) onEliminada()
    }

    val oportunidad = uiState.oportunidad

    if (uiState.cargando) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (oportunidad == null) {
        MensajeCentrado("No se encontró la oportunidad.", modifier)
    } else if (!uiState.autorizado) {
        MensajeCentrado(
            "No tienes acceso a esta oportunidad. Solo el supervisor o el ejecutivo asignado pueden verla.",
            modifier
        )
    } else {
        ContenidoDetalle(uiState, oportunidad, viewModel, onEditar, modifier)
    }
}

@Composable
private fun MensajeCentrado(texto: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        EstadoVacio(
            icono = Icons.Default.Info,
            texto = texto,
            compacto = false
        )
    }
}

@Composable
private fun ContenidoDetalle(
    uiState: DetalleOportunidadUiState,
    oportunidad: Oportunidad,
    viewModel: DetalleOportunidadViewModel,
    onEditar: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val form = uiState.form
    var mostrarFormulario by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }

    // Se guarda con rememberSaveable por si el sistema recrea la pantalla mientras está la cámara abierta
    var uriPendiente by rememberSaveable { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Todos los resultados (éxito o error) se muestran como aviso flotante, visible en cualquier parte de la pantalla
    LaunchedEffect(form.mensajeExito, form.mensajeError) {
        val texto = form.mensajeExito ?: form.mensajeError
        if (texto != null) {
            snackbarHostState.showSnackbar(texto)
            viewModel.limpiarMensajes()
        }
    }

    // Al guardar una gestión, el formulario se pliega solo
    LaunchedEffect(form.seguimientoGuardado) {
        if (form.seguimientoGuardado) mostrarFormulario = false
    }

    val lanzadorCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { exito ->
        val destino = uriPendiente
        uriPendiente = null
        if (exito && destino != null) {
            viewModel.guardarFoto(destino)
        } else {
            // Captura cancelada: se borra el archivo vacío que se había creado
            Evidencias.eliminar(context, destino)
            viewModel.informar(null, "No se tomó la foto (captura cancelada)")
        }
    }

    // El color del encabezado cambia con animación cuando cambia el estado
    val colorEncabezado by animateColorAsState(
        targetValue = colorEstado(oportunidad.estado).copy(alpha = 0.15f),
        label = "colorEncabezado"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Encabezado: el color suave cambia con animación cuando cambia el estado
            Tarjeta(
                modifier = Modifier.animateContentSize(),
                contenedor = colorEncabezado,
                espaciado = 12.dp,
                padding = 20.dp
            ) {
                Text(
                    text = oportunidad.titulo,
                    style = MaterialTheme.typography.headlineSmall
                )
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
                Text(
                    text = oportunidad.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Tarjeta(espaciado = 16.dp) {
                EncabezadoSeccion(titulo = "Información del evento", icono = Icons.Default.Info)

                FilaDato("Organización", uiState.organizacionNombre, Icons.Default.Business)
                FilaDato("Contacto", uiState.contactoNombre, Icons.Default.Person)
                FilaDato("Tipo de evento", oportunidad.tipoEvento, Icons.Default.Event)
                FilaDato(
                    "Fechas",
                    "${oportunidad.fechaEvento} al ${oportunidad.fechaTermino} · ${oportunidad.horario}",
                    Icons.Default.CalendarMonth
                )
                FilaDato("Lugar", oportunidad.lugarEvento, Icons.Default.Place)
                FilaDato(
                    "Público esperado",
                    "${oportunidad.publicoEsperado} asistentes",
                    Icons.Default.Groups
                )
                FilaDato(
                    "Costo referencial (ficticio)",
                    "\$${oportunidad.monto.toLong()}",
                    Icons.Default.AttachMoney
                )
                FilaDato("Responsable", uiState.responsable, Icons.Default.Badge)
                FilaDato("Detectada el", oportunidad.fechaCreacion, Icons.Default.Schedule)

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                OutlinedButton(
                    onClick = {
                        val inicio = Fechas.milisLocal(oportunidad.fechaEvento, oportunidad.horario)
                        // Mismo día: dura 1 hora. Varios días: termina el último día a las 23:59
                        val fin = if (oportunidad.fechaTermino == oportunidad.fechaEvento) {
                            inicio?.plus(3_600_000L)
                        } else {
                            Fechas.milisLocal(oportunidad.fechaTermino, "23:59")
                        }

                        if (inicio == null || fin == null) {
                            viewModel.informar(
                                null,
                                "Las fechas de la oportunidad no son válidas para el calendario"
                            )
                        } else {
                            val error = Calendario.agendarEvento(
                                context = context,
                                titulo = oportunidad.titulo,
                                descripcion = "${oportunidad.tipoEvento} · ${uiState.organizacionNombre}",
                                lugar = oportunidad.lugarEvento,
                                inicioMillis = inicio,
                                finMillis = fin,
                                todoElDia = false
                            )
                            if (error != null) viewModel.informar(null, error)
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Agregar evento al calendario")
                }
            }

            if (uiState.puedeEditar || uiState.puedeEliminar) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (uiState.puedeEditar) {
                        OutlinedButton(
                            onClick = { onEditar(oportunidad.id) },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Editar")
                        }
                    }

                    if (uiState.puedeEliminar) {
                        OutlinedButton(
                            onClick = { confirmarEliminar = true },
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Eliminar")
                        }
                    }
                }
            }

            if (confirmarEliminar) {
                AlertDialog(
                    onDismissRequest = { confirmarEliminar = false },
                    shape = MaterialTheme.shapes.extraLarge,
                    title = { Text("¿Eliminar oportunidad?") },
                    text = {
                        Text(
                            "Se eliminará \"${oportunidad.titulo}\" junto con todas sus gestiones. " +
                                    "Esta acción no se puede deshacer."
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                confirmarEliminar = false
                                viewModel.eliminarOportunidad()
                            }
                        ) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmarEliminar = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            // ---- Estado de la gestión y responsable
            Tarjeta(espaciado = 12.dp) {
                EncabezadoSeccion(
                    titulo = "Estado de la gestión",
                    icono = Icons.Default.SwapHoriz,
                    color = MaterialTheme.colorScheme.tertiary
                )

                if (uiState.transicionesPermitidas.isEmpty()) {
                    Text(
                        text = if (uiState.esSupervisor) {
                            "Esta oportunidad no tiene cambios de estado disponibles."
                        } else {
                            "Solo el supervisor puede confirmar o descartar oportunidades."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    uiState.transicionesPermitidas.forEach { nuevoEstado ->
                        if (nuevoEstado == "DESCARTADA") {
                            OutlinedButton(
                                onClick = { viewModel.cambiarEstado(nuevoEstado) },
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(etiquetaTransicion(oportunidad.estado, nuevoEstado))
                            }
                        } else {
                            Button(
                                onClick = { viewModel.cambiarEstado(nuevoEstado) },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(etiquetaTransicion(oportunidad.estado, nuevoEstado))
                            }
                        }
                    }
                }

                if (uiState.esSupervisor) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "Asignar responsable",
                        style = MaterialTheme.typography.titleSmall
                    )

                    if (uiState.ejecutivos.isEmpty()) {
                        Text(
                            text = "No hay ejecutivos disponibles.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        SelectorDesplegable(
                            label = "Ejecutivo responsable",
                            seleccion = uiState.responsable,
                            opciones = uiState.ejecutivos.map { it.nombre },
                            onSeleccionar = { indice ->
                                viewModel.asignar(uiState.ejecutivos[indice].id)
                            },
                            error = null,
                            leadingIcon = Icons.Default.Badge
                        )
                    }
                }
            }

            // ---- Evidencia fotográfica
            Tarjeta(espaciado = 12.dp) {
                EncabezadoSeccion(
                    titulo = "Evidencia fotográfica",
                    icono = Icons.Default.PhotoCamera,
                    color = MaterialTheme.colorScheme.secondary
                )

                if (oportunidad.fotoUri != null) {
                    AsyncImage(
                        model = oportunidad.fotoUri,
                        contentDescription = "Evidencia fotográfica de la oportunidad",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                } else {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        EstadoVacio(
                            icono = Icons.Default.PhotoCamera,
                            texto = "Aún no hay evidencia fotográfica para esta oportunidad.",
                            compacto = false,
                            modifier = Modifier.padding(vertical = 0.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        try {
                            val destino = Evidencias.crearDestino(context, oportunidad.id)
                            uriPendiente = destino.toString()
                            lanzadorCamara.launch(destino)
                        } catch (e: ActivityNotFoundException) {
                            Evidencias.eliminar(context, uriPendiente)
                            uriPendiente = null
                            viewModel.informar(
                                null,
                                "Este dispositivo no tiene una app de cámara disponible"
                            )
                        } catch (e: Exception) {
                            viewModel.informar(null, "No se pudo preparar la cámara, intenta de nuevo")
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (oportunidad.fotoUri == null) "Tomar foto" else "Reemplazar foto")
                }
            }

            // ---- Historial de gestiones
            Tarjeta(espaciado = 14.dp) {
                EncabezadoSeccion(
                    titulo = "Historial de gestiones (${uiState.seguimientos.size})",
                    icono = Icons.Default.Update,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedButton(
                    onClick = { mostrarFormulario = !mostrarFormulario },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = if (mostrarFormulario) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (mostrarFormulario) "Cancelar" else "Registrar nueva gestión")
                }

                AnimatedVisibility(
                    visible = mostrarFormulario,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SelectorDesplegable(
                            label = "Tipo de gestión",
                            seleccion = SeguimientoValidator.etiquetaTipo(form.tipoGestion),
                            opciones = SeguimientoValidator.tiposGestion.map { it.second },
                            onSeleccionar = { indice ->
                                viewModel.cambiarTipoGestion(SeguimientoValidator.tiposGestion[indice].first)
                            },
                            error = form.errorTipo
                        )

                        CampoValidado(
                            label = "Observación",
                            value = form.observacion,
                            onValueChange = { viewModel.cambiarObservacion(it) },
                            error = form.errorObservacion,
                            lineas = 3
                        )

                        CampoValidado(
                            label = "Próxima gestión (opcional)",
                            placeholder = "dd/mm/aaaa",
                            value = form.proximaFecha,
                            onValueChange = { viewModel.cambiarProximaFecha(it) },
                            error = form.errorProximaFecha,
                            leadingIcon = Icons.Default.CalendarMonth
                        )

                        Button(
                            onClick = { viewModel.guardarSeguimiento() },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Guardar gestión")
                        }
                    }
                }

                if (uiState.seguimientos.isEmpty()) {
                    EstadoVacio(
                        icono = Icons.Default.Update,
                        texto = "Aún no hay gestiones registradas para esta oportunidad."
                    )
                } else {
                    // Línea de tiempo: un punto por gestión unido por una línea vertical
                    uiState.seguimientos.forEachIndexed { posicion, item ->
                        val esUltima = posicion == uiState.seguimientos.lastIndex

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                if (!esUltima) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .weight(1f)
                                            .background(MaterialTheme.colorScheme.outlineVariant)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = if (esUltima) 0.dp else 16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${SeguimientoValidator.etiquetaTipo(item.seguimiento.tipoGestion)} · ${item.seguimiento.fecha}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Por ${item.autor}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = item.seguimiento.observacion,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                item.seguimiento.proximaGestionFecha?.let { fecha ->
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 12.dp, top = 2.dp, bottom = 2.dp, end = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Próxima gestión: $fecha",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(
                                                onClick = {
                                                    // La gestión solo tiene fecha, así que se agenda como evento de todo el día
                                                    val inicio = Fechas.milisInicioDiaUtc(fecha)
                                                    if (inicio == null) {
                                                        viewModel.informar(
                                                            null,
                                                            "La fecha de la gestión no es válida para el calendario"
                                                        )
                                                    } else {
                                                        val error = Calendario.agendarEvento(
                                                            context = context,
                                                            titulo = "Seguimiento: ${oportunidad.titulo}",
                                                            descripcion = "${SeguimientoValidator.etiquetaTipo(item.seguimiento.tipoGestion)}: ${item.seguimiento.observacion}",
                                                            lugar = oportunidad.lugarEvento,
                                                            inicioMillis = inicio,
                                                            finMillis = inicio + 86_400_000L,
                                                            todoElDia = true
                                                        )
                                                        if (error != null) viewModel.informar(null, error)
                                                    }
                                                }
                                            ) {
                                                Text("Agendar en calendario")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

private fun etiquetaTransicion(estadoActual: String, nuevoEstado: String): String =
    when (nuevoEstado) {
        "EN_GESTION" -> if (estadoActual == "NUEVA") "Iniciar gestión" else "Reabrir gestión"
        "CONFIRMADA" -> "Confirmar participación"
        "DESCARTADA" -> "Descartar oportunidad"
        else -> "Pasar a ${textoEstado(nuevoEstado)}"
    }
