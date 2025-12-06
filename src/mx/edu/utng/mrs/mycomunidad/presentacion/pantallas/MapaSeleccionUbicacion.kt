package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelSeleccionUbicacion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSeleccionUbicacionCompleta(
    navController: NavController,
    onUbicacionSeleccionada: (LatLng) -> Unit,
    onCancelar: () -> Unit,
    viewModel: ViewModelSeleccionUbicacion = hiltViewModel()
) {
    val ubicacionSeleccionada by viewModel.ubicacionSeleccionada.collectAsState()
    val ubicacionActual by viewModel.ubicacionActual.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()
    val error by viewModel.error.collectAsState()
    val context = LocalContext.current

    // ¡¡¡¡¡CAMBIÉ ESTO!!!!! Usar Dolores Hidalgo en lugar de Ciudad de México
    val doloresHidalgo = LatLng(21.156100, -100.934200)

    // Inicializar el ViewModel
    LaunchedEffect(Unit) {
        viewModel.inicializarUbicacion(context)
    }

    // Usar Dolores Hidalgo como ubicación predeterminada si no hay nada seleccionado
    LaunchedEffect(Unit) {
        if (ubicacionSeleccionada == null) {
            viewModel.seleccionarUbicacion(doloresHidalgo)
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            ubicacionSeleccionada ?: doloresHidalgo, // Usar Dolores Hidalgo si no hay selección
            15f
        )
    }

    // Variable para el marcador seleccionado - usar Dolores Hidalgo como predeterminado
    var marcadorSeleccionado by remember {
        mutableStateOf(ubicacionSeleccionada ?: doloresHidalgo)
    }

    // Actualizar marcador cuando cambia la ubicación seleccionada
    LaunchedEffect(ubicacionSeleccionada) {
        ubicacionSeleccionada?.let {
            marcadorSeleccionado = it
            cameraPositionState.position = CameraPosition.fromLatLngZoom(it, 15f)
        }
    }

    // Mover cámara a ubicación actual cuando se obtiene
    LaunchedEffect(ubicacionActual) {
        ubicacionActual?.let { location ->
            val nuevaUbicacion = LatLng(location.latitude, location.longitude)
            marcadorSeleccionado = nuevaUbicacion
            viewModel.seleccionarUbicacion(nuevaUbicacion)
            cameraPositionState.position = CameraPosition.fromLatLngZoom(nuevaUbicacion, 17f)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Seleccionar Ubicación del Reporte") },
                navigationIcon = {
                    IconButton(onClick = onCancelar) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Cancelar")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            ubicacionSeleccionada?.let { onUbicacionSeleccionada(it) }
                        },
                        enabled = ubicacionSeleccionada != null
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Confirmar")
                    }
                }
            )
        },
        floatingActionButton = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Botón para usar ubicación actual del dispositivo
                FloatingActionButton(
                    onClick = { viewModel.obtenerUbicacionActual(context) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                ) {
                    if (estaCargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.MyLocation, contentDescription = "Mi ubicación actual")
                    }
                }

                // Botón para input manual
                FloatingActionButton(
                    onClick = {
                        // Navegar a pantalla de input de coordenadas
                        navController.navigate("input_coordenadas") {
                            launchSingleTop = true
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Ingresar coordenadas manualmente")
                }

                // Botón para centrar en Dolores Hidalgo
                FloatingActionButton(
                    onClick = {
                        marcadorSeleccionado = doloresHidalgo
                        viewModel.seleccionarUbicacion(doloresHidalgo)
                        cameraPositionState.position = CameraPosition.fromLatLngZoom(doloresHidalgo, 15f)
                    },
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Home, contentDescription = "Centrar en Dolores Hidalgo")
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
                onMapClick = { nuevaUbicacion ->
                    // Cuando el usuario toca el mapa, guardar esa ubicación
                    marcadorSeleccionado = nuevaUbicacion
                    viewModel.seleccionarUbicacion(nuevaUbicacion)
                },
                properties = MapProperties(
                    mapType = MapType.NORMAL,
                    isMyLocationEnabled = true // Mostrar ubicación del dispositivo
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    compassEnabled = true,
                    mapToolbarEnabled = true,
                    myLocationButtonEnabled = true
                )
            ) {
                // Marcador de ubicación seleccionada
                Marker(
                    state = MarkerState(position = marcadorSeleccionado),
                    title = "Ubicación del reporte",
                    snippet = "Lat: ${"%.6f".format(marcadorSeleccionado.latitude)}, Lng: ${"%.6f".format(marcadorSeleccionado.longitude)}",
                    draggable = true // Permitir arrastrar el marcador
                )

                // Marcador de Dolores Hidalgo (referencia)
                Marker(
                    state = MarkerState(position = doloresHidalgo),
                    title = "Dolores Hidalgo, Gto.",
                    snippet = "Cuna de la Independencia Nacional",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)
                )
            }

            // Panel inferior con información de ubicación
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Ubicación seleccionada:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Latitud: ${"%.6f".format(marcadorSeleccionado.latitude)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Longitud: ${"%.6f".format(marcadorSeleccionado.longitude)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Instrucciones:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "• Toca el mapa para seleccionar ubicación",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Arrastra el marcador rojo para ajustar",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Botón azul: tu ubicación actual",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Botón morado: centrar en Dolores Hidalgo",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Mostrar errores
            error?.let { mensajeError ->
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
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
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = mensajeError,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.limpiarError() }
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
        }
    }
}