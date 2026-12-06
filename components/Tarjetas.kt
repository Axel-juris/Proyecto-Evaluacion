package com.example.proyecto_evaluacion.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Tarjeta base de la app: fondo blanco, borde fino y esquinas redondeadas.
 * - [acento]: franja de color a la izquierda (sirve para marcar estado o urgencia).
 * - [onClick]: si se entrega, la tarjeta es tocable y se achica un poco al presionarla.
 */
@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    acento: Color? = null,
    contenedor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    padding: Dp = 16.dp,
    espaciado: Dp = 8.dp,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val colores = CardDefaults.cardColors(containerColor = contenedor)
    val borde = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val cuerpo: @Composable () -> Unit = {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            if (acento != null) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .fillMaxHeight()
                        .background(acento)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(espaciado),
                content = contenido
            )
        }
    }

    if (onClick != null) {
        val interaccion = remember { MutableInteractionSource() }
        Card(
            onClick = onClick,
            modifier = modifier
                .fillMaxWidth()
                .escalaAlPresionar(interaccion, escalaPresionado = 0.98f),
            shape = MaterialTheme.shapes.large,
            colors = colores,
            border = borde,
            interactionSource = interaccion
        ) { cuerpo() }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = colores,
            border = borde
        ) { cuerpo() }
    }
}

/** Círculo con un ícono dentro, con el color de [color] muy suave de fondo. */
@Composable
fun IconoBurbuja(
    icono: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    tamano: Dp = 36.dp
) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(tamano * 0.55f)
        )
    }
}

/** Título de sección con ícono, subtítulo opcional y contador a la derecha. */
@Composable
fun EncabezadoSeccion(
    titulo: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    subtitulo: String? = null,
    cantidad: Int? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconoBurbuja(icono = icono, color = color)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitulo != null) {
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (cantidad != null) {
            Surface(
                shape = CircleShape,
                color = if (cantidad > 0) color.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = cantidad.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (cantidad > 0) color else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
    }
}

/** Dato con ícono: etiqueta pequeña arriba y valor debajo. */
@Composable
fun FilaDato(
    etiqueta: String,
    valor: String,
    icono: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconoBurbuja(icono = icono, tamano = 34.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valor.ifBlank { "—" },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** Línea de texto con un ícono pequeño al comienzo (lugar, fecha, responsable...). */
@Composable
fun FilaIcono(
    icono: ImageVector,
    texto: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Estado vacío. En versión [compacto] es una línea dentro de una tarjeta;
 * en la versión grande ocupa el centro de la pantalla e invita a actuar.
 */
@Composable
fun EstadoVacio(
    texto: String,
    modifier: Modifier = Modifier,
    icono: ImageVector = Icons.Default.CheckCircle,
    titulo: String? = null,
    compacto: Boolean = true,
    accion: (@Composable () -> Unit)? = null
) {
    if (compacto) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconoBurbuja(icono = icono, tamano = 72.dp)
            Spacer(Modifier.height(4.dp))
            if (titulo != null) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (accion != null) {
                Spacer(Modifier.height(4.dp))
                accion()
            }
        }
    }
}
