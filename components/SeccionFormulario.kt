package com.example.proyecto_evaluacion.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Agrupa campos relacionados de un formulario bajo un título, dentro de una tarjeta. */
@Composable
fun SeccionFormulario(
    titulo: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Tarjeta(modifier = modifier, espaciado = 14.dp) {
        EncabezadoSeccion(titulo = titulo, icono = icono, subtitulo = subtitulo)
        contenido()
    }
}
