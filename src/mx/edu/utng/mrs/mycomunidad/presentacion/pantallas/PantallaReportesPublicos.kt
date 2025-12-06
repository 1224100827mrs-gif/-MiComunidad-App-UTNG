package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelReportesPublicos
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaReportesPublicos(
    onNavegarAtras: () -> Unit,
    viewModel: ViewModelReportesPublicos = hiltViewModel()
) {
    val reportes by viewModel.reportesPublicos.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarReportesPublicos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportes Públicos") },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Implementar búsqueda */ }) {
                        Icon(Icons.Default.Search, "Buscar")
                    }
                }
            )
        }
    ) { padding ->
        if (estaCargando) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (reportes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay reportes públicos disponibles")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reportes) { reporte ->
                    TarjetaReportePublico(reporte = reporte)
                }
            }
        }
    }
}

@Composable
fun TarjetaReportePublico(reporte: mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = reporte.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                BadgeEstado(estado = reporte.estado)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = reporte.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tipo: ${when (reporte.tipo) {
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.BACHE -> "Bache"
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.ALUMBRADO -> "Alumbrado"
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.BASURA -> "Basura"
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.AGUA -> "Agua"
                        mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte.OTRO -> "Otro"
                    }}",
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = "Gravedad: ${reporte.gravedad}",
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ✅ SOLO NOMBRE DEL USUARIO PARA PÚBLICO
            Text(
                text = "Reportado por: ${reporte.usuarioNombre.ifBlank { "Usuario anónimo" }}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Fecha: ${formatearFechaSimple(reporte.fechaCreacion)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Función auxiliar para formatear fecha
private fun formatearFechaSimple(tiempoMillis: Long): String {
    val fecha = Date(tiempoMillis)
    val formateador = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formateador.format(fecha)
}