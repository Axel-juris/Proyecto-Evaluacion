package com.example.proyecto_evaluacion.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_evaluacion.components.AparecerEscalonado
import com.example.proyecto_evaluacion.components.BannerMensaje
import com.example.proyecto_evaluacion.components.BotonAnimado
import com.example.proyecto_evaluacion.components.CampoValidado
import com.example.proyecto_evaluacion.components.Tarjeta
import com.example.proyecto_evaluacion.components.TipoMensaje
import com.example.proyecto_evaluacion.data.SessionManager
import com.example.proyecto_evaluacion.viewmodel.LoginViewModel
import kotlin.math.roundToInt

private val CUENTAS_PRUEBA = listOf(
    "Supervisor" to "supervisor@duoc.cl",
    "Ana" to "ana@duoc.cl",
    "Bruno" to "bruno@duoc.cl",
    "Carla" to "carla@duoc.cl"
)
private const val CLAVE_PRUEBA = "clave123"

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onLoginExitoso: () -> Unit = {},
    onIrARegistro: () -> Unit = {},
    onIrARecuperar: () -> Unit = {},
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Recupera del almacenamiento local (SharedPreferences) el último correo usado
    LaunchedEffect(Unit) {
        val ultimoCorreo = SessionManager.obtenerUltimoCorreo()
        if (uiState.correo.isBlank() && ultimoCorreo.isNotBlank()) {
            viewModel.cambiarCorreo(ultimoCorreo)
        }
    }

    // Sacudida horizontal de los campos cuando las credenciales son incorrectas
    val desplazamiento = remember { Animatable(0f) }
    LaunchedEffect(uiState.errorLogin) {
        if (uiState.errorLogin != null) {
            repeat(3) {
                desplazamiento.animateTo(14f, tween(45))
                desplazamiento.animateTo(-14f, tween(45))
            }
            desplazamiento.animateTo(0f, tween(45))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        AparecerEscalonado(indice = 0) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(76.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Radar de Eventos",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Inicia sesión para continuar",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        AparecerEscalonado(indice = 1) {
            Tarjeta(
                modifier = Modifier.offset { IntOffset(desplazamiento.value.roundToInt(), 0) },
                padding = 20.dp,
                espaciado = 12.dp
            ) {
                CampoValidado(
                    label = "Correo",
                    value = uiState.correo,
                    onValueChange = { viewModel.cambiarCorreo(it) },
                    error = uiState.errorCorreo,
                    keyboardType = KeyboardType.Email,
                    leadingIcon = Icons.Default.Email
                )

                CampoValidado(
                    label = "Clave",
                    value = uiState.clave,
                    onValueChange = { viewModel.cambiarClave(it) },
                    error = uiState.errorClave,
                    leadingIcon = Icons.Default.Lock,
                    esClave = true
                )

                AnimatedVisibility(
                    visible = uiState.errorLogin != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    BannerMensaje(
                        texto = uiState.errorLogin ?: "",
                        tipo = TipoMensaje.ERROR
                    )
                }

                BotonAnimado(
                    texto = "Ingresar",
                    onClick = { viewModel.ingresar(onLoginExitoso) },
                    cargando = uiState.cargando,
                    modifier = Modifier.fillMaxWidth()
                )

                TextButton(
                    onClick = onIrARecuperar,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("¿Olvidaste tu contraseña?")
                }

                OutlinedButton(
                    onClick = onIrARegistro,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Crear nueva cuenta")
                }
            }
        }

        AparecerEscalonado(indice = 2) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Cuentas de prueba (clave: $CLAVE_PRUEBA). Toca una para rellenar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CUENTAS_PRUEBA.chunked(2).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        fila.forEach { (nombre, correo) ->
                            AssistChip(
                                onClick = {
                                    viewModel.cambiarCorreo(correo)
                                    viewModel.cambiarClave(CLAVE_PRUEBA)
                                },
                                label = { Text(nombre) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(AssistChipDefaults.IconSize)
                                    )
                                },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}