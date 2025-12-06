package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas.administrador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelAdministrador
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaValidacionReportes(
    onNavegarAtras: () -> Unit,
    onNavegarADetalleReporte: (String) -> Unit,
    viewModel: ViewModelAdministrador = hiltViewModel()
) {
    val reportesPendientes by viewModel.reportesPendientes.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()
    val mensajeExito by viewModel.mensajeExito.collectAsState()

    LaunchedEffect(Unit) { viewModel.cargarReportesPendientes() }
    LaunchedEffect(Unit) {
        viewModel.limpiarError()
        viewModel.limpiarMensajeExito()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Validar Reportes") },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValores ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValores)) {
            if (!mensajeExito.isNullOrEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50).copy(alpha = 0.1f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "✅ $mensajeExito", color = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.limpiarMensajeExito() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color(0xFF2E7D32))
                        }
                    }
                }
            }

            if (!mensajeError.isNullOrEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "❌ $mensajeError", color = Color.Red, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.limpiarError() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.Red)
                        }
                    }
                }
            }

            if (estaCargando && reportesPendientes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Cargando reportes...")
                    }
                }
            } else if (reportesPendientes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Check, contentDescription = "Sin reportes", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No hay reportes pendientes", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                        Text(
                            "Todos los reportes han sido revisados y aprobados",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(reportesPendientes) { reporte ->
                        TarjetaValidacionReporte(reporte, { onNavegarADetalleReporte(reporte.id) }, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaValidacionReporte(
    reporte: mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte,
    onVerDetalles: () -> Unit,
    viewModel: ViewModelAdministrador
) {
    var estaProcesandoAprobar by remember { mutableStateOf(false) }
    var estaProcesandoRechazar by remember { mutableStateOf(false) }

    if (estaProcesandoAprobar) {
        LaunchedEffect(Unit) {
            try { viewModel.aprobarReporte(reporte.id) } finally { estaProcesandoAprobar = false }
        }
    }

    if (estaProcesandoRechazar) {
        LaunchedEffect(Unit) {
            try { viewModel.rechazarReporte(reporte.id) } finally { estaProcesandoRechazar = false }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(reporte.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    text = when (reporte.tipo) {
                        TipoReporte.BACHE -> "Bache"
                        TipoReporte.ALUMBRADO -> "Alumbrado"
                        TipoReporte.BASURA -> "Basura"
                        TipoReporte.AGUA -> "Agua"
                        TipoReporte.OTRO -> "Otro"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clip(RoundedCornerShape(4.dp))
                        .background(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(reporte.descripcion, style = MaterialTheme.typography.bodyMedium, maxLines = 3)
            Spacer(modifier = Modifier.height(12.dp))

            // ✅ PARA ADMINISTRADOR: Mostrar toda la información
            Column {
                InfoItem("Usuario:", reporte.usuarioNombre)
                InfoItem("Email:", reporte.usuarioEmail)
                InfoItem("ID Usuario:", reporte.usuarioId.take(8) + "...")
                InfoItem(
                    "Ubicación:",
                    if (reporte.latitud != 0.0 && reporte.longitud != 0.0) {
                        "Lat: ${"%.4f".format(reporte.latitud)}, Lng: ${"%.4f".format(reporte.longitud)}"
                    } else { "No especificada" }
                )
                InfoItem("Fecha:", formatearFecha(reporte.fechaCreacion))
                InfoItem("Gravedad:", reporte.gravedad)
                InfoItem("Imágenes:", "${reporte.imagenUrls.size} imagen(es)")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onVerDetalles,
                    modifier = Modifier.weight(1f),
                    enabled = !estaProcesandoAprobar && !estaProcesandoRechazar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Visibility, contentDescription = "Ver detalles", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Detalles")
                    }
                }

                Button(
                    onClick = { estaProcesandoRechazar = true },
                    modifier = Modifier.weight(1f),
                    enabled = !estaProcesandoAprobar && !estaProcesandoRechazar,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (estaProcesandoRechazar) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Close, contentDescription = "Rechazar", modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rechazar")
                    }
                }

                Button(
                    onClick = { estaProcesandoAprobar = true },
                    modifier = Modifier.weight(1f),
                    enabled = !estaProcesandoAprobar && !estaProcesandoRechazar
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (estaProcesandoAprobar) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Check, contentDescription = "Aprobar", modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Aprobar")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoItem(etiqueta: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

private fun formatearFecha(tiempoMillis: Long): String {
    val fecha = Date(tiempoMillis)
    val formateador = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return formateador.format(fecha)
}