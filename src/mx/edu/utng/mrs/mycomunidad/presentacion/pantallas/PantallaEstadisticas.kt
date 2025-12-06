package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.componentes.*
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelEstadisticas
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.EstadoUIEstadisticas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEstadisticas(
    onNavegarAtras: () -> Unit,
    viewModel: ViewModelEstadisticas = hiltViewModel()
) {
    val estadoUI by viewModel.estadoUI.collectAsStateWithLifecycle()
    val estadisticas by viewModel.estadisticas.collectAsStateWithLifecycle()
    val pestanaSeleccionada by viewModel.pestanaSeleccionada.collectAsStateWithLifecycle()
    val filtros by viewModel.filtros.collectAsStateWithLifecycle()
    val mostrarDialogoFiltros by viewModel.mostrarDialogoFiltros.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Estadísticas Avanzadas", style = MaterialTheme.typography.headlineSmall)
                },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.exportarDatos() },
                        enabled = estadoUI !is EstadoUIEstadisticas.Exportando
                    ) {
                        if (estadoUI is EstadoUIEstadisticas.Exportando) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        } else {
                            Icon(Icons.Default.Download, contentDescription = "Exportar datos")
                        }
                    }
                    IconButton(onClick = { viewModel.mostrarDialogoFiltros() }) {
                        if (filtros.tieneFiltros) {
                            BadgedBox(badge = { Badge { Text("!") } }) {
                                Icon(Icons.Default.FilterList, contentDescription = "Filtros")
                            }
                        } else {
                            Icon(Icons.Default.FilterList, contentDescription = "Filtros")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        when (estadoUI) {
            is EstadoUIEstadisticas.Cargando -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Cargando estadísticas...")
                    }
                }
            }
            is EstadoUIEstadisticas.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(Icons.Default.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(64.dp))
                        Text(text = (estadoUI as EstadoUIEstadisticas.Error).mensaje, style = MaterialTheme.typography.bodyLarge)
                        Button(onClick = { viewModel.cargarEstadisticas() }) { Text("Reintentar") }
                    }
                }
            }
            else -> {
                Column(
                    modifier = Modifier.padding(paddingValues).fillMaxSize()
                ) {
                    MetricasPrincipales(estadisticas = estadisticas)
                    Spacer(modifier = Modifier.height(16.dp))
                    PestanasGraficas(
                        pestanaSeleccionada = pestanaSeleccionada,
                        onPestanaCambiada = { viewModel.cambiarPestana(it) },
                        estadisticas = estadisticas,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (mostrarDialogoFiltros) {
            DialogoFiltros(
                filtrosActuales = filtros,
                onFiltrosActualizados = { nuevosFiltros ->
                    viewModel.actualizarFiltros(nuevosFiltros)
                    viewModel.ocultarDialogoFiltros()
                },
                onLimpiarFiltros = {
                    viewModel.limpiarFiltros()
                    viewModel.ocultarDialogoFiltros()
                },
                onCancelar = { viewModel.ocultarDialogoFiltros() }
            )
        }
    }
}

@Composable
fun MetricasPrincipales(estadisticas: mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.Estadisticas) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TarjetaMetrica(
            titulo = "Total",
            valor = estadisticas.totalReportes.toString(),
            icono = Icons.Default.Assignment,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        TarjetaMetrica(
            titulo = "Resueltos",
            valor = "${estadisticas.porcentajeResueltos.toInt()}%",
            icono = Icons.Default.CheckCircle,
            color = Color(0xFF4CAF50),
            modifier = Modifier.weight(1f)
        )
        TarjetaMetrica(
            titulo = "Pendientes",
            valor = estadisticas.reportesPendientes.toString(),
            icono = Icons.Default.Schedule,
            color = Color(0xFFFF9800),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun TarjetaMetrica(titulo: String, valor: String, icono: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icono, contentDescription = titulo, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            Text(text = titulo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun PestanasGraficas(pestanaSeleccionada: Int, onPestanaCambiada: (Int) -> Unit, estadisticas: mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.Estadisticas, modifier: Modifier = Modifier) {
    val pestanas = listOf("Distribución", "Tendencia", "Actividad")
    Column(modifier = modifier) {
        TabRow(selectedTabIndex = pestanaSeleccionada, modifier = Modifier.fillMaxWidth()) {
            pestanas.forEachIndexed { index, titulo ->
                Tab(selected = pestanaSeleccionada == index, onClick = { onPestanaCambiada(index) }, text = { Text(titulo) })
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            when (pestanaSeleccionada) {
                0 -> SeccionDistribucion(estadisticas = estadisticas)
                1 -> SeccionTendencia(estadisticas = estadisticas)
                2 -> SeccionActividad(estadisticas = estadisticas)
            }
        }
    }
}

@Composable
fun SeccionDistribucion(estadisticas: mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.Estadisticas) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("Distribución por Tipo de Reporte", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        GraficaBarrasTipoReal(estadisticas.distribucionPorTipo)

        Spacer(modifier = Modifier.height(16.dp))

        Text("Distribución por Estado", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        GraficaPastelEstadoReal(estadisticas.distribucionPorEstado)
    }
}

@Composable
fun SeccionTendencia(estadisticas: mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.Estadisticas) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("Tendencia Mensual de Reportes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        GraficaLineasTendenciaReal(estadisticas.tendenciaMensual)

        Text("Resumen de Tendencia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Mes Actual", style = MaterialTheme.typography.labelMedium)
                    Text(
                        estadisticas.tendenciaMensual.values.lastOrNull()?.toString() ?: "0",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text("reportes", style = MaterialTheme.typography.labelSmall)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Promedio Mensual", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${estadisticas.tendenciaMensual.values.average().toInt()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text("reportes", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun SeccionActividad(estadisticas: mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.Estadisticas) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Reportes Más Activos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            "Reportes con más comentarios",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (estadisticas.reportesMasActivos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.Forum,
                        contentDescription = "Sin comentarios",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        "No hay reportes con comentarios",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                estadisticas.reportesMasActivos.forEach { reporte ->
                    TarjetaReporteActivo(reporte = reporte)
                }
            }
        }
    }
}

@Composable
fun TarjetaReporteActivo(reporte: mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reporte.titulo,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Por: ${reporte.usuarioNombre}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Tipo: ${reporte.tipo.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Badge(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)) {
                    Text("${reporte.comentarios.size}", color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (reporte.comentarios.isNotEmpty()) {
                Text(
                    text = "\"${reporte.comentarios.last().texto.take(60)}...\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
    }
}