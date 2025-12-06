package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mx.edu.utng.mrs.mycomunidad.presentacion.componentes.TarjetaReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelMisReportes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMisReportes(
    onNavegarAtras: () -> Unit,
    onNavegarACrearReporte: () -> Unit,
    onNavegarADetalleReporte: (String) -> Unit,
    onNavegarAEditarReporte: (String) -> Unit,
    viewModel: ViewModelMisReportes = hiltViewModel()
) {
    val misReportes by viewModel.misReportes.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) { viewModel.cargarMisReportes() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Mis Reportes ${if (misReportes.isNotEmpty()) "(${misReportes.size})" else ""}")
                },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.recargarReportes() }, enabled = !estaCargando) {
                        if (estaCargando) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavegarACrearReporte) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Reporte")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            error?.let { mensajeError ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Error", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = mensajeError, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { viewModel.limpiarError() }) { Text("Cerrar") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = { viewModel.recargarReportes() }) { Text("Reintentar") }
                        }
                    }
                }
            }

            when {
                estaCargando -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            CircularProgressIndicator()
                            Text("Cargando mis reportes...")
                            Text("Buscando reportes para el usuario...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                misReportes.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Icon(Icons.Default.Person, contentDescription = "Sin reportes", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("No has creado reportes aún", style = MaterialTheme.typography.titleMedium)
                            Text("Presiona el botón + para crear tu primer reporte", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = onNavegarACrearReporte) { Text("Crear Primer Reporte") }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("O presiona el botón ↻ para recargar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                else -> {
                    val reportesPendientes = misReportes.count { it.estado == mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte.PENDIENTE }
                    val reportesAprobados = misReportes.count { it.estado == mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte.APROBADO }
                    val reportesRechazados = misReportes.count { it.estado == mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte.RECHAZADO }
                    val reportesResueltos = misReportes.count { it.estado == mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte.RESUELTO }

                    Column {
                        Card(modifier = Modifier.fillMaxWidth().padding(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Resumen de mis reportes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    InfoChip("Total", misReportes.size.toString())
                                    InfoChip("Pendientes", reportesPendientes.toString())
                                    InfoChip("Aprobados", reportesAprobados.toString())
                                    InfoChip("Resueltos", reportesResueltos.toString())
                                }
                                if (reportesRechazados > 0) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    InfoChip("Rechazados", reportesRechazados.toString(), isError = true)
                                }
                            }
                        }

                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(misReportes, key = { it.id }) { reporte ->
                                TarjetaReporte(
                                    reporte = reporte,
                                    onClic = { onNavegarADetalleReporte(reporte.id) },
                                    onMeGusta = { viewModel.alternarMeGusta(reporte.id) },
                                    onComentar = { onNavegarADetalleReporte(reporte.id) },
                                    estaLiked = reporte.meGustas.contains(viewModel.obtenerUsuarioActualId()),
                                    puedeEditar = reporte.usuarioId == viewModel.obtenerUsuarioActualId(),
                                    onEditar = { onNavegarAEditarReporte(reporte.id) },
                                    onEliminar = { viewModel.eliminarReporte(reporte.id) },
                                    usuarioActualId = viewModel.obtenerUsuarioActualId()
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
fun InfoChip(texto: String, valor: String, isError: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(texto, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
    }
}
