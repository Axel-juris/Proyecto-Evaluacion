package com.example.proyecto_evaluacion.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Etiqueta en forma de píldora con un punto de color. Cuando cambia el estado,
 * el color pasa suavemente al nuevo, el texto se funde y el tamaño se ajusta con animación.
 */
@Composable
fun EtiquetaColor(
    texto: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val colorAnimado by animateColorAsState(
        targetValue = color,
        animationSpec = tween(450),
        label = "colorEtiqueta"
    )

    Surface(
        color = colorAnimado.copy(alpha = 0.13f),
        shape = CircleShape,
        modifier = modifier.animateContentSize()
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(colorAnimado)
            )
            Spacer(Modifier.width(7.dp))
            Crossfade(
                targetState = texto,
                animationSpec = tween(300),
                label = "textoEtiqueta"
            ) { textoActual ->
                Text(
                    text = textoActual,
                    color = colorAnimado,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
