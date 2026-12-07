package com.example.proyecto_evaluacion.data

import android.content.Context
import com.example.proyecto_evaluacion.data.local.AlmacenamientoLocal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SessionManager {
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private var almacenamientoLocal: AlmacenamientoLocal? = null

    fun inicializar(context: Context) {
        if (almacenamientoLocal == null) {
            almacenamientoLocal = AlmacenamientoLocal(context.applicationContext)
        }
        if (_usuarioActual.value == null) {
            almacenamientoLocal?.obtenerSesion()?.let { guardada ->
                _usuarioActual.value = Usuario(
                    id = guardada.id.toInt(),
                    nombre = guardada.nombre,
                    correo = guardada.correo,
                    rol = guardada.rol
                )
            }
        }
    }

    fun iniciarSesion(usuario: Usuario) {
        _usuarioActual.value = usuario
        almacenamientoLocal?.guardarSesion(
            id = usuario.id.toLong(),
            nombre = usuario.nombre,
            correo = usuario.correo,
            rol = usuario.rol
        )
    }

    fun actualizarUsuario(usuario: Usuario) {
        iniciarSesion(usuario)
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
        almacenamientoLocal?.limpiarSesion()
    }

    fun obtenerUltimoCorreo(): String {
        return almacenamientoLocal?.obtenerUltimoCorreo() ?: ""
    }

    fun esSupervisor(): Boolean = _usuarioActual.value?.rol == RolesUsuario.SUPERVISOR
    fun esEjecutivo(): Boolean = _usuarioActual.value?.rol == RolesUsuario.EJECUTIVO
    fun esAdministrador(): Boolean = _usuarioActual.value?.rol == RolesUsuario.ADMINISTRADOR
    fun esAuditor(): Boolean = _usuarioActual.value?.rol == RolesUsuario.AUDITOR

    fun puedeVerPanel(): Boolean = RolesUsuario.puedeVerPanelSupervisor(_usuarioActual.value?.rol)
    fun puedeEditar(): Boolean = RolesUsuario.puedeEditarYCrear(_usuarioActual.value?.rol)
}