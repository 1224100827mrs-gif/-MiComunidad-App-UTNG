package mx.edu.utng.mrs.mycomunidad.presentacion.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.FiltrosEstadisticas
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoFiltros(
    filtrosActuales: FiltrosEstadisticas,
    onFiltrosActualizados: (FiltrosEstadisticas) -> Unit,
    onLimpiarFiltros: () -> Unit,
    onCancelar: () -> Unit
) {
    var tipoSeleccionado by remember { mutableStateOf(filtrosActuales.tipo) }
    var estadoSeleccionado by remember { mutableStateOf(filtrosActuales.estado) }
    var gravedadSeleccionada by remember { mutableStateOf(filtrosActuales.gravedad) }

    Dialog(onDismissRequest = onCancelar) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    "Filtrar Estadísticas",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Text(
                    "Tipo de Reporte",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                TipoReporte.values().forEach { tipo ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = tipoSeleccionado == tipo,
                            onClick = {
                                tipoSeleccionado = if (tipoSeleccionado == tipo) null else tipo
                            }
                        )
                        Text(
                            text = tipo.name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Estado del Reporte",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                EstadoReporte.values().forEach { estado ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = estadoSeleccionado == estado,
                            onClick = {
                                estadoSeleccionado = if (estadoSeleccionado == estado) null else estado
                            }
                        )
                        Text(
                            text = estado.name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Gravedad",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                val nivelesGravedad = listOf("Baja", "Media", "Alta", "Crítica")
                nivelesGravedad.forEach { gravedad ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = gravedadSeleccionada == gravedad,
                            onClick = {
                                gravedadSeleccionada = if (gravedadSeleccionada == gravedad) null else gravedad
                            }
                        )
                        Text(
                            text = gravedad,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onLimpiarFiltros) {
                        Text("Limpiar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = onCancelar) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onFiltrosActualizados(
                                FiltrosEstadisticas(
                                    fechaInicio = filtrosActuales.fechaInicio,
                                    fechaFin = filtrosActuales.fechaFin,
                                    tipo = tipoSeleccionado,
                                    estado = estadoSeleccionado,
                                    gravedad = gravedadSeleccionada
                                )
                            )
                        }
                    ) {
                        Text("Aplicar")
                    }
                }
            }
        }
    }
}

@Composable
fun GraficaBarrasTipoReal(distribucion: Map<TipoReporte, Int>) {
    if (distribucion.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No hay datos para mostrar",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    // Definir el orden FIJO de los tipos - ESTO ES CRÍTICO
    val ordenTipos = listOf(
        TipoReporte.BACHE,
        TipoReporte.ALUMBRADO,
        TipoReporte.BASURA,
        TipoReporte.AGUA,
        TipoReporte.OTRO
    )

    // Ordenar los datos según el orden definido
    val tiposOrdenados = ordenTipos.map { tipo ->
        tipo to (distribucion[tipo] ?: 0)
    }

    val maxValue = tiposOrdenados.maxOfOrNull { it.second } ?: 1

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
            .padding(16.dp)
    ) {
        // Canvas para las barras
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val barWidth = size.width / (tiposOrdenados.size * 2)
                val maxBarHeight = size.height * 0.7f
                val spacing = barWidth / 2

                tiposOrdenados.forEachIndexed { index, (tipo, cantidad) ->
                    val barHeight = (cantidad.toFloat() / maxValue) * maxBarHeight
                    val x = spacing + index * (barWidth + spacing)
                    val y = size.height - barHeight

                    // Dibujar barra
                    drawRect(
                        color = obtenerColorTipo(tipo),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        style = Fill
                    )

                    // Borde de la barra
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        style = Stroke(width = 1f)
                    )
                }
            }
        }

        // Leyenda - USAR NOMBRES MÁS CORTOS y mejor espaciado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            tiposOrdenados.forEachIndexed { index, (tipo, cantidad) ->
                Box(
                    modifier = Modifier.width(48.dp), // Ancho fijo para cada columna
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = obtenerNombreTipoSuperCorto(tipo), // ¡NOMBRE SUPER CORTO!
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp, // Tamaño más pequeño
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            lineHeight = 10.sp
                        )
                        Text(
                            text = cantidad.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GraficaPastelEstadoReal(distribucion: Map<EstadoReporte, Int>) {
    if (distribucion.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No hay datos para mostrar",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    // Definir el orden FIJO de los estados
    val ordenEstados = listOf(
        EstadoReporte.PENDIENTE,
        EstadoReporte.APROBADO,
        EstadoReporte.RECHAZADO,
        EstadoReporte.RESUELTO
    )

    val total = distribucion.values.sum().toFloat()
    // Ordenar según el orden definido y filtrar los que tienen 0
    val estadosOrdenados = ordenEstados.map { estado ->
        estado to (distribucion[estado] ?: 0)
    }.filter { it.second > 0 }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
            .padding(16.dp)
    ) {
        // Gráfica de pastel
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(150.dp)
            ) {
                val center = Offset(size.width / 2, size.height / 2)
                val radius = min(size.width, size.height) / 2
                var startAngle = -90f

                estadosOrdenados.forEach { (estado, cantidad) ->
                    val sweepAngle = (cantidad / total) * 360f
                    val color = obtenerColorEstado(estado)

                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2, radius * 2),
                        style = Fill
                    )

                    drawArc(
                        color = Color.Black,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(width = 1f)
                    )

                    startAngle += sweepAngle
                }
            }
        }

        // Leyenda
        Column(
            modifier = Modifier.padding(top = 16.dp)
        ) {
            estadosOrdenados.forEach { (estado, cantidad) ->
                val porcentaje = if (total > 0) (cantidad * 100 / total) else 0

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = obtenerColorEstado(estado),
                                shape = CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = obtenerNombreEstadoCorto(estado), // Nombre corto para estados
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$cantidad (${porcentaje.toInt()}%)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun GraficaLineasTendenciaReal(tendencia: Map<String, Int>) {
    if (tendencia.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No hay datos para mostrar",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    // Convertir a lista ordenada por clave (fecha)
    val datosOrdenados = tendencia.toList()
        .sortedBy { (clave, _) ->
            val partes = clave.split(" ")
            val mes = when(partes[0]) {
                "Ene" -> 1; "Feb" -> 2; "Mar" -> 3; "Abr" -> 4
                "May" -> 5; "Jun" -> 6; "Jul" -> 7; "Ago" -> 8
                "Sep" -> 9; "Oct" -> 10; "Nov" -> 11; "Dic" -> 12
                else -> 0
            }
            val año = partes[1].toInt()
            año * 100 + mes
        }

    val valores = datosOrdenados.map { it.second }
    val etiquetas = datosOrdenados.map { it.first }
    val maxValue = valores.maxOrNull() ?: 1

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(16.dp)
    ) {
        // Gráfica de líneas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val chartHeight = size.height * 0.7f
                val chartWidth = size.width * 0.8f
                val startX = size.width * 0.1f
                val startY = size.height * 0.1f

                // Líneas de guía horizontales
                for (i in 0..4) {
                    val y = startY + (chartHeight / 4) * i
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.3f),
                        start = Offset(startX, y),
                        end = Offset(startX + chartWidth, y),
                        strokeWidth = 1f
                    )
                }

                // Puntos de la línea
                val points = valores.mapIndexed { index, value ->
                    val x = startX + (chartWidth / (valores.size - 1)) * index
                    val y = startY + chartHeight - (value.toFloat() / maxValue) * chartHeight
                    Offset(x, y)
                }

                // Dibujar líneas
                if (points.size > 1) {
                    for (i in 0 until points.size - 1) {
                        drawLine(
                            color = Color(0xFF2196F3),
                            start = points[i],
                            end = points[i + 1],
                            strokeWidth = 3f
                        )
                    }
                }

                // Dibujar puntos
                points.forEach { point ->
                    drawCircle(
                        color = Color(0xFF2196F3),
                        center = point,
                        radius = 5f
                    )
                }
            }
        }

        // Etiquetas en el eje X - MEJOR ESPACIADO
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            etiquetas.forEach { etiqueta ->
                Box(
                    modifier = Modifier.width(50.dp), // Ancho fijo
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = etiqueta,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp, // Más pequeño
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        lineHeight = 9.sp
                    )
                }
            }
        }
    }
}

private fun obtenerColorTipo(tipo: TipoReporte): Color {
    return when (tipo) {
        TipoReporte.BACHE -> Color(0xFFFF6B6B)
        TipoReporte.ALUMBRADO -> Color(0xFF4ECDC4)
        TipoReporte.BASURA -> Color(0xFF45B7D1)
        TipoReporte.AGUA -> Color(0xFF96CEB4)
        TipoReporte.OTRO -> Color(0xFFFFEAA7)
    }
}

private fun obtenerColorEstado(estado: EstadoReporte): Color {
    return when (estado) {
        EstadoReporte.PENDIENTE -> Color(0xFFFFA000)
        EstadoReporte.APROBADO -> Color(0xFF4CAF50)
        EstadoReporte.RECHAZADO -> Color(0xFFF44336)
        EstadoReporte.RESUELTO -> Color(0xFF2196F3)
    }
}

private fun obtenerNombreEstado(estado: EstadoReporte): String {
    return when (estado) {
        EstadoReporte.PENDIENTE -> "Pendiente"
        EstadoReporte.APROBADO -> "Aprobado"
        EstadoReporte.RECHAZADO -> "Rechazado"
        EstadoReporte.RESUELTO -> "Resuelto"
    }
}

private fun obtenerNombreEstadoCorto(estado: EstadoReporte): String {
    return when (estado) {
        EstadoReporte.PENDIENTE -> "Pend."
        EstadoReporte.APROBADO -> "Aprob."
        EstadoReporte.RECHAZADO -> "Rech."
        EstadoReporte.RESUELTO -> "Resuel."
    }
}

private fun obtenerNombreTipoCorto(tipo: TipoReporte): String {
    return when (tipo) {
        TipoReporte.BACHE -> "Baches"
        TipoReporte.ALUMBRADO -> "Alumbrado"
        TipoReporte.BASURA -> "Basura"
        TipoReporte.AGUA -> "Agua"
        TipoReporte.OTRO -> "Otros"
    }
}

// ¡NUEVA FUNCIÓN! - NOMBRES SUPER CORTOS
private fun obtenerNombreTipoSuperCorto(tipo: TipoReporte): String {
    return when (tipo) {
        TipoReporte.BACHE -> "Baches"
        TipoReporte.ALUMBRADO -> "Alumb." // ¡MUCHO MÁS CORTO!
        TipoReporte.BASURA -> "Basura"
        TipoReporte.AGUA -> "Agua"
        TipoReporte.OTRO -> "Otros"
    }
}