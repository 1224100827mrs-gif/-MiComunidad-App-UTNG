package mx.edu.utng.mrs.mycomunidad.presentacion.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Comentario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.tema.customColors
import mx.edu.utng.mrs.mycomunidad.utilidades.FormateadorTiempo.obtenerTiempoTranscurrido

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaReporte(
    reporte: Reporte,
    onClic: () -> Unit,
    onMeGusta: () -> Unit,
    onComentar: () -> Unit,
    estaLiked: Boolean = false,
    puedeEditar: Boolean = false,
    onEditar: () -> Unit = {},
    onEliminar: () -> Unit = {},
    usuarioActualId: String? = null,
    esAdmin: Boolean = false
) {
    Card(
        onClick = onClic,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reporte.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface
                )
                BadgeEstado(estado = reporte.estado)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = reporte.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Ubicación",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (reporte.latitud != 0.0 && reporte.longitud != 0.0) {
                        "📍 ${"%.4f".format(reporte.latitud)}, ${"%.4f".format(reporte.longitud)}"
                    } else {
                        "📍 Ubicación no especificada"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            BadgeTipoReporte(tipo = reporte.tipo)

            if (reporte.comentarios.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                ComentariosSection(
                    comentarios = reporte.comentarios,
                    usuarioActualId = usuarioActualId,
                    esAdmin = esAdmin,
                    onEditarComentario = { comentarioId, nuevoContenido -> },
                    onEliminarComentario = { comentarioId -> }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "👤 ${reporte.usuarioNombre}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "🕒 ${obtenerTiempoTranscurrido(reporte.fechaCreacion)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onMeGusta,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (estaLiked) Icons.Default.Favorite
                            else Icons.Default.FavoriteBorder,
                            contentDescription = if (estaLiked) "Quitar me gusta"
                            else "Dar me gusta",
                            tint = if (estaLiked) MaterialTheme.customColors.Error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = onComentar,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Comentar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (puedeEditar || esAdmin) {
                        Spacer(modifier = Modifier.width(4.dp))
                        MenuOpcionesReporte(
                            puedeEditar = puedeEditar,
                            puedeEliminar = puedeEditar || esAdmin,
                            onEditar = onEditar,
                            onEliminar = onEliminar
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${reporte.meGustas.size} 👍 • ${reporte.comentarios.size} 💬",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ComentariosSection(
    comentarios: List<Comentario>,
    usuarioActualId: String?,
    esAdmin: Boolean = false,
    onEditarComentario: (String, String) -> Unit,
    onEliminarComentario: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Comentarios (${comentarios.size})",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        comentarios.take(2).forEach { comentario ->
            ComentarioItem(
                comentario = comentario,
                usuarioActualId = usuarioActualId,
                esAdmin = esAdmin,
                onEditarComentario = onEditarComentario,
                onEliminarComentario = onEliminarComentario
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (comentarios.size > 2) {
            Text(
                text = "+ ${comentarios.size - 2} comentarios más...",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun ComentarioItem(
    comentario: Comentario,
    usuarioActualId: String?,
    esAdmin: Boolean = false,
    onEditarComentario: (String, String) -> Unit,
    onEliminarComentario: (String) -> Unit
) {
    val puedeEditarComentario = comentario.usuarioId == usuarioActualId
    val puedeEliminarComentario = comentario.usuarioId == usuarioActualId || esAdmin

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = comentario.usuarioNombre,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (puedeEditarComentario || puedeEliminarComentario) {
                    MenuOpcionesComentario(
                        puedeEditar = puedeEditarComentario,
                        puedeEliminar = puedeEliminarComentario,
                        onEditar = { onEditarComentario(comentario.id, comentario.texto) },
                        onEliminar = { onEliminarComentario(comentario.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = comentario.texto,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = obtenerTiempoTranscurrido(comentario.fecha),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (comentario.editado) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "✏️ Editado",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun MenuOpcionesReporte(
    puedeEditar: Boolean,
    puedeEliminar: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var mostrarMenu by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { mostrarMenu = true },
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Opciones",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(
            expanded = mostrarMenu,
            onDismissRequest = { mostrarMenu = false }
        ) {
            if (puedeEditar) {
                DropdownMenuItem(
                    text = { Text("Editar") },
                    onClick = {
                        onEditar()
                        mostrarMenu = false
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                )
            }

            if (puedeEliminar) {
                DropdownMenuItem(
                    text = { Text("Eliminar") },
                    onClick = {
                        onEliminar()
                        mostrarMenu = false
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.customColors.Error
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun MenuOpcionesComentario(
    puedeEditar: Boolean,
    puedeEliminar: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var mostrarMenu by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = { mostrarMenu = true },
            modifier = Modifier.size(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Opciones comentario",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = mostrarMenu,
            onDismissRequest = { mostrarMenu = false }
        ) {
            if (puedeEditar) {
                DropdownMenuItem(
                    text = { Text("Editar") },
                    onClick = {
                        onEditar()
                        mostrarMenu = false
                    }
                )
            }

            if (puedeEliminar) {
                DropdownMenuItem(
                    text = { Text("Eliminar") },
                    onClick = {
                        onEliminar()
                        mostrarMenu = false
                    }
                )
            }
        }
    }
}

@Composable
fun BadgeEstado(estado: EstadoReporte) {
    val configuracionEstado = when (estado) {
        EstadoReporte.PENDIENTE -> Triple(
            MaterialTheme.customColors.Pending.copy(alpha = 0.1f),
            MaterialTheme.customColors.Pending,
            "Pendiente"
        )
        EstadoReporte.APROBADO -> Triple(
            MaterialTheme.customColors.Approved.copy(alpha = 0.1f),
            MaterialTheme.customColors.Approved,
            "Aprobado"
        )
        EstadoReporte.RECHAZADO -> Triple(
            MaterialTheme.customColors.Rejected.copy(alpha = 0.1f),
            MaterialTheme.customColors.Rejected,
            "Rechazado"
        )
        EstadoReporte.RESUELTO -> Triple(
            MaterialTheme.customColors.Resolved.copy(alpha = 0.1f),
            MaterialTheme.customColors.Resolved,
            "Resuelto"
        )
    }

    val colorFondo = configuracionEstado.first
    val colorTexto = configuracionEstado.second
    val texto = configuracionEstado.third

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colorFondo)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = colorTexto
        )
    }
}

@Composable
fun BadgeTipoReporte(tipo: TipoReporte) {
    val configuracionTipo = when (tipo) {
        TipoReporte.BACHE -> Triple(
            MaterialTheme.customColors.Bache.copy(alpha = 0.1f),
            MaterialTheme.customColors.Bache,
            "Bache"
        )
        TipoReporte.ALUMBRADO -> Triple(
            MaterialTheme.customColors.Alumbrado.copy(alpha = 0.1f),
            MaterialTheme.customColors.Alumbrado,
            "Alumbrado"
        )
        TipoReporte.BASURA -> Triple(
            MaterialTheme.customColors.Basura.copy(alpha = 0.1f),
            MaterialTheme.customColors.Basura,
            "Basura"
        )
        TipoReporte.AGUA -> Triple(
            MaterialTheme.customColors.Agua.copy(alpha = 0.1f),
            MaterialTheme.customColors.Agua,
            "Agua"
        )
        TipoReporte.OTRO -> Triple(
            MaterialTheme.customColors.Otro.copy(alpha = 0.1f),
            MaterialTheme.customColors.Otro,
            "Otro"
        )
    }

    val colorFondo = configuracionTipo.first
    val colorTexto = configuracionTipo.second
    val texto = configuracionTipo.third

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colorFondo)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = colorTexto
        )
    }
}
