package com.example.proyecto_evaluacion.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_evaluacion.components.AparecerEscalonado
import com.example.proyecto_evaluacion.components.BannerMensaje
import com.example.proyecto_evaluacion.components.BotonAnimado
import com.example.proyecto_evaluacion.components.EncabezadoSeccion
import com.example.proyecto_evaluacion.components.EstadoVacio
import com.example.proyecto_evaluacion.components.IconoBurbuja
import com.example.proyecto_evaluacion.components.PantallaConBarra
import com.example.proyecto_evaluacion.components.Tarjeta
import com.example.proyecto_evaluacion.components.TipoMensaje
import com.example.proyecto_evaluacion.components.contadorAnimado
import com.example.proyecto_evaluacion.data.CrmRepository
import com.example.proyecto_evaluacion.data.RolesUsuario
import com.example.proyecto_evaluacion.data.SessionManager
import com.example.proyecto_evaluacion.fechas.FeriadosHelper
import com.example.proyecto_evaluacion.ui.theme.ColorSobreHero
import com.example.proyecto_evaluacion.ui.theme.colorAdvertencia
import com.example.proyecto_evaluacion.ui.theme.colorHero
import com.example.proyecto_evaluacion.viewmodel.DashboardViewModel
import com.example.proyecto_evaluacion.viewmodel.FeriadosUiState
import com.example.proyecto_evaluacion.viewmodel.ItemDashboard

private val MESES = listOf(
    "ene", "feb", "mar", "abr", "may", "jun",
    "jul", "ago", "sep", "oct", "nov", "dic"
)

@Composable
fun InicioScreen(
    onIrALista: () -> Unit,
    onIrAOportunidad: () -> Unit,
    onIrAOrganizacion: () -> Unit,
    onIrAContacto: () -> Unit,
    onIrAPanel: () -> Unit,
    onIrAPerfil: () -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val usuario by SessionManager.usuarioActual.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val feriados by viewModel.feriados.collectAsStateWithLifecycle()
    val usandoDatosLocales by CrmRepository.instancia.usandoDatosLocales.collectAsStateWithLifecycle()

    val rol = usuario?.rol
    val puedeVerPanel = RolesUsuario.puedeVerPanelSupervisor(rol)
    val puedeCrear = RolesUsuario.puedeEditarYCrear(rol)
    val esSoloLectura = RolesUsuario.esSoloLectura(rol)

    PantallaConBarra(
        titulo = "Radar de Eventos",
        acciones = {
            IconButton(onClick = onIrAPerfil) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Mi perfil"
                )
            }
            IconButton(onClick = onCerrarSesion) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Cerrar sesión"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            AparecerEscalonado(indice = 0) {
                PanelBienvenida(
                    nombre = usuario?.nombre ?: "invitado",
                    rol = rol,
                    puedeVerPanel = puedeVerPanel,
                    cargando = uiState.cargando,
                    activas = uiState.totalActivas,
                    atrasadas = uiState.atrasadas.size,
                    proximos = uiState.proximos.size,
                    sinAsignar = uiState.totalSinAsignar
                )
            }

            if (usandoDatosLocales) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Modo sin conexión: mostrando datos desde el almacenamiento local (caché JSON).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            AparecerEscalonado(indice = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BotonAnimado(
                        texto = if (puedeVerPanel || esSoloLectura) "Ver todas las oportunidades" else "Mis oportunidades",
                        onClick = onIrALista,
                        icono = Icons.AutoMirrored.Filled.List,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (puedeCrear) {
                        Text(
                            text = "Crear nuevo",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AccionRapida(
                                icono = Icons.Default.Event,
                                texto = "Oportunidad",
                                descripcion = "Nueva oportunidad",
                                onClick = onIrAOportunidad,
                                modifier = Modifier.weight(1f)
                            )
                            AccionRapida(
                                icono = Icons.Default.Business,
                                texto = "Organización",
                                descripcion = "Nueva organización",
                                onClick = onIrAOrganizacion,
                                modifier = Modifier.weight(1f)
                            )
                            AccionRapida(
                                icono = Icons.Default.PersonAdd,
                                texto = "Contacto",
                                descripcion = "Nuevo contacto",
                                onClick = onIrAContacto,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Modo Auditor (solo lectura): puedes consultar oportunidades y tu perfil, pero no crear ni modificar registros.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (puedeVerPanel) {
                        Tarjeta(
                            onClick = onIrAPanel,
                            padding = 14.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconoBurbuja(
                                    icono = Icons.Default.AdminPanelSettings,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    tamano = 40.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (rol == RolesUsuario.ADMINISTRADOR) "Panel de administración" else "Panel del supervisor",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Carga del equipo y asignaciones",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Tarjeta(
                        onClick = onIrAPerfil,
                        padding = 14.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconoBurbuja(
                                icono = Icons.Default.Person,
                                color = MaterialTheme.colorScheme.primary,
                                tamano = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mi perfil y almacenamiento",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Editar datos personales y revisar caché local",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (uiState.cargando) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                SeccionDashboard(
                    indice = 2,
                    titulo = "Gestiones atrasadas",
                    icono = Icons.Default.Warning,
                    color = MaterialTheme.colorScheme.error,
                    vacio = "No hay gestiones atrasadas.",
                    items = uiState.atrasadas,
                    onAbrir = onAbrirDetalle,
                    onVerMas = onIrALista
                )
                SeccionDashboard(
                    indice = 3,
                    titulo = "Eventos próximos (14 días)",
                    icono = Icons.Default.CalendarMonth,
                    color = MaterialTheme.colorScheme.primary,
                    vacio = "No hay eventos en los próximos 14 días.",
                    items = uiState.proximos,
                    onAbrir = onAbrirDetalle,
                    onVerMas = onIrALista
                )
                SeccionDashboard(
                    indice = 4,
                    titulo = "Seguimientos pendientes",
                    icono = Icons.Default.Schedule,
                    color = MaterialTheme.colorScheme.tertiary,
                    vacio = "No hay seguimientos pendientes.",
                    items = uiState.pendientes,
                    onAbrir = onAbrirDetalle,
                    onVerMas = onIrALista
                )
                SeccionDashboard(
                    indice = 5,
                    titulo = "Oportunidades sin gestión",
                    icono = Icons.Default.Inbox,
                    color = colorAdvertencia(),
                    vacio = "Todas las oportunidades activas tienen gestiones.",
                    items = uiState.sinGestion,
                    onAbrir = onAbrirDetalle,
                    onVerMas = onIrALista
                )
            }

            SeccionFeriados(feriados)

            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun etiquetaRol(rol: String?): String = when (rol?.uppercase()) {
    RolesUsuario.SUPERVISOR -> "Supervisor Comercial"
    RolesUsuario.EJECUTIVO -> "Ejecutivo Comercial"
    RolesUsuario.ADMINISTRADOR -> "Administrador del Sistema"
    RolesUsuario.AUDITOR -> "Auditor (Solo lectura)"
    else -> rol ?: "Usuario"
}

/** Panel destacado: saludo, rol y las tres cifras que más importan del día. */
@Composable
private fun PanelBienvenida(
    nombre: String,
    rol: String?,
    puedeVerPanel: Boolean,
    cargando: Boolean,
    activas: Int,
    atrasadas: Int,
    proximos: Int,
    sinAsignar: Int
) {
    val sobreHero = ColorSobreHero
    val aviso = Color(0xFFFFB4AB)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colorHero()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(sobreHero.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nombre.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.titleLarge,
                        color = sobreHero
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, $nombre",
                        style = MaterialTheme.typography.headlineSmall,
                        color = sobreHero,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = etiquetaRol(rol),
                        style = MaterialTheme.typography.bodyMedium,
                        color = sobreHero.copy(alpha = 0.75f)
                    )
                }
            }

            if (cargando) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = sobreHero,
                    trackColor = sobreHero.copy(alpha = 0.2f)
                )
            } else {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = sobreHero.copy(alpha = 0.09f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Cifra("Activas", activas, sobreHero, Modifier.weight(1f))
                        SeparadorVertical()
                        Cifra(
                            titulo = "Atrasadas",
                            valor = atrasadas,
                            color = if (atrasadas > 0) aviso else sobreHero,
                            modifier = Modifier.weight(1f)
                        )
                        SeparadorVertical()
                        Cifra("Próximos", proximos, sobreHero, Modifier.weight(1f))
                    }
                }

                if (puedeVerPanel) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = null,
                            tint = sobreHero.copy(alpha = 0.75f),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Oportunidades sin asignar: $sinAsignar",
                            style = MaterialTheme.typography.bodyMedium,
                            color = sobreHero.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeparadorVertical() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(ColorSobreHero.copy(alpha = 0.18f))
    )
}

@Composable
private fun Cifra(
    titulo: String,
    valor: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = contadorAnimado(valor).toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = color
        )
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelMedium,
            color = ColorSobreHero.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun AccionRapida(
    icono: ImageVector,
    texto: String,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Tarjeta(
        onClick = onClick,
        modifier = modifier,
        padding = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = descripcion },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconoBurbuja(icono = icono, tamano = 40.dp)
            Text(
                text = texto,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SeccionDashboard(
    indice: Int,
    titulo: String,
    icono: ImageVector,
    color: Color,
    vacio: String,
    items: List<ItemDashboard>,
    onAbrir: (Int) -> Unit,
    onVerMas: () -> Unit
) {
    AparecerEscalonado(indice = indice) {
        Tarjeta(
            acento = if (items.isNotEmpty()) color else null,
            espaciado = 12.dp
        ) {
            EncabezadoSeccion(
                titulo = titulo,
                icono = icono,
                color = color,
                cantidad = items.size
            )

            if (items.isEmpty()) {
                EstadoVacio(texto = vacio)
            } else {
                items.take(5).forEachIndexed { posicion, item ->
                    if (posicion > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    FilaItem(item = item, onAbrir = onAbrir)
                }
                if (items.size > 5) {
                    TextButton(
                        onClick = onVerMas,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("y ${items.size - 5} más en la lista de oportunidades")
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaItem(item: ItemDashboard, onAbrir: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable { onAbrir(item.oportunidadId) }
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
            contentDescription = "Abrir",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SeccionFeriados(estado: FeriadosUiState) {
    val error = estado.error

    AparecerEscalonado(indice = 6) {
        Tarjeta(espaciado = 12.dp) {
            EncabezadoSeccion(
                titulo = "Próximos feriados en Chile",
                subtitulo = "Útil para evitar agendar eventos en días no hábiles.",
                icono = Icons.Default.EventAvailable,
                color = MaterialTheme.colorScheme.secondary
            )

            when {
                estado.cargando -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

                error != null -> BannerMensaje(texto = error, tipo = TipoMensaje.ERROR)

                estado.feriados.isEmpty() -> EstadoVacio(texto = "No hay feriados próximos.")

                else -> estado.feriados.forEach { feriado ->
                    FilaFeriado(nombre = feriado.localName, fechaIso = feriado.date)
                }
            }
        }
    }
}

@Composable
private fun FilaFeriado(nombre: String, fechaIso: String) {
    val partes = fechaIso.split("-")
    val dia = partes.getOrNull(2)?.toIntOrNull()?.toString() ?: "–"
    val mes = partes.getOrNull(1)?.toIntOrNull()?.let { MESES.getOrNull(it - 1) } ?: ""

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        ) {
            Column(
                modifier = Modifier
                    .width(52.dp)
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dia,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = mes,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = nombre, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = FeriadosHelper.formatear(fechaIso),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}