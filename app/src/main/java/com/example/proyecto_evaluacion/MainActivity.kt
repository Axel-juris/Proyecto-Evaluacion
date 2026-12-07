package com.example.proyecto_evaluacion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.proyecto_evaluacion.data.CrmRepository
import com.example.proyecto_evaluacion.data.SessionManager
import com.example.proyecto_evaluacion.data.local.AlmacenamientoLocal
import com.example.proyecto_evaluacion.navegacion.Navegacion
import com.example.proyecto_evaluacion.ui.theme.ProyectoEvaluacionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializa almacenamiento local (SharedPreferences + caché offline en JSON)
        SessionManager.inicializar(applicationContext)
        CrmRepository.instancia.configurarAlmacenamientoLocal(
            AlmacenamientoLocal(applicationContext)
        )

        enableEdgeToEdge()
        setContent {
            ProyectoEvaluacionTheme {
                Navegacion()
            }
        }
    }
}