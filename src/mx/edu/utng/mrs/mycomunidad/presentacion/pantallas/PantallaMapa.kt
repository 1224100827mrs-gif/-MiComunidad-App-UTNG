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
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelMapa

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMapa(
    onNavegarAtras: () -> Unit,
    onNavegarADetalleReporte: (String) -> Unit,
    viewModel: ViewModelMapa = hiltViewModel()
) {
    val reportes by viewModel.reportes.collectAsState()
    val ubicacionActual by viewModel.ubicacionActual.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()

    val doloresHidalgo = LatLng(21.156100, -100.934200)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(doloresHidalgo, 14f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mapa de Reportes") },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        },
        floatingActionButton = {
            if (ubicacionActual != null) {
                FloatingActionButton(
                    onClick = {
                        ubicacionActual?.let { ubicacion ->
                            cameraPositionState.position = CameraPosition.fromLatLngZoom(
                                LatLng(ubicacion.latitude, ubicacion.longitude), 15f
                            )
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Mi ubicación")
                }
            }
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
                    mapType = MapType.NORMAL,
                    isMyLocationEnabled = true
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    myLocationButtonEnabled = false,
                    compassEnabled = true
                )
            ) {
                Marker(
                    state = MarkerState(position = doloresHidalgo),
                    title = "Dolores Hidalgo, Gto.",
                    snippet = "Cuna de la Independencia Nacional",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)
                )

                // Marcadores de reportes
                reportes.forEach { reporte ->
                    if (reporte.estado == EstadoReporte.APROBADO || reporte.estado == EstadoReporte.RESUELTO) {
                        Marker(
                            state = MarkerState(
                                position = LatLng(reporte.latitud, reporte.longitud)
                            ),
                            title = reporte.titulo,
                            snippet = "Tipo: ${reporte.tipo.name} • Estado: ${reporte.estado.name}",
                            icon = BitmapDescriptorFactory.defaultMarker(
                                obtenerColorPorTipo(reporte.tipo)
                            ),
                            onClick = {

                                onNavegarADetalleReporte(reporte.id)
                                true
                            }
                        )
                    }
                }

                // Marcador de ubicación actual si está disponible
                ubicacionActual?.let { ubicacion ->
                    Marker(
                        state = MarkerState(
                            position = LatLng(ubicacion.latitude, ubicacion.longitude)
                        ),
                        title = "Mi ubicación",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)
                    )
                }
            }

            // Leyenda de colores
            LeyendaMapa(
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
        }
    }
}

@Composable
fun LeyendaMapa(modifier: Modifier = Modifier) {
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
            LeyendaItem("Baches", Color(0xFFF44336))
            LeyendaItem("Alumbrado", Color(0xFFFFC107))
            LeyendaItem("Basura", Color(0xFF4CAF50))
            LeyendaItem("Agua", Color(0xFF2196F3))
            LeyendaItem("Otros", Color(0xFFFF9800))
        }
    }
}

@Composable
fun LeyendaItem(tipo: String, color: Color) {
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
        Text(
            text = tipo,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

private fun obtenerColorPorTipo(tipo: TipoReporte): Float {
    return when (tipo) {
        TipoReporte.BACHE -> BitmapDescriptorFactory.HUE_RED
        TipoReporte.ALUMBRADO -> BitmapDescriptorFactory.HUE_YELLOW
        TipoReporte.BASURA -> BitmapDescriptorFactory.HUE_GREEN
        TipoReporte.AGUA -> BitmapDescriptorFactory.HUE_BLUE
        TipoReporte.OTRO -> BitmapDescriptorFactory.HUE_ORANGE
    }
}