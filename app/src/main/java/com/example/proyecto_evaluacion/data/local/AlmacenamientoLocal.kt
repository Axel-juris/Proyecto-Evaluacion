package com.example.proyecto_evaluacion.data.local

import android.content.Context
import com.example.proyecto_evaluacion.data.Oportunidad
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SesionGuardada(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

class AlmacenamientoLocal(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("radar_prefs_locales", Context.MODE_PRIVATE)
    private val archivoCache = File(appContext.filesDir, "oportunidades_cache.json")
    private val gson = Gson()

    // --- 1. SESIÓN Y PREFERENCIAS (SharedPreferences) ---

    fun guardarSesion(id: Long, nombre: String, correo: String, rol: String) {
        prefs.edit()
            .putLong("usuario_id", id)
            .putString("usuario_nombre", nombre)
            .putString("usuario_correo", correo)
            .putString("usuario_rol", rol)
            .putString("ultimo_correo", correo)
            .apply()
    }

    fun obtenerSesion(): SesionGuardada? {
        val id = prefs.getLong("usuario_id", -1L)
        val correo = prefs.getString("usuario_correo", null) ?: return null
        val nombre = prefs.getString("usuario_nombre", "") ?: ""
        val rol = prefs.getString("usuario_rol", "EJECUTIVO") ?: "EJECUTIVO"
        if (id == -1L) return null
        return SesionGuardada(id, nombre, correo, rol)
    }

    fun limpiarSesion() {
        val ultimoCorreo = prefs.getString("ultimo_correo", "")
        prefs.edit()
            .clear()
            .putString("ultimo_correo", ultimoCorreo)
            .apply()
    }

    fun obtenerUltimoCorreo(): String = prefs.getString("ultimo_correo", "") ?: ""

    fun guardarUltimaSincronizacion() {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        prefs.edit().putString("ultima_sync", formato.format(Date())).apply()
    }

    fun obtenerUltimaSincronizacion(): String =
        prefs.getString("ultima_sync", "Sin sincronizar") ?: "Sin sincronizar"

    // --- 2. CACHÉ OFFLINE EN ARCHIVO INTERNO (filesDir) ---

    fun guardarCacheOportunidades(items: List<Oportunidad>) {
        try {
            archivoCache.writeText(gson.toJson(items))
            guardarUltimaSincronizacion()
        } catch (_: Exception) {
        }
    }

    fun leerCacheOportunidades(): List<Oportunidad> {
        if (!archivoCache.exists()) return emptyList()
        return try {
            val tipo = object : TypeToken<List<Oportunidad>>() {}.type
            gson.fromJson<List<Oportunidad>>(archivoCache.readText(), tipo) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun limpiarCache() {
        if (archivoCache.exists()) archivoCache.delete()
    }
}