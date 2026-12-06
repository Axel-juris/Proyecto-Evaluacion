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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.proyecto_evaluacion.data.Contacto
import com.example.proyecto_evaluacion.validation.ContactoValidator
import com.example.proyecto_evaluacion.viewmodel.ContactoViewModel

@Composable
fun ContactoFormScreen(
    modifier: Modifier = Modifier,
    viewModel: ContactoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val organizaciones by viewModel.organizaciones.collectAsStateWithLifecycle()
    val contactos by viewModel.contactos.collectAsStateWithLifecycle()

    // Contacto que el usuario pidió eliminar y está esperando confirmación
    var contactoAEliminar by remember { mutableStateOf<Contacto?>(null) }
    val editando = uiState.contactoEditandoId != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        BannerMensaje(
            texto = "Usa solo datos ficticios en todos los campos.",
            tipo = TipoMensaje.INFO
        )

        if (organizaciones.isEmpty()) {
            BannerMensaje(
                texto = "No hay organizaciones registradas. Primero registra una desde Inicio.",
                tipo = TipoMensaje.ADVERTENCIA
            )
        }

        AnimatedVisibility(
            visible = editando,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            BannerMensaje(texto = "Editando contacto", tipo = TipoMensaje.INFO)
        }

        SeccionFormulario(titulo = "Datos del contacto", icono = Icons.Default.Person) {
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

            CampoValidado(
                label = "Nombre del contacto (ficticio)",
                value = uiState.nombre,
                onValueChange = { viewModel.cambiarNombre(it) },
                error = uiState.errorNombre,
                leadingIcon = Icons.Default.Person
            )

            CampoValidado(
                label = "Cargo o función",
                value = uiState.cargo,
                onValueChange = { viewModel.cambiarCargo(it) },
                error = uiState.errorCargo,
                leadingIcon = Icons.Default.Badge
            )

            SelectorDesplegable(
                label = "Área",
                seleccion = uiState.area,
                opciones = ContactoValidator.areasValidas,
                onSeleccionar = { indice ->
                    viewModel.cambiarArea(ContactoValidator.areasValidas[indice])
                },
                error = uiState.errorArea,
                leadingIcon = Icons.Default.Groups
            )
        }

        SeccionFormulario(titulo = "Cómo contactarlo", icono = Icons.Default.Email) {
            CampoValidado(
                label = "Correo (ficticio)",
                value = uiState.correo,
                onValueChange = { viewModel.cambiarCorreo(it) },
                error = uiState.errorCorreo,
                keyboardType = KeyboardType.Email,
                leadingIcon = Icons.Default.Email
            )

            CampoValidado(
                label = "Teléfono (ficticio)",
                value = uiState.telefono,
                onValueChange = { viewModel.cambiarTelefono(it) },
                error = uiState.errorTelefono,
                keyboardType = KeyboardType.Phone,
                leadingIcon = Icons.Default.Phone
            )

            SelectorDesplegable(
                label = "Medio de contacto preferente",
                seleccion = uiState.medio,
                opciones = ContactoValidator.mediosValidos,
                onSeleccionar = { indice ->
                    viewModel.cambiarMedio(ContactoValidator.mediosValidos[indice])
                },
                error = uiState.errorMedio
            )
        }

        SeccionFormulario(titulo = "Información adicional", icono = Icons.Default.Info) {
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
                texto = if (editando) "Actualizar contacto" else "Guardar contacto",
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
            if (uiState.organizacionId == null) {
                EncabezadoSeccion(
                    titulo = "Contactos registrados",
                    icono = Icons.Default.Groups,
                    color = MaterialTheme.colorScheme.secondary
                )
                EstadoVacio(
                    texto = "Selecciona una organización para ver sus contactos.",
                    icono = Icons.Default.Business
                )
            } else {
                EncabezadoSeccion(
                    titulo = "Contactos de ${uiState.organizacionNombre}",
                    icono = Icons.Default.Groups,
                    color = MaterialTheme.colorScheme.secondary,
                    cantidad = contactos.size
                )

                if (contactos.isEmpty()) {
                    EstadoVacio(texto = "Esta organización aún no tiene contactos.")
                } else {
                    contactos.forEachIndexed { posicion, contacto ->
                        if (posicion > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconoBurbuja(
                                icono = Icons.Default.Person,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = contacto.nombre,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${contacto.cargo} · ${contacto.area}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FilaIcono(icono = Icons.Default.Email, texto = contacto.correo)
                                FilaIcono(icono = Icons.Default.Phone, texto = contacto.telefono)
                                Text(
                                    text = "Prefiere: ${contacto.medioPreferente}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { viewModel.editar(contacto) }) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("Editar")
                                    }
                                    TextButton(onClick = { contactoAEliminar = contacto }) {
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
        }

        Spacer(Modifier.height(8.dp))
    }

    // Confirmación antes de eliminar
    contactoAEliminar?.let { contacto ->
        AlertDialog(
            onDismissRequest = { contactoAEliminar = null },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("¿Eliminar contacto?") },
            text = { Text("Se eliminará a \"${contacto.nombre}\". Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(contacto)
                        contactoAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { contactoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
