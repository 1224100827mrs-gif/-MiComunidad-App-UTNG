package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack // ¡AGREGA ESTE IMPORT!
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mx.edu.utng.mrs.mycomunidad.presentacion.componentes.TarjetaReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelReportes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListaReportes(
    onNavegarACrearReporte: () -> Unit,
    onNavegarADetalleReporte: (String) -> Unit,
    onNavegarAEditarReporte: (String) -> Unit,
    onNavegarAtras: () -> Unit, // ¡AGREGA ESTE PARÁMETRO!
    viewModel: ViewModelReportes = hiltViewModel()
) {
    val reportes by viewModel.reportes.collectAsState(emptyList())
    val estaCargando by viewModel.estaCargando.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarReportes()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportes de la Comunidad") },
                navigationIcon = { // ¡AGREGA ESTE BLOQUE!
                    IconButton(onClick = onNavegarAtras) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Regresar",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Implementar búsqueda */ }) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavegarACrearReporte,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Reporte")
            }
        }
    ) { paddingValores ->
        if (estaCargando) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
                Text("Cargando reportes...", modifier = Modifier.padding(top = 16.dp))
            }
        } else if (reportes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "No hay reportes aún",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    "Sé el primero en reportar algo en tu comunidad",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reportes) { reporte ->
                    TarjetaReporte(
                        reporte = reporte,
                        onClic = { onNavegarADetalleReporte(reporte.id) },
                        onMeGusta = {
                            viewModel.alternarMeGusta(reporte.id)
                        },
                        onComentar = {
                            onNavegarADetalleReporte(reporte.id)
                        },
                        estaLiked = reporte.meGustas.contains(viewModel.obtenerUsuarioActualId()),
                        puedeEditar = reporte.usuarioId == viewModel.obtenerUsuarioActualId(),
                        onEditar = {
                            onNavegarAEditarReporte(reporte.id)
                        },
                        onEliminar = { },
                        usuarioActualId = viewModel.obtenerUsuarioActualId()
                    )
                }
            }
        }
    }
}