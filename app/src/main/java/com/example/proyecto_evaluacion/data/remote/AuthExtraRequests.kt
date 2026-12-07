package com.example.proyecto_evaluacion.data.remote

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val password: String,
    val rol: String
)

data class RecuperarPasswordRequest(
    val correo: String,
    val nuevaPassword: String
)

data class ActualizarPerfilRequest(
    val nombre: String,
    val correo: String,
    val password: String? = null
)

data class MensajeResponse(
    val mensaje: String
)