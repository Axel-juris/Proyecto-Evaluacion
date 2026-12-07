package com.example.proyecto_evaluacion.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.proyecto_evaluacion.data.RolesUsuario
import com.example.proyecto_evaluacion.data.SessionManager
import com.example.proyecto_evaluacion.data.remote.RegistroRequest
import com.example.proyecto_evaluacion.data.remote.UsuariosApi
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

@Composable
fun RegistroScreen(
    usuariosApi: UsuariosApi,
    onRegistroExitoso: () -> Unit,
    onVolverLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf(RolesUsuario.EJECUTIVO) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Registra un nuevo usuario en el servidor (ms-usuarios).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it; error = null },
            label = { Text("Nombre completo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it; error = null },
            label = { Text("Correo electrónico") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = null },
            label = { Text("Contraseña (mín. 4 caracteres)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = confirmarPassword,
            onValueChange = { confirmarPassword = it; error = null },
            label = { Text("Confirmar contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Rol del usuario",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 4.dp)
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                RolesUsuario.todos.forEach { rol ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { rolSeleccionado = rol }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = rolSeleccionado == rol,
                            onClick = { rolSeleccionado = rol }
                        )
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(text = rol, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = RolesUsuario.descripcion(rol),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                when {
                    nombre.trim().length < 2 -> error = "Ingresa un nombre válido (mínimo 2 letras)"
                    !correo.contains("@") || !correo.contains(".") -> error = "Ingresa un correo válido"
                    password.length < 4 -> error = "La contraseña debe tener al menos 4 caracteres"
                    password != confirmarPassword -> error = "Las contraseñas no coinciden"
                    else -> {
                        scope.launch {
                            cargando = true
                            error = null
                            try {
                                val creado = usuariosApi.registrar(
                                    RegistroRequest(
                                        nombre = nombre.trim(),
                                        correo = correo.trim(),
                                        password = password,
                                        rol = rolSeleccionado
                                    )
                                )
                                SessionManager.iniciarSesion(creado)
                                onRegistroExitoso()
                            } catch (e: HttpException) {
                                error = extraerMensajeError(e, "No se pudo registrar el usuario")
                            } catch (e: Exception) {
                                error = "Error de conexión con el servidor: ${e.message}"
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
                Text("Registrarme")
            }
        }

        TextButton(
            onClick = onVolverLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Ya tengo cuenta — Iniciar sesión")
        }
    }
}

private fun extraerMensajeError(e: HttpException, porDefecto: String): String {
    return try {
        val body = e.response()?.errorBody()?.string() ?: return porDefecto
        val json = JSONObject(body)
        when {
            json.has("error") -> json.getString("error")
            json.has("mensaje") -> json.getString("mensaje")
            json.has("message") -> json.getString("message")
            else -> porDefecto
        }
    } catch (_: Exception) {
        porDefecto
    }
}