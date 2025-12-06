package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelEstadisticas

data class Funcionalidad(
    val id: String,
    val icono: ImageVector,
    val titulo: String,
    val descripcion: String,
    val ruta: String? = null,
    val onClick: (() -> Unit)? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    onCerrarSesion: () -> Unit,
    onNavegarACrearReporte: () -> Unit,
    onNavegarAMapa: () -> Unit,
    onNavegarAMisReportes: () -> Unit,
    onNavegarAReportesComunidad: () -> Unit,
    onNavegarAValidacion: () -> Unit,
    onNavegarAPerfil: () -> Unit,
    onNavegarANotificaciones: () -> Unit,
    onNavegarAEstadisticas: () -> Unit,
    esAdministrador: Boolean = false
) {
    val viewModelEstadisticas: ViewModelEstadisticas = hiltViewModel()
    val estadisticas by viewModelEstadisticas.estadisticas.collectAsState()

    LaunchedEffect(Unit) {
        viewModelEstadisticas.cargarEstadisticas()
    }

    // Funcionalidades BASE para todos los usuarios
    val funcionalidadesBase = listOf(
        Funcionalidad(
            id = "mapa",
            icono = Icons.Default.Map,
            titulo = "Mapa",
            descripcion = "Ver reportes en el mapa",
            onClick = onNavegarAMapa
        ),
        Funcionalidad(
            id = "mis_reportes",
            icono = Icons.Default.List,
            titulo = "Mis Reportes",
            descripcion = "Ver mis reportes enviados",
            onClick = onNavegarAMisReportes
        ),
        Funcionalidad(
            id = "reportes_comunidad",
            icono = Icons.Default.Public,
            titulo = "Reportes Comunidad",
            descripcion = "Ver reportes de la comunidad",
            onClick = onNavegarAReportesComunidad
        ),
        Funcionalidad(
            id = "crear_reporte",
            icono = Icons.Default.Add,
            titulo = "Crear Reporte",
            descripcion = "Reportar un problema",
            onClick = onNavegarACrearReporte
        ),
        Funcionalidad(
            id = "notificaciones",
            icono = Icons.Default.Notifications,
            titulo = "Notificaciones",
            descripcion = "Ver mis notificaciones",
            onClick = onNavegarANotificaciones
        ),
        Funcionalidad(
            id = "perfil",
            icono = Icons.Default.Person,
            titulo = "Mi Perfil",
            descripcion = "Ver y editar mi perfil",
            onClick = onNavegarAPerfil
        )
    )

    // Funcionalidades EXTRAS solo para administradores
    val funcionalidadesAdmin = if (esAdministrador) {
        listOf(
            Funcionalidad(
                id = "validacion",
                icono = Icons.Default.Verified,
                titulo = "Validar Reportes",
                descripcion = "Revisar reportes pendientes",
                onClick = onNavegarAValidacion
            ),
            Funcionalidad(
                id = "estadisticas",
                icono = Icons.Default.Analytics,
                titulo = "Estadísticas",
                descripcion = "Ver estadísticas de la comunidad",
                onClick = onNavegarAEstadisticas
            )
        )
    } else {
        emptyList()
    }

    // Combinar funcionalidades
    val funcionalidades = funcionalidadesBase + funcionalidadesAdmin

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mi Comunidad",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = onNavegarAPerfil) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Mi perfil",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(
                            Icons.Default.Logout,
                            contentDescription = "Cerrar sesión",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavegarACrearReporte,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, "Nuevo reporte")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "¡Bienvenido a Mi Comunidad!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Reporta problemas y mejora Dolores Hidalgo",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    if (estadisticas.totalReportes > 0) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            EstadisticaItem(
                                valor = estadisticas.totalReportes.toString(),
                                etiqueta = "Reportes totales"
                            )
                            EstadisticaItem(
                                valor = estadisticas.reportesResueltos.toString(),
                                etiqueta = "Resueltos"
                            )
                            EstadisticaItem(
                                valor = "${estadisticas.porcentajeResueltos.toInt()}%",
                                etiqueta = "Eficiencia"
                            )
                        }
                    }
                }
            }
            Text(
                text = "Funcionalidades",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(funcionalidades) { funcionalidad ->
                    TarjetaFuncionalidad(
                        funcionalidad = funcionalidad,
                        onClick = funcionalidad.onClick
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaFuncionalidad(
    funcionalidad: Funcionalidad,
    onClick: (() -> Unit)? = null
) {
    Card(
        onClick = { onClick?.invoke() },
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        enabled = onClick != null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = funcionalidad.icono,
                contentDescription = funcionalidad.titulo,
                modifier = Modifier.size(32.dp),
                tint = if (onClick != null) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = funcionalidad.titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = if (onClick != null) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            )
            Text(
                text = funcionalidad.descripcion,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = if (onClick != null) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            )
        }
    }
}

@Composable
fun EstadisticaItem(valor: String, etiqueta: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = valor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}