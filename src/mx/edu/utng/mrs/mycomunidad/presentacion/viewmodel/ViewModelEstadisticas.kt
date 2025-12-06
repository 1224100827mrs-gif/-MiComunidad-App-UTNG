package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ViewModelEstadisticas @Inject constructor(
    private val repositorioReportes: RepositorioReportes
) : ViewModel() {

    private val _estadisticas = MutableStateFlow(Estadisticas())
    val estadisticas: StateFlow<Estadisticas> = _estadisticas

    private val _filtros = MutableStateFlow(FiltrosEstadisticas())
    val filtros: StateFlow<FiltrosEstadisticas> = _filtros

    private val _estadoUI = MutableStateFlow<EstadoUIEstadisticas>(EstadoUIEstadisticas.Cargando)
    val estadoUI: StateFlow<EstadoUIEstadisticas> = _estadoUI

    private val _pestanaSeleccionada = MutableStateFlow(0)
    val pestanaSeleccionada: StateFlow<Int> = _pestanaSeleccionada

    private val _mostrarDialogoFiltros = MutableStateFlow(false)
    val mostrarDialogoFiltros: StateFlow<Boolean> = _mostrarDialogoFiltros

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    init {
        println("ViewModelEstadisticas inicializado")
        cargarEstadisticas()
    }

    fun cargarEstadisticas() {
        viewModelScope.launch {
            _estadoUI.value = EstadoUIEstadisticas.Cargando
            try {
                val reportes = repositorioReportes.obtenerTodosLosReportes()
                println("Reportes obtenidos: ${reportes.size}")

                // Debug: mostrar todos los reportes
                reportes.forEach { reporte ->
                    println("Reporte: ID=${reporte.id}, Tipo=${reporte.tipo}, Fecha=${reporte.fechaCreacion}")
                }

                val reportesFiltrados = aplicarFiltros(reportes)
                println("Reportes filtrados: ${reportesFiltrados.size}")

                val estadisticasCalculadas = calcularEstadisticasAvanzadas(reportesFiltrados)
                println("Estadísticas calculadas")
                println("Distribución por tipo: ${estadisticasCalculadas.distribucionPorTipo}")
                println("Distribución por estado: ${estadisticasCalculadas.distribucionPorEstado}")
                println("Tendencia mensual: ${estadisticasCalculadas.tendenciaMensual}")

                _estadisticas.value = estadisticasCalculadas
                _estadoUI.value = EstadoUIEstadisticas.Exito
            } catch (e: Exception) {
                println("Error: ${e.message}")
                _estadoUI.value = EstadoUIEstadisticas.Error(e.message ?: "Error al cargar estadísticas")
            }
        }
    }

    fun actualizarFiltros(nuevosFiltros: FiltrosEstadisticas) {
        _filtros.value = nuevosFiltros
        cargarEstadisticas()
    }

    fun cambiarPestana(indice: Int) {
        _pestanaSeleccionada.value = indice
    }

    fun mostrarDialogoFiltros() {
        _mostrarDialogoFiltros.value = true
    }

    fun ocultarDialogoFiltros() {
        _mostrarDialogoFiltros.value = false
    }

    fun limpiarFiltros() {
        _filtros.value = FiltrosEstadisticas()
        cargarEstadisticas()
    }

    private fun aplicarFiltros(reportes: List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte>): List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte> {
        return reportes.filter { reporte ->
            val coincideFecha = _filtros.value.fechaInicio?.let { inicio ->
                _filtros.value.fechaFin?.let { fin ->
                    reporte.fechaCreacion in inicio..fin
                } ?: true
            } ?: true

            val coincideTipo = _filtros.value.tipo?.let { it == reporte.tipo } ?: true
            val coincideEstado = _filtros.value.estado?.let { it == reporte.estado } ?: true
            val coincideGravedad = _filtros.value.gravedad?.let { it == reporte.gravedad } ?: true

            coincideFecha && coincideTipo && coincideEstado && coincideGravedad
        }
    }

    private fun calcularEstadisticasAvanzadas(reportes: List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte>): Estadisticas {
        val total = reportes.size

        // Debug: contar por tipo
        println("=== CONTEOS POR TIPO ===")
        TipoReporte.values().forEach { tipo ->
            val count = reportes.count { it.tipo == tipo }
            println("$tipo: $count")
        }

        // Debug: contar por estado
        println("=== CONTEOS POR ESTADO ===")
        EstadoReporte.values().forEach { estado ->
            val count = reportes.count { it.estado == estado }
            println("$estado: $count")
        }

        val resueltos = reportes.count { it.estado == EstadoReporte.RESUELTO }
        val pendientes = reportes.count { it.estado == EstadoReporte.PENDIENTE }
        val aprobados = reportes.count { it.estado == EstadoReporte.APROBADO }
        val rechazados = reportes.count { it.estado == EstadoReporte.RECHAZADO }

        val porcentajeResueltos = if (total > 0) (resueltos * 100.0 / total) else 0.0

        // Distribución por tipo - FIXED: usar mutable map para asegurar todos los tipos
        val porTipo = mutableMapOf<TipoReporte, Int>()
        TipoReporte.values().forEach { tipo ->
            porTipo[tipo] = reportes.count { it.tipo == tipo }
        }

        // Distribución por estado - FIXED: usar mutable map para asegurar todos los estados
        val porEstado = mutableMapOf<EstadoReporte, Int>()
        EstadoReporte.values().forEach { estado ->
            porEstado[estado] = reportes.count { it.estado == estado }
        }

        // Distribución por gravedad
        val porGravedad = reportes.groupBy { it.gravedad }.mapValues { it.value.size }

        // Tendencia mensual (últimos 6 meses) - FIXED
        val tendenciaMensual = calcularTendenciaMensual(reportes)

        // Reportes más activos (con más comentarios)
        val reportesMasActivos = reportes.sortedByDescending { it.comentarios.size }.take(5)

        return Estadisticas(
            totalReportes = total,
            reportesResueltos = resueltos,
            reportesPendientes = pendientes,
            reportesAprobados = aprobados,
            reportesRechazados = rechazados,
            porcentajeResueltos = porcentajeResueltos,
            distribucionPorTipo = porTipo,
            distribucionPorEstado = porEstado,
            distribucionPorGravedad = porGravedad,
            tendenciaMensual = tendenciaMensual,
            reportesMasActivos = reportesMasActivos,
            eficienciaPorTipo = emptyMap() // Ya no se usa
        )
    }

    private fun calcularTendenciaMensual(reportes: List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte>): Map<String, Int> {
        val calendario = Calendar.getInstance()
        val tendencia = mutableMapOf<String, Int>()

        // Últimos 6 meses incluyendo el actual
        repeat(6) { i ->
            calendario.time = Date()
            calendario.add(Calendar.MONTH, -i)

            val mes = calendario.get(Calendar.MONTH) // 0-11
            val año = calendario.get(Calendar.YEAR)
            val clave = "${obtenerNombreMes(mes)} $año"

            val cantidad = reportes.count { reporte ->
                // Convertir timestamp a Date y luego a Calendar
                val fechaReporte = Calendar.getInstance()
                fechaReporte.time = Date(reporte.fechaCreacion)

                // Comparar año y mes
                fechaReporte.get(Calendar.YEAR) == año &&
                        fechaReporte.get(Calendar.MONTH) == mes
            }

            tendencia[clave] = cantidad
        }

        // Ordenar cronológicamente
        return tendencia.toList()
            .sortedWith(compareByDescending<Pair<String, Int>> {
                val partes = it.first.split(" ")
                val mes = when(partes[0]) {
                    "Ene" -> 1; "Feb" -> 2; "Mar" -> 3; "Abr" -> 4
                    "May" -> 5; "Jun" -> 6; "Jul" -> 7; "Ago" -> 8
                    "Sep" -> 9; "Oct" -> 10; "Nov" -> 11; "Dic" -> 12
                    else -> 0
                }
                val año = partes[1].toInt()
                año * 100 + mes
            })
            .reversed() // Para tener el más antiguo primero
            .toMap()
    }

    private fun obtenerNombreMes(mes: Int): String {
        return when (mes) {
            0 -> "Ene"
            1 -> "Feb"
            2 -> "Mar"
            3 -> "Abr"
            4 -> "May"
            5 -> "Jun"
            6 -> "Jul"
            7 -> "Ago"
            8 -> "Sep"
            9 -> "Oct"
            10 -> "Nov"
            11 -> "Dic"
            else -> "???"
        }
    }

    fun exportarDatos() {
        viewModelScope.launch {
            _estadoUI.value = EstadoUIEstadisticas.Exportando
            try {
                // Simulamos exportación
                kotlinx.coroutines.delay(2000)
                _estadoUI.value = EstadoUIEstadisticas.ExitoExportacion("Datos exportados exitosamente")
            } catch (e: Exception) {
                _estadoUI.value = EstadoUIEstadisticas.Error("Error al exportar: ${e.message}")
            }
        }
    }
}

data class Estadisticas(
    val totalReportes: Int = 0,
    val reportesResueltos: Int = 0,
    val reportesPendientes: Int = 0,
    val reportesAprobados: Int = 0,
    val reportesRechazados: Int = 0,
    val porcentajeResueltos: Double = 0.0,
    val distribucionPorTipo: Map<TipoReporte, Int> = emptyMap(),
    val distribucionPorEstado: Map<EstadoReporte, Int> = emptyMap(),
    val distribucionPorGravedad: Map<String, Int> = emptyMap(),
    val tendenciaMensual: Map<String, Int> = emptyMap(),
    val reportesMasActivos: List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte> = emptyList(),
    val eficienciaPorTipo: Map<TipoReporte, Double> = emptyMap()
)

data class FiltrosEstadisticas(
    val fechaInicio: Long? = null,
    val fechaFin: Long? = null,
    val tipo: TipoReporte? = null,
    val estado: EstadoReporte? = null,
    val gravedad: String? = null
) {
    val tieneFiltros: Boolean
        get() = fechaInicio != null || fechaFin != null || tipo != null || estado != null || gravedad != null
}

sealed class EstadoUIEstadisticas {
    object Cargando : EstadoUIEstadisticas()
    object Exito : EstadoUIEstadisticas()
    data class Error(val mensaje: String) : EstadoUIEstadisticas()
    object Exportando : EstadoUIEstadisticas()
    data class ExitoExportacion(val mensaje: String) : EstadoUIEstadisticas()
}