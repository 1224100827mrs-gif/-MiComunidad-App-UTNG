package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.android.gms.maps.model.LatLng
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelCrearReporte

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCrearReporte(
    navController: NavController,
    onReporteCreado: () -> Unit,
    onNavegarAtras: () -> Unit,
    viewModel: ViewModelCrearReporte = hiltViewModel()
) {
    val contexto = LocalContext.current
    val estadoUI by viewModel.estadoUI.collectAsStateWithLifecycle()
    val ubicacion by viewModel.ubicacionActual.collectAsStateWithLifecycle()
    val estaObteniendoUbicacion by viewModel.estaObteniendoUbicacion.collectAsStateWithLifecycle()
    val errorUbicacion by viewModel.errorUbicacion.collectAsStateWithLifecycle()

    // Estados locales para la selección de ubicación
    var mostrarSelectorUbicacion by remember { mutableStateOf(false) }
    var ubicacionReporte by remember { mutableStateOf<LatLng?>(null) }

    // Si hay ubicación actual, usarla como predeterminada
    LaunchedEffect(ubicacion) {
        ubicacion?.let { location ->
            if (ubicacionReporte == null) {
                ubicacionReporte = LatLng(location.latitude, location.longitude)
            }
        }
    }

    val seleccionarImagenLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.agregarImagen(it) }
    }

    LaunchedEffect(estadoUI) {
        if (estadoUI is ViewModelCrearReporte.EstadoUI.Exito) {
            onReporteCreado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Reporte") },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    if (viewModel.tieneDatos()) {
                        IconButton(onClick = { viewModel.limpiarFormulario() }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar formulario")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    // Pasar la ubicación seleccionada al ViewModel
                    ubicacionReporte?.let { latLng ->
                        viewModel.establecerUbicacion(latLng.latitude, latLng.longitude)
                    }
                    viewModel.crearReporte()
                },
                icon = { Icon(Icons.Default.Send, contentDescription = "Enviar reporte") },
                text = { Text("Enviar Reporte") },
                modifier = Modifier.padding(16.dp)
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
            // Título del reporte
            OutlinedTextField(
                value = viewModel.titulo,
                onValueChange = { viewModel.actualizarTitulo(it) },
                label = { Text("Título del reporte *") },
                placeholder = { Text("Ej: Bache grande en avenida principal") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = viewModel.mostrarError && viewModel.titulo.isBlank(),
                supportingText = {
                    if (viewModel.mostrarError && viewModel.titulo.isBlank()) Text("El título es requerido")
                    else Text("${viewModel.titulo.length}/100")
                },
                trailingIcon = {
                    if (viewModel.titulo.isNotBlank()) {
                        IconButton(onClick = { viewModel.actualizarTitulo("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                }
            )

            // Descripción
            OutlinedTextField(
                value = viewModel.descripcion,
                onValueChange = { viewModel.actualizarDescripcion(it) },
                label = { Text("Descripción detallada *") },
                placeholder = { Text("Describe el problema con detalle...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                singleLine = false,
                maxLines = 5,
                isError = viewModel.mostrarError && viewModel.descripcion.isBlank(),
                supportingText = {
                    if (viewModel.mostrarError && viewModel.descripcion.isBlank()) Text("La descripción es requerida")
                    else Text("${viewModel.descripcion.length}/500")
                }
            )

            // Tipo de problema
            Text("Tipo de problema:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TipoReporte.entries.forEach { tipo ->
                    TipoReporteItem(
                        tipo = tipo,
                        seleccionado = viewModel.tipoSeleccionado == tipo,
                        onSeleccionar = { viewModel.actualizarTipo(tipo) }
                    )
                }
            }

            // Nivel de gravedad
            Text("Nivel de gravedad:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Baja", "Media", "Alta", "Urgente").forEach { gravedad ->
                    GravedadChip(
                        texto = gravedad,
                        seleccionado = viewModel.gravedadSeleccionada == gravedad,
                        onClick = { viewModel.actualizarGravedad(gravedad) }
                    )
                }
            }

            // SELECCIÓN DE UBICACIÓN (SEGMENTO CORREGIDO)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        mostrarSelectorUbicacion = true
                    },
                colors = CardDefaults.cardColors(
                    containerColor = if (ubicacionReporte != null) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "Ubicación",
                            tint = if (ubicacionReporte != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Ubicación del Reporte *",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (ubicacionReporte != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    if (ubicacionReporte != null) {
                        Text(
                            "Ubicación establecida:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Lat: ${"%.6f".format(ubicacionReporte?.latitude)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Lng: ${"%.6f".format(ubicacionReporte?.longitude)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Toque para cambiar la ubicación",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            "Presione para seleccionar ubicación en el mapa",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Botones para selección de ubicación (alternativos)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.obtenerUbicacionActual() },
                    modifier = Modifier.weight(1f),
                    enabled = !estaObteniendoUbicacion
                ) {
                    if (estaObteniendoUbicacion) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Obteniendo...")
                    } else {
                        Icon(
                            Icons.Default.MyLocation,
                            contentDescription = "Ubicación actual",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Actual")
                    }
                }

                Button(
                    onClick = {
                        mostrarSelectorUbicacion = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Map,
                        contentDescription = "Seleccionar en mapa",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Mapa")
                }

                Button(
                    onClick = {
                        navController.navigate("input_coordenadas") {
                            launchSingleTop = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Ingresar coordenadas",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Manual")
                }
            }

            errorUbicacion?.let { error ->
                Text(
                    error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Imágenes
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Imágenes (opcional)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Puedes agregar hasta 5 imágenes. ${viewModel.imagenes.size}/5",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))

                    if (viewModel.imagenes.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No hay imágenes seleccionadas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(
                                viewModel.imagenes,
                                key = { index, imagen -> "$index-${imagen.hashCode()}" }
                            ) { index, imagenUri ->
                                Box(modifier = Modifier.size(100.dp)) {
                                    AsyncImage(
                                        model = imagenUri,
                                        contentDescription = "Imagen del reporte",
                                        modifier = Modifier
                                            .size(100.dp)
                                            .clip(MaterialTheme.shapes.medium),
                                        contentScale = ContentScale.Crop
                                    )
                                    IconButton(
                                        onClick = { viewModel.eliminarImagen(index) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(24.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Eliminar imagen",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                seleccionarImagenLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            enabled = viewModel.imagenes.size < 5
                        ) {
                            Icon(Icons.Default.Photo, contentDescription = "Seleccionar imagen")
                            Spacer(Modifier.width(8.dp))
                            Text("Agregar Imagen")
                        }

                        if (viewModel.imagenes.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { viewModel.limpiarImagenes() },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Limpiar imágenes")
                                Spacer(Modifier.width(8.dp))
                                Text("Limpiar")
                            }
                        }
                    }

                    if (viewModel.imagenes.size >= 5) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Límite de 5 imágenes alcanzado",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Mostrar errores generales
            if (viewModel.mostrarError) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                        Spacer(Modifier.width(12.dp))
                        Text(
                            viewModel.mensajeError,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                viewModel.mostrarError = false
                                viewModel.mensajeError = ""
                            }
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

            // Estado de carga
            if (estadoUI is ViewModelCrearReporte.EstadoUI.Cargando) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("Creando reporte...")
                    }
                }
            }

            // Estado de éxito
            if (estadoUI is ViewModelCrearReporte.EstadoUI.Exito) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Éxito",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "¡Reporte creado exitosamente!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }

    // Pantalla de selección de ubicación (si se necesita mostrar)
    if (mostrarSelectorUbicacion) {
        PantallaSeleccionUbicacionCompleta(
            navController = navController,
            onUbicacionSeleccionada = { latLng ->
                ubicacionReporte = latLng
                mostrarSelectorUbicacion = false
            },
            onCancelar = {
                mostrarSelectorUbicacion = false
            }
        )
    }
}

@Composable
fun TipoReporteItem(tipo: TipoReporte, seleccionado: Boolean, onSeleccionar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = seleccionado, onClick = onSeleccionar)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = seleccionado, onClick = null)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = when (tipo) {
                    TipoReporte.BACHE -> "Bache"
                    TipoReporte.ALUMBRADO -> "Alumbrado público"
                    TipoReporte.BASURA -> "Basura acumulada"
                    TipoReporte.AGUA -> "Problema de agua"
                    TipoReporte.OTRO -> "Otro"
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = when (tipo) {
                    TipoReporte.BACHE -> "Huecos o daños en el pavimento"
                    TipoReporte.ALUMBRADO -> "Lámparas quemadas o dañadas"
                    TipoReporte.BASURA -> "Basura en vía pública"
                    TipoReporte.AGUA -> "Fugas o falta de agua"
                    TipoReporte.OTRO -> "Otro tipo de problema"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GravedadChip(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    val colors = when (texto) {
        "Baja" -> Color(0xFF4CAF50) to Color(0xFFE8F5E8)
        "Media" -> Color(0xFF2196F3) to Color(0xFFE3F2FD)
        "Alta" -> Color(0xFFFF9800) to Color(0xFFFFF3E0)
        else -> Color(0xFFF44336) to Color(0xFFFFEBEE)
    }
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(text = texto) },
        colors = FilterChipDefaults.filterChipColors(
            selectedLabelColor = colors.first,
            selectedContainerColor = colors.second
        )
    )
}