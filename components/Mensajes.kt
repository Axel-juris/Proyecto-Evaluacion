package com.example.proyecto_evaluacion.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyecto_evaluacion.ui.theme.colorAdvertencia
import com.example.proyecto_evaluacion.ui.theme.colorExito

enum class TipoMensaje { EXITO, ERROR, ADVERTENCIA, INFO }

/** Aviso en línea con ícono y color según su tipo. Reemplaza al texto suelto de colores. */
@Composable
fun BannerMensaje(
    texto: String,
    tipo: TipoMensaje,
    modifier: Modifier = Modifier
) {
    val color = when (tipo) {
        TipoMensaje.EXITO -> colorExito()
        TipoMensaje.ERROR -> MaterialTheme.colorScheme.error
        TipoMensaje.ADVERTENCIA -> colorAdvertencia()
        TipoMensaje.INFO -> MaterialTheme.colorScheme.primary
    }
    val icono = when (tipo) {
        TipoMensaje.EXITO -> Icons.Default.CheckCircle
        TipoMensaje.INFO -> Icons.Default.Info
        else -> Icons.Default.Warning
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = color.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
