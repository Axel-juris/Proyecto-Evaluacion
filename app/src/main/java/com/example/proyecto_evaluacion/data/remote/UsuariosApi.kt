package com.example.proyecto_evaluacion.data.remote

import com.example.proyecto_evaluacion.data.Usuario
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Microservicio ms-usuarios (puerto 8081). */
interface UsuariosApi {

    @POST("api/auth/login")
    suspend fun login(@Body solicitud: LoginRequest): Usuario

    @POST("api/auth/registro")
    suspend fun registrar(@Body solicitud: RegistroRequest): Usuario

    @POST("api/auth/recuperar-password")
    suspend fun recuperarPassword(@Body solicitud: RecuperarPasswordRequest): MensajeResponse

    @GET("api/usuarios")
    suspend fun obtenerUsuarios(): List<Usuario>

    @GET("api/usuarios/ejecutivos")
    suspend fun obtenerEjecutivos(): List<Usuario>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(
        @Path("id") id: Int,
        @Body solicitud: ActualizarPerfilRequest
    ): Usuario
}