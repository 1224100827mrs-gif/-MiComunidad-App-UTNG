package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.LatLng
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelSeleccionUbicacion

@SuppressLint("StateFlowValueCalledInComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInputCoordenadas(
    onCoordenadasConfirmadas: (LatLng) -> Unit,
    onCancelar: () -> Unit,
    viewModel: ViewModelSeleccionUbicacion = hiltViewModel()
) {
    var latitud by remember { mutableStateOf("") }
    var longitud by remember { mutableStateOf("") }
    var mostrarError by remember { mutableStateOf(false) }
    val error by viewModel.error.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ingresar Coordenadas Manualmente") },
                navigationIcon = {
                    IconButton(onClick = onCancelar) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            try {
                                val lat = latitud.toDouble()
                                val lng = longitud.toDouble()

                                if (lat in -90.0..90.0 && lng in -180.0..180.0) {
                                    val coordenadas = LatLng(lat, lng)
                                    viewModel.establecerUbicacionManual(lat, lng)
                                    onCoordenadasConfirmadas(coordenadas)
                                } else {
                                    mostrarError = true
                                }
                            } catch (e: NumberFormatException) {
                                mostrarError = true
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Confirmar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Coordenadas para Dolores Hidalgo, Gto.",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Latitud: 21.156100",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Longitud: -100.934200",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Rangos válidos:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "• Latitud: -90° a 90° (ej: 21.156100)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Longitud: -180° a 180° (ej: -100.934200)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Campo Latitud
            OutlinedTextField(
                value = latitud,
                onValueChange = {
                    latitud = it
                    mostrarError = false
                },
                label = { Text("Latitud") },
                placeholder = { Text("Ej: 21.156100") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                isError = mostrarError,
                supportingText = {
                    if (mostrarError) {
                        Text("Latitud inválida. Debe ser entre -90 y 90")
                    }
                }
            )

            // Campo Longitud
            OutlinedTextField(
                value = longitud,
                onValueChange = {
                    longitud = it
                    mostrarError = false
                },
                label = { Text("Longitud") },
                placeholder = { Text("Ej: -100.934200") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                isError = mostrarError,
                supportingText = {
                    if (mostrarError) {
                        Text("Longitud inválida. Debe ser entre -180 y 180")
                    }
                }
            )

            // Botón para usar ubicación actual del dispositivo
            Button(
                onClick = { viewModel.obtenerUbicacionActual(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Usar Mi Ubicación Actual del Dispositivo")
            }

            // Mostrar error del ViewModel
            error?.let { mensajeError ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = mensajeError,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Coordenadas actuales si están disponibles
            viewModel.ubicacionActual.value?.let { ubicacion ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Ubicación actual detectada:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Lat: ${"%.6f".format(ubicacion.latitude)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Lng: ${"%.6f".format(ubicacion.longitude)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                latitud = "%.6f".format(ubicacion.latitude)
                                longitud = "%.6f".format(ubicacion.longitude)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Usar Estas Coordenadas")
                        }
                    }
                }
            }

            // Botón para usar coordenadas de Dolores Hidalgo
            OutlinedButton(
                onClick = {
                    latitud = "21.156100"
                    longitud = "-100.934200"
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Usar Coordenadas de Dolores Hidalgo")
            }
        }
    }
}