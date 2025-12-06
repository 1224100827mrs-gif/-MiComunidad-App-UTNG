package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Comentario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.RolUsuario
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelAutenticacion
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelComentarios
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelDetalleReporte
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleReporte(
    reporteId: String,
    onNavegarAtras: () -> Unit,
    onNavegarAEditarReporte: (String) -> Unit = {},
    viewModel: ViewModelDetalleReporte = hiltViewModel(),
    viewModelComentarios: ViewModelComentarios = hiltViewModel(),
    viewModelAutenticacion: ViewModelAutenticacion = hiltViewModel()
) {
    val estadoUI by viewModel.estadoUI.collectAsStateWithLifecycle()
    val cantidadComentarios by viewModel.cantidadComentarios.collectAsStateWithLifecycle()

    val comentarios by viewModelComentarios.comentarios.collectAsStateWithLifecycle()
    val estadoUIComentarios by viewModelComentarios.estadoUI.collectAsStateWithLifecycle()
    val mensajeErrorComentarios by viewModelComentarios.mensajeError.collectAsStateWithLifecycle()

    val usuarioActual by viewModelAutenticacion.usuarioActual.collectAsStateWithLifecycle()
    val usuarioId = usuarioActual?.id ?: ""
    val esAdmin = usuarioActual?.rol == RolUsuario.ADMINISTRADOR

    var reporteCargado by remember { mutableStateOf<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte?>(null) }
    var puedeEditarReporte by remember { mutableStateOf(false) }

    LaunchedEffect(reporteId) {
        viewModel.cargarReporte(reporteId)
        viewModelComentarios.cargarComentarios(reporteId)
    }

    LaunchedEffect(estadoUI) {
        if (estadoUI is ViewModelDetalleReporte.EstadoUI.Exito) {
            val reporte = (estadoUI as ViewModelDetalleReporte.EstadoUI.Exito).reporte
            reporteCargado = reporte
            puedeEditarReporte = reporte.usuarioId == usuarioId || esAdmin
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Reporte") },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    if (puedeEditarReporte) {
                        IconButton(
                            onClick = { onNavegarAEditarReporte(reporteId) }
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar Reporte")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        when (estadoUI) {
            is ViewModelDetalleReporte.EstadoUI.Cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Cargando reporte...")
                    }
                }
            }
            is ViewModelDetalleReporte.EstadoUI.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = "Error",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = (estadoUI as ViewModelDetalleReporte.EstadoUI.Error).mensaje,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Button(onClick = { viewModel.cargarReporte(reporteId) }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
            is ViewModelDetalleReporte.EstadoUI.Exito -> {
                val reporte = (estadoUI as ViewModelDetalleReporte.EstadoUI.Exito).reporte
                ContenidoDetalleReporteCompleto(
                    reporte = reporte,
                    comentarios = comentarios,
                    cantidadComentarios = cantidadComentarios,
                    estadoUIComentarios = estadoUIComentarios,
                    mensajeErrorComentarios = mensajeErrorComentarios,
                    onAgregarComentario = { texto ->
                        viewModelComentarios.agregarComentario(reporteId, texto)
                    },
                    onEliminarComentario = { comentarioId, comentarioUsuarioId ->
                        viewModelComentarios.eliminarComentario(
                            reporteId,
                            comentarioId,
                            usuarioId,
                            esAdmin
                        )
                    },
                    onLimpiarError = {
                        viewModelComentarios.limpiarError()
                    },
                    usuarioActualId = usuarioId,
                    esUsuarioAdmin = esAdmin,
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
fun ContenidoDetalleReporteCompleto(
    reporte: mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte,
    comentarios: List<Comentario>,
    cantidadComentarios: Int,
    estadoUIComentarios: ViewModelComentarios.EstadoUI,
    mensajeErrorComentarios: String?,
    onAgregarComentario: (String) -> Unit,
    onEliminarComentario: (String, String) -> Unit,
    onLimpiarError: () -> Unit,
    usuarioActualId: String,
    esUsuarioAdmin: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
    ) {
        // Sección de información del reporte
        ContenidoDetalleReporteBasico(
            reporte = reporte,
            cantidadComentarios = cantidadComentarios,
            esUsuarioAdmin = esUsuarioAdmin
        )

        // Sección de comentarios
        SeccionComentarios(
            comentarios = comentarios,
            cantidadComentarios = cantidadComentarios,
            estadoUI = estadoUIComentarios,
            mensajeError = mensajeErrorComentarios,
            onAgregarComentario = onAgregarComentario,
            onEliminarComentario = onEliminarComentario,
            onLimpiarError = onLimpiarError,
            usuarioActualId = usuarioActualId,
            esUsuarioAdmin = esUsuarioAdmin,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun ContenidoDetalleReporteBasico(
    reporte: mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte,
    cantidadComentarios: Int,
    esUsuarioAdmin: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado con título y estado
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = reporte.titulo,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    BadgeEstado(estado = reporte.estado)
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Contador de interacciones
                Row {
                    Text(
                        text = "${reporte.meGustas.size} 👍 • $cantidadComentarios 💬",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Descripción",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = reporte.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Información del Reporte",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                InfoItem(
                    icono = Icons.Default.Category,
                    titulo = "Tipo de problema",
                    valor = when (reporte.tipo) {
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.BACHE -> "Bache"
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.ALUMBRADO -> "Alumbrado público"
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.BASURA -> "Basura acumulada"
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.AGUA -> "Problema de agua"
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.OTRO -> "Otro"
                    }
                )
                InfoItem(
                    icono = Icons.Default.Warning,
                    titulo = "Gravedad",
                    valor = reporte.gravedad
                )
                InfoItem(
                    icono = Icons.Default.DateRange,
                    titulo = "Fecha de reporte",
                    valor = formatearFecha(reporte.fechaCreacion)
                )
                InfoItem(
                    icono = Icons.Default.LocationOn,
                    titulo = "Ubicación",
                    valor = "Lat: ${"%.6f".format(reporte.latitud)}, Lng: ${"%.6f".format(reporte.longitud)}"
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Reportado por",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (esUsuarioAdmin) {
                    // ✅ PARA ADMINISTRADOR: Mostrar nombre, email e ID
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = reporte.usuarioNombre.ifBlank { "Usuario anónimo" },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = reporte.usuarioEmail.ifBlank { "Sin email" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "ID: ${reporte.usuarioId.take(8)}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    // ✅ PARA USUARIO NORMAL: Mostrar solo el nombre
                    Text(
                        text = reporte.usuarioNombre.ifBlank { "Usuario anónimo" },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        if (reporte.imagenUrls.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Imágenes del reporte (${reporte.imagenUrls.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(reporte.imagenUrls) { imagenUrl ->
                            Card(
                                modifier = Modifier
                                    .size(220.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                AsyncImage(
                                    model = imagenUrl,
                                    contentDescription = "Imagen del reporte",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeccionComentarios(
    comentarios: List<Comentario>,
    cantidadComentarios: Int,
    estadoUI: ViewModelComentarios.EstadoUI,
    mensajeError: String?,
    onAgregarComentario: (String) -> Unit,
    onEliminarComentario: (String, String) -> Unit,
    onLimpiarError: () -> Unit,
    usuarioActualId: String,
    esUsuarioAdmin: Boolean,
    modifier: Modifier = Modifier
) {
    var textoComentario by remember { mutableStateOf("") }
    var estaEnviando by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Comentarios ($cantidadComentarios)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // Input para nuevo comentario
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = textoComentario,
                    onValueChange = { textoComentario = it },
                    label = { Text("Escribe un comentario...") },
                    placeholder = { Text("Comparte tu opinión o información adicional...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    maxLines = 4,
                    singleLine = false,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (textoComentario.isNotBlank()) {
                            estaEnviando = true
                            onAgregarComentario(textoComentario)
                            textoComentario = ""
                            estaEnviando = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = textoComentario.isNotBlank() && !estaEnviando
                ) {
                    if (estaEnviando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enviando...")
                    } else {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "Enviar comentario",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enviar Comentario")
                    }
                }
            }
        }

        // Mostrar errores
        mensajeError?.let { error ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onLimpiarError
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Lista de comentarios
        when {
            estadoUI is ViewModelComentarios.EstadoUI.Cargando && comentarios.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            "Cargando comentarios...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            comentarios.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Comment,
                            contentDescription = "Sin comentarios",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "No hay comentarios aún",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Sé el primero en comentar",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            else -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    comentarios.forEach { comentario ->
                        TarjetaComentario(
                            comentario = comentario,
                            usuarioActualId = usuarioActualId,
                            esUsuarioAdmin = esUsuarioAdmin,
                            onEliminarComentario = onEliminarComentario
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaComentario(
    comentario: Comentario,
    usuarioActualId: String,
    esUsuarioAdmin: Boolean,
    onEliminarComentario: (String, String) -> Unit
) {
    var mostrarDialogoEliminar by remember { mutableStateOf(false) }

    val puedeEliminar = comentario.usuarioId == usuarioActualId || esUsuarioAdmin

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = comentario.texto,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Por: ${comentario.usuarioNombre}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = formatearFechaComentario(comentario.fecha),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (comentario.editado) {
                        Text(
                            text = "• editado",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (puedeEliminar) {
                    IconButton(
                        onClick = { mostrarDialogoEliminar = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar comentario",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (mostrarDialogoEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminar = false },
            title = { Text("Eliminar comentario") },
            text = {
                Text(
                    if (esUsuarioAdmin && comentario.usuarioId != usuarioActualId) {
                        "¿Estás seguro de que quieres eliminar este comentario como administrador?"
                    } else {
                        "¿Estás seguro de que quieres eliminar tu comentario?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminarComentario(comentario.id, comentario.usuarioId)
                        mostrarDialogoEliminar = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarDialogoEliminar = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgeEstado(estado: EstadoReporte) {
    val (color, texto) = when (estado) {
        EstadoReporte.PENDIENTE -> Color(0xFFFFA000) to "Pendiente"
        EstadoReporte.APROBADO -> Color(0xFF4CAF50) to "Aprobado"
        EstadoReporte.RECHAZADO -> Color(0xFFF44336) to "Rechazado"
        EstadoReporte.RESUELTO -> Color(0xFF2196F3) to "Resuelto"
    }

    Badge(
        containerColor = color,
        contentColor = Color.White
    ) {
        Text(text = texto)
    }
}

@Composable
fun InfoItem(
    icono: ImageVector,
    titulo: String,
    valor: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = titulo,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun formatearFecha(tiempoMillis: Long): String {
    val fecha = Date(tiempoMillis)
    val formateador = SimpleDateFormat("dd/MM/yyyy 'a las' HH:mm", Locale.getDefault())
    return formateador.format(fecha)
}

private fun formatearFechaComentario(tiempoMillis: Long): String {
    val fecha = Date(tiempoMillis)
    val formateador = SimpleDateFormat("dd/MM/yy 'a las' HH:mm", Locale.getDefault())
    return formateador.format(fecha)
}