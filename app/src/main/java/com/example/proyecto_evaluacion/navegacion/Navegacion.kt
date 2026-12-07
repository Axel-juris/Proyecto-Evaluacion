package com.example.proyecto_evaluacion.navegacion

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyecto_evaluacion.components.PantallaConBarra
import com.example.proyecto_evaluacion.data.SessionManager
import com.example.proyecto_evaluacion.data.remote.RetrofitClient
import com.example.proyecto_evaluacion.screens.ContactoFormScreen
import com.example.proyecto_evaluacion.screens.DetalleOportunidadScreen
import com.example.proyecto_evaluacion.screens.InicioScreen
import com.example.proyecto_evaluacion.screens.ListaOportunidadesScreen
import com.example.proyecto_evaluacion.screens.LoginScreen
import com.example.proyecto_evaluacion.screens.OportunidadFormScreen
import com.example.proyecto_evaluacion.screens.OrganizacionFormScreen
import com.example.proyecto_evaluacion.screens.PanelSupervisorScreen
import com.example.proyecto_evaluacion.screens.PerfilScreen
import com.example.proyecto_evaluacion.screens.RecuperarPasswordScreen
import com.example.proyecto_evaluacion.screens.RegistroScreen

private val RUTAS_PUBLICAS = setOf("login", "registro", "recuperar")

@Composable
fun Navegacion() {
    val navController = rememberNavController()

    val usuario by SessionManager.usuarioActual.collectAsStateWithLifecycle()
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route

    // Si había sesión guardada en SharedPreferences, entra directo a "inicio"
    val destinoInicial = remember {
        if (SessionManager.usuarioActual.value != null) "inicio" else "login"
    }

    // Control de sesión: solo redirige a login si intenta entrar a una pantalla privada sin sesión
    LaunchedEffect(usuario, rutaActual) {
        if (usuario == null && rutaActual != null && rutaActual !in RUTAS_PUBLICAS) {
            navController.navigate("login") {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = destinoInicial,
        enterTransition = { slideInHorizontally(tween(350)) { it / 3 } + fadeIn(tween(350)) },
        exitTransition = { slideOutHorizontally(tween(350)) { -it / 6 } + fadeOut(tween(250)) },
        popEnterTransition = { slideInHorizontally(tween(350)) { -it / 6 } + fadeIn(tween(350)) },
        popExitTransition = { slideOutHorizontally(tween(350)) { it / 3 } + fadeOut(tween(250)) }
    ) {

        composable(
            route = "login",
            enterTransition = { fadeIn(tween(400)) },
            exitTransition = { fadeOut(tween(300)) },
            popEnterTransition = { fadeIn(tween(400)) },
            popExitTransition = { fadeOut(tween(300)) }
        ) {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate("inicio") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onIrARegistro = { navController.navigate("registro") },
                onIrARecuperar = { navController.navigate("recuperar") }
            )
        }

        composable("registro") {
            PantallaConBarra(
                titulo = "Crear cuenta",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                RegistroScreen(
                    usuariosApi = RetrofitClient.usuariosApi,
                    onRegistroExitoso = {
                        navController.navigate("inicio") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onVolverLogin = { navController.popBackStack() },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        composable("recuperar") {
            PantallaConBarra(
                titulo = "Recuperar contraseña",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                RecuperarPasswordScreen(
                    usuariosApi = RetrofitClient.usuariosApi,
                    onVolverLogin = { navController.popBackStack() },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        composable("inicio") {
            InicioScreen(
                onIrALista = { navController.navigate("lista") },
                onIrAOportunidad = { navController.navigate("oportunidad") },
                onIrAOrganizacion = { navController.navigate("organizacion") },
                onIrAContacto = { navController.navigate("contacto") },
                onIrAPanel = { navController.navigate("panel") },
                onIrAPerfil = { navController.navigate("perfil") },
                onAbrirDetalle = { id -> navController.navigate("detalle/$id") },
                onCerrarSesion = {
                    SessionManager.cerrarSesion()
                    navController.navigate("login") {
                        popUpTo("inicio") { inclusive = true }
                    }
                }
            )
        }

        composable("perfil") {
            PantallaConBarra(
                titulo = "Mi perfil",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                PerfilScreen(
                    usuariosApi = RetrofitClient.usuariosApi,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        composable("lista") {
            PantallaConBarra(
                titulo = "Oportunidades",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                ListaOportunidadesScreen(
                    modifier = Modifier.padding(innerPadding),
                    onNuevaOportunidad = { navController.navigate("oportunidad") },
                    onAbrirDetalle = { id -> navController.navigate("detalle/$id") }
                )
            }
        }

        composable("panel") {
            PantallaConBarra(
                titulo = "Panel de gestión",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                PanelSupervisorScreen(
                    modifier = Modifier.padding(innerPadding),
                    onAbrirDetalle = { id -> navController.navigate("detalle/$id") }
                )
            }
        }

        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            PantallaConBarra(
                titulo = "Detalle de oportunidad",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                DetalleOportunidadScreen(
                    oportunidadId = id,
                    modifier = Modifier.padding(innerPadding),
                    onEditar = { oportunidadId -> navController.navigate("editar/$oportunidadId") },
                    onEliminada = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = "editar/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            PantallaConBarra(
                titulo = "Editar oportunidad",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                OportunidadFormScreen(
                    modifier = Modifier.padding(innerPadding),
                    oportunidadId = id,
                    onGuardado = { navController.popBackStack() }
                )
            }
        }

        composable("oportunidad") {
            PantallaConBarra(
                titulo = "Nueva oportunidad",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                OportunidadFormScreen(modifier = Modifier.padding(innerPadding))
            }
        }

        composable("organizacion") {
            PantallaConBarra(
                titulo = "Nueva organización",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                OrganizacionFormScreen(modifier = Modifier.padding(innerPadding))
            }
        }

        composable("contacto") {
            PantallaConBarra(
                titulo = "Nuevo contacto",
                onVolver = { navController.popBackStack() }
            ) { innerPadding ->
                ContactoFormScreen(modifier = Modifier.padding(innerPadding))
            }
        }
    }
}