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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.proyecto_evaluacion.data.SessionManager
import com.example.proyecto_evaluacion.data.remote.RecuperarPasswordRequest
import com.example.proyecto_evaluacion.data.remote.UsuariosApi
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

@Composable
fun RecuperarPasswordScreen(
    usuariosApi: UsuariosApi,
    onVolverLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var correo by remember { mutableStateOf(SessionManager.obtenerUltimoCorreo()) }
    var nuevaPassword by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var exito by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Recuperar contraseña",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Ingresa el correo de tu cuenta y define una nueva contraseña.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it; error = null; exito = null },
            label = { Text("Correo registrado") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = nuevaPassword,
            onValueChange = { nuevaPassword = it; error = null; exito = null },
            label = { Text("Nueva contraseña (mín. 4 caracteres)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = confirmarPassword,
            onValueChange = { confirmarPassword = it; error = null; exito = null },
            label = { Text("Confirmar nueva contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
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

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                when {
                    !correo.contains("@") -> error = "Ingresa un correo válido"
                    nuevaPassword.length < 4 -> error = "La nueva contraseña debe tener al menos 4 caracteres"
                    nuevaPassword != confirmarPassword -> error = "Las contraseñas no coinciden"
                    else -> {
                        scope.launch {
                            cargando = true
                            error = null
                            exito = null
                            try {
                                val resp = usuariosApi.recuperarPassword(
                                    RecuperarPasswordRequest(
                                        correo = correo.trim(),
                                        nuevaPassword = nuevaPassword
                                    )
                                )
                                exito = resp.mensaje
                                nuevaPassword = ""
                                confirmarPassword = ""
                            } catch (e: HttpException) {
                                val body = e.response()?.errorBody()?.string()
                                error = try {
                                    val json = JSONObject(body ?: "{}")
                                    json.optString("error", json.optString("mensaje", "Correo no encontrado"))
                                } catch (_: Exception) {
                                    "No se encontró una cuenta con ese correo"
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
                Text("Actualizar contraseña")
            }
        }

        TextButton(
            onClick = onVolverLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Volver al inicio de sesión")
        }
    }
}