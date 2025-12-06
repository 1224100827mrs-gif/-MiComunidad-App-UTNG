package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelEditarReporte

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEditarReporte(
    reporteId: String,
    onNavegarAtras: () -> Unit,
    onEdicionCompletada: () -> Unit,
    viewModel: ViewModelEditarReporte = hiltViewModel()
) {
    val reporte by viewModel.reporte.collectAsStateWithLifecycle()
    val estaCargando by viewModel.estaCargando.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val edicionExitosa by viewModel.edicionExitosa.collectAsStateWithLifecycle()

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf(mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.OTRO) }
    var gravedadSeleccionada by remember { mutableStateOf("Media") }

    LaunchedEffect(reporteId) { viewModel.cargarReporte(reporteId) }

    LaunchedEffect(reporte) {
        reporte?.let {
            titulo = it.titulo
            descripcion = it.descripcion
            tipoSeleccionado = it.tipo
            gravedadSeleccionada = it.gravedad
        }
    }

    LaunchedEffect(edicionExitosa) {
        if (edicionExitosa) onEdicionCompletada()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Reporte") },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    if (reporte != null) {
                        IconButton(
                            onClick = {
                                viewModel.editarReporte(
                                    reporteId = reporteId,
                                    titulo = titulo,
                                    descripcion = descripcion,
                                    tipo = tipoSeleccionado,
                                    gravedad = gravedadSeleccionada,
                                    latitud = reporte!!.latitud,
                                    longitud = reporte!!.longitud
                                )
                            },
                            enabled = !estaCargando && titulo.isNotBlank() && descripcion.isNotBlank()
                        ) {
                            if (estaCargando) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Save, contentDescription = "Guardar")
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when {
                estaCargando && reporte == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                reporte == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No se pudo cargar el reporte")
                    }
                }

                else -> {
                    error?.let { mensajeError ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = mensajeError, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Información actual del reporte",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Estado: ${reporte!!.estado}")
                            Text("Fecha creación: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(reporte!!.fechaCreacion))}")
                            Text("Ubicación: ${"%.6f".format(reporte!!.latitud)}, ${"%.6f".format(reporte!!.longitud)}")
                        }
                    }

                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título del reporte *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = titulo.isBlank()
                    )

                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción detallada *") },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        singleLine = false,
                        maxLines = 5,
                        isError = descripcion.isBlank()
                    )

                    Text("Tipo de problema:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.entries.forEach { tipo ->
                            Row(
                                modifier = Modifier.fillMaxWidth().selectable(selected = tipoSeleccionado == tipo, onClick = { tipoSeleccionado = tipo }).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = tipoSeleccionado == tipo, onClick = null)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = when (tipo) {
                                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.BACHE -> "Bache"
                                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.ALUMBRADO -> "Alumbrado público"
                                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.BASURA -> "Basura acumulada"
                                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.AGUA -> "Problema de agua"
                                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.OTRO -> "Otro"
                                    },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Text("Nivel de gravedad:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Baja", "Media", "Alta", "Urgente").forEach { gravedad ->
                            FilterChip(
                                selected = gravedadSeleccionada == gravedad,
                                onClick = { gravedadSeleccionada = gravedad },
                                label = { Text(gravedad) }
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "⚠️ Información importante",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "• Solo puedes editar reportes que te pertenecen\n" +
                                        "• No puedes cambiar el estado del reporte\n" +
                                        "• La ubicación no se puede modificar",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
