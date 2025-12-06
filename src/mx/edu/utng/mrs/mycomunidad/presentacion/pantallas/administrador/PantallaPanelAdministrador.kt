package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas.administrador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelAdministrador

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPanelAdministrador(
    onNavegarAValidacion: () -> Unit,
    onNavegarAGestionUsuarios: () -> Unit,
    onNavegarAReportesAprobados: () -> Unit,
    onNavegarAEstadisticas: () -> Unit,
    onNavegarAPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: ViewModelAdministrador = hiltViewModel()
) {
    val reportesPendientes by viewModel.reportesPendientes.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()
    val totalUsuarios by viewModel.totalUsuarios.collectAsState()
    val reportesResueltos by viewModel.reportesResueltos.collectAsState()
    val reportesUrgentes by viewModel.reportesUrgentes.collectAsState()
    val conteoPorPrioridad by viewModel.conteoPorPrioridad.collectAsState()
    val usuarioAdministrador by viewModel.usuarioAdministrador.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarDatosCompletos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Panel de Administración")
                        usuarioAdministrador?.let { usuario ->
                            Text(
                                "Hola, ${usuario.nombre}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    // Botón para ir al perfil
                    IconButton(onClick = onNavegarAPerfil) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Mi Perfil",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Cerrar Sesión",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        }
    ) { paddingValores ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValores)
                .padding(16.dp)
        ) {
            // Tarjetas de Estadísticas
            Text(
                "Resumen del Sistema",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tarjeta Reportes Pendientes
                TarjetaEstadistica(
                    titulo = "Pendientes",
                    valor = reportesPendientes.size.toString(),
                    icono = Icons.Default.PendingActions,
                    color = Color(0xFFFF9800),
                    modifier = Modifier.weight(1f)
                )

                // Tarjeta Total Usuarios
                TarjetaEstadistica(
                    titulo = "Usuarios",
                    valor = totalUsuarios.toString(),
                    icono = Icons.Default.People,
                    color = Color(0xFF2196F3),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tarjeta Reportes Resueltos
                TarjetaEstadistica(
                    titulo = "Resueltos",
                    valor = reportesResueltos.toString(),
                    icono = Icons.Default.Verified,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )

                // Tarjeta Reportes Urgentes
                TarjetaEstadistica(
                    titulo = "Urgentes",
                    valor = reportesUrgentes.toString(),
                    icono = Icons.Default.Warning,
                    color = Color(0xFFF44336),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Conteo por Prioridad
            Text(
                "Reportes por Prioridad",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val prioridades = listOf("Baja", "Media", "Alta", "Urgente")
                prioridades.forEach { prioridad ->
                    ChipPrioridad(
                        prioridad = prioridad,
                        cantidad = conteoPorPrioridad[prioridad] ?: 0,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sección de Acciones Rápidas
            Text(
                "Acciones Rápidas",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Botón Validar Reportes
                BotonAccionAdministrador(
                    titulo = "Validar Reportes Pendientes",
                    subtitulo = "${reportesPendientes.size} reportes esperando aprobación",
                    icono = Icons.Default.Report,
                    onClick = onNavegarAValidacion
                )

                // Botón Gestión de Usuarios
                BotonAccionAdministrador(
                    titulo = "Gestión de Usuarios",
                    subtitulo = "Administrar usuarios del sistema",
                    icono = Icons.Default.People,
                    onClick = onNavegarAGestionUsuarios
                )

                // Botón Estadísticas Detalladas
                BotonAccionAdministrador(
                    titulo = "Estadísticas Detalladas",
                    subtitulo = "Ver reportes y métricas avanzadas",
                    icono = Icons.Default.BarChart,
                    onClick = onNavegarAEstadisticas
                )

                // Botón Reportes Aprobados
                BotonAccionAdministrador(
                    titulo = "Reportes Aprobados",
                    subtitulo = "Ver reportes aprobados recientemente",
                    icono = Icons.Default.Verified,
                    onClick = onNavegarAReportesAprobados
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Lista de Reportes Pendientes Recientes
            Text(
                "Reportes Pendientes Recientes",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (estaCargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (reportesPendientes.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Sin reportes",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No hay reportes pendientes",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Todos los reportes han sido revisados",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(reportesPendientes.take(5)) { reporte ->
                        TarjetaReportePendiente(
                            reporte = reporte,
                            onClick = { onNavegarAValidacion() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaEstadistica(
    titulo: String,
    valor: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icono,
                contentDescription = titulo,
                modifier = Modifier.size(32.dp),
                tint = color
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                valor,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                titulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ChipPrioridad(
    prioridad: String,
    cantidad: Int,
    modifier: Modifier = Modifier
) {
    val color = when (prioridad) {
        "Urgente" -> Color(0xFFF44336)
        "Alta" -> Color(0xFFFF9800)
        "Media" -> Color(0xFF2196F3)
        "Baja" -> Color(0xFF4CAF50)
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                prioridad,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                cantidad.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotonAccionAdministrador(
    titulo: String,
    subtitulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icono,
                contentDescription = titulo,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    subtitulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Ir",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaReportePendiente(
    reporte: Reporte,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    reporte.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    reporte.gravedad,
                    style = MaterialTheme.typography.labelSmall,
                    color = when (reporte.gravedad) {
                        "Urgente" -> Color(0xFFF44336)
                        "Alta" -> Color(0xFFFF9800)
                        "Media" -> Color(0xFF2196F3)
                        "Baja" -> Color(0xFF4CAF50)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            color = when (reporte.gravedad) {
                                "Urgente" -> Color(0xFFF44336).copy(alpha = 0.1f)
                                "Alta" -> Color(0xFFFF9800).copy(alpha = 0.1f)
                                "Media" -> Color(0xFF2196F3).copy(alpha = 0.1f)
                                "Baja" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                reporte.descripcion,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Por: ${reporte.usuarioNombre}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Hace: ${obtenerTiempoTranscurrido(reporte.fechaCreacion)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Función auxiliar para formatear tiempo
private fun obtenerTiempoTranscurrido(tiempoMillis: Long): String {
    val diferencia = System.currentTimeMillis() - tiempoMillis
    val minutos = diferencia / (1000 * 60)
    val horas = minutos / 60
    val dias = horas / 24

    return when {
        minutos < 1 -> "Hace un momento"
        minutos < 60 -> "Hace $minutos min"
        horas < 24 -> "Hace $horas h"
        else -> "Hace $dias d"
    }
}