package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelMapaPublico

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMapaPublico(
    onNavegarAtras: () -> Unit,
    viewModel: ViewModelMapaPublico = hiltViewModel()
) {
    val reportes by viewModel.reportesPublicos.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()

    // Posición inicial: Dolores Hidalgo
    val doloresHidalgo = LatLng(21.156100, -100.934200)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(doloresHidalgo, 14f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mapa de Reportes - Público") },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Mostrar información */ }) {
                        Icon(Icons.Default.Info, contentDescription = "Información")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    mapType = MapType.NORMAL
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    compassEnabled = true
                )
            ) {
                // Marcador de Dolores Hidalgo
                Marker(
                    state = MarkerState(position = doloresHidalgo),
                    title = "Dolores Hidalgo, Gto.",
                    snippet = "Cuna de la Independencia Nacional",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)
                )

                // Marcadores de reportes públicos (solo aprobados y resueltos)
                reportes.forEach { reporte ->
                    // Asegurarse de que solo mostramos reportes aprobados o resueltos
                    if (reporte.estado == EstadoReporte.APROBADO || reporte.estado == EstadoReporte.RESUELTO) {
                        Marker(
                            state = MarkerState(
                                position = LatLng(reporte.latitud, reporte.longitud)
                            ),
                            title = reporte.titulo,
                            snippet = "Tipo: ${reporte.tipo.name} • Estado: ${reporte.estado.name}",
                            // ¡¡¡¡¡AQUÍ ESTÁ LA SOLUCIÓN!!!!!
                            // Agregar el color según el tipo de reporte
                            icon = BitmapDescriptorFactory.defaultMarker(
                                obtenerColorPorTipoPublico(reporte.tipo)
                            )
                        )
                    }
                }
            }

            // Leyenda
            LeyendaMapaPublico(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            )

            // Indicador de carga
            if (estaCargando) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Información para usuarios no autenticados
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Vista Pública",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Solo se muestran reportes aprobados y resueltos",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Inicia sesión para crear reportes y ver más detalles",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Los colores representan el tipo de problema",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

// Función para obtener el color según el tipo de reporte (VERSIÓN PÚBLICA)
private fun obtenerColorPorTipoPublico(tipo: TipoReporte): Float {
    return when (tipo) {
        TipoReporte.BACHE -> BitmapDescriptorFactory.HUE_RED
        TipoReporte.ALUMBRADO -> BitmapDescriptorFactory.HUE_YELLOW
        TipoReporte.BASURA -> BitmapDescriptorFactory.HUE_GREEN
        TipoReporte.AGUA -> BitmapDescriptorFactory.HUE_BLUE
        TipoReporte.OTRO -> BitmapDescriptorFactory.HUE_ORANGE
    }
}

@Composable
fun LeyendaMapaPublico(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                "Leyenda",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            LeyendaItemPublico("Baches", Color(0xFFF44336), BitmapDescriptorFactory.HUE_RED)
            LeyendaItemPublico("Alumbrado", Color(0xFFFFC107), BitmapDescriptorFactory.HUE_YELLOW)
            LeyendaItemPublico("Basura", Color(0xFF4CAF50), BitmapDescriptorFactory.HUE_GREEN)
            LeyendaItemPublico("Agua", Color(0xFF2196F3), BitmapDescriptorFactory.HUE_BLUE)
            LeyendaItemPublico("Otros", Color(0xFFFF9800), BitmapDescriptorFactory.HUE_ORANGE)

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Estados:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium
            )
            Text("• ✅ Aprobados", style = MaterialTheme.typography.bodySmall)
            Text("• ✅ Resueltos", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun LeyendaItemPublico(tipo: String, color: Color, hue: Float? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = tipo,
                style = MaterialTheme.typography.labelSmall
            )
            hue?.let {
                Text(
                    text = "Color: ${hueToString(it)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

// Función para convertir el valor hue a texto descriptivo
private fun hueToString(hue: Float): String {
    return when (hue) {
        BitmapDescriptorFactory.HUE_RED -> "Rojo"
        BitmapDescriptorFactory.HUE_YELLOW -> "Amarillo"
        BitmapDescriptorFactory.HUE_GREEN -> "Verde"
        BitmapDescriptorFactory.HUE_BLUE -> "Azul"
        BitmapDescriptorFactory.HUE_ORANGE -> "Naranja"
        else -> "Desconocido"
    }
}