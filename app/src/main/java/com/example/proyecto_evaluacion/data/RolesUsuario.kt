package com.example.proyecto_evaluacion.data

object RolesUsuario {
    const val SUPERVISOR = "SUPERVISOR"
    const val EJECUTIVO = "EJECUTIVO"
    const val ADMINISTRADOR = "ADMINISTRADOR"
    const val AUDITOR = "AUDITOR"

    val todos = listOf(EJECUTIVO, SUPERVISOR, ADMINISTRADOR, AUDITOR)

    fun puedeVerPanelSupervisor(rol: String?): Boolean {
        val r = rol?.uppercase()
        return r == SUPERVISOR || r == ADMINISTRADOR
    }

    fun puedeEditarYCrear(rol: String?): Boolean {
        val r = rol?.uppercase()
        return r != AUDITOR
    }

    fun esSoloLectura(rol: String?): Boolean {
        return rol?.uppercase() == AUDITOR
    }

    fun descripcion(rol: String?): String = when (rol?.uppercase()) {
        SUPERVISOR -> "Supervisión y asignación de oportunidades"
        EJECUTIVO -> "Gestión y seguimiento comercial"
        ADMINISTRADOR -> "Control total del sistema y usuarios"
        AUDITOR -> "Revisión y auditoría (solo lectura)"
        else -> "Usuario del sistema"
    }
}