package com.example.proyecto_evaluacion.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyecto_evaluacion.data.RolesUsuario
import com.example.proyecto_evaluacion.data.SessionManager
import com.example.proyecto_evaluacion.data.local.AlmacenamientoLocal
import com.example.proyecto_evaluacion.data.remote.ActualizarPerfilRequest
import com.example.proyecto_evaluacion.data.remote.UsuariosApi
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

@Composable
fun PerfilScreen(
    usuariosApi: UsuariosApi,
    modifier: Modifier = Modifier
) {
    val usuario by SessionManager.usuarioActual.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val almacenamientoLocal = remember { AlmacenamientoLocal(context) }

    var nombre by remember(usuario?.id) { mutableStateOf(usuario?.nombre ?: "") }
    var correo by remember(usuario?.id) { mutableStateOf(usuario?.correo ?: "") }
    var nuevaPassword by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var exito by remember { mutableStateOf<String?>(null) }

    var cantidadCache by remember { mutableStateOf(almacenamientoLocal.leerCacheOportunidades().size) }
    var ultimaSync by remember { mutableStateOf(almacenamientoLocal.obtenerUltimaSincronizacion()) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Mi perfil",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Rol asignado: ${usuario?.rol ?: "-"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = RolesUsuario.descripcion(usuario?.rol),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it; error = null; exito = null },
            label = { Text("Nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it; error = null; exito = null },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = nuevaPassword,
            onValueChange = { nuevaPassword = it; error = null; exito = null },
            label = { Text("Nueva contraseña (opcional)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        error?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        exito?.let {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            onClick = {
                val actual = usuario ?: return@Button
                when {
                    nombre.trim().length < 2 -> error = "El nombre debe tener al menos 2 caracteres"
                    !correo.contains("@") -> error = "Correo inválido"
                    nuevaPassword.isNotBlank() && nuevaPassword.length < 4 ->
                        error = "La contraseña debe tener al menos 4 caracteres"
                    else -> {
                        scope.launch {
                            cargando = true
                            error = null
                            exito = null
                            try {
                                val actualizado = usuariosApi.actualizarPerfil(
                                    id = actual.id,
                                    solicitud = ActualizarPerfilRequest(
                                        nombre = nombre.trim(),
                                        correo = correo.trim(),
                                        password = nuevaPassword.ifBlank { null }
                                    )
                                )
                                SessionManager.actualizarUsuario(actualizado)
                                nuevaPassword = ""
                                exito = "Perfil actualizado en servidor y guardado en almacenamiento local."
                            } catch (e: HttpException) {
                                val body = e.response()?.errorBody()?.string()
                                error = try {
                                    val json = JSONObject(body ?: "{}")
                                    json.optString("error", json.optString("mensaje", "No se pudo actualizar"))
                                } catch (_: Exception) {
                                    "Error al actualizar el perfil"
                                }
                            } catch (e: Exception) {
                                error = "Error de conexión: ${e.message}"
                            } finally {
                                cargando = false
                            }
                        }
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Guardar cambios")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Estado de almacenamiento",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Almacenamiento Local (Dispositivo)",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "• Sesión persistida en SharedPreferences: ${usuario?.correo ?: "Sin sesión"}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "• Caché offline (archivo interno JSON): $cantidadCache oportunidades",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "• Última sincronización local: $ultimaSync",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Almacenamiento Externo (Servidor Remoto)",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "• Microservicios REST (ms-usuarios y ms-oportunidades) + API Feriados vía Retrofit.",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedButton(
                    onClick = {
                        almacenamientoLocal.limpiarCache()
                        cantidadCache = 0
                        exito = "Caché local eliminada. Los datos remotos en el servidor siguen intactos."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Limpiar caché local del dispositivo")
                }
            }
        }
    }
}