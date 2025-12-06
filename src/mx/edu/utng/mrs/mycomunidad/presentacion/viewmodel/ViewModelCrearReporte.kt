package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import android.location.Location
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.fuente_datos.ServicioFirebase
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import mx.edu.utng.mrs.mycomunidad.servicios.ServicioUbicacionManager
import javax.inject.Inject

@HiltViewModel
class ViewModelCrearReporte @Inject constructor(
    private val repositorioReportes: RepositorioReportes,
    private val servicioUbicacion: ServicioUbicacionManager,
    private val servicioFirebase: ServicioFirebase
) : ViewModel() {

    var titulo by mutableStateOf("")
        private set

    var descripcion by mutableStateOf("")
        private set

    var tipoSeleccionado by mutableStateOf(TipoReporte.BACHE)
        private set

    var gravedadSeleccionada by mutableStateOf("Media")
        private set

    private val _imagenes = mutableStateListOf<Uri>()
    val imagenes: List<Uri> get() = _imagenes

    var mostrarError by mutableStateOf(false)
    var mensajeError by mutableStateOf("")

    private val _ubicacionActual = MutableStateFlow<Location?>(null)
    val ubicacionActual: StateFlow<Location?> = _ubicacionActual

    private val _estadoUI = MutableStateFlow<EstadoUI>(EstadoUI.Inicial)
    val estadoUI: StateFlow<EstadoUI> = _estadoUI

    private val _estaObteniendoUbicacion = MutableStateFlow(false)
    val estaObteniendoUbicacion: StateFlow<Boolean> = _estaObteniendoUbicacion

    private val _errorUbicacion = MutableStateFlow<String?>(null)
    val errorUbicacion: StateFlow<String?> = _errorUbicacion

    private val _mensajeExito = MutableStateFlow<String?>(null)
    val mensajeExito: StateFlow<String?> = _mensajeExito

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando

    fun actualizarTitulo(nuevoTitulo: String) {
        titulo = nuevoTitulo
        limpiarErrorSiEsNecesario()
    }

    fun actualizarDescripcion(nuevaDescripcion: String) {
        descripcion = nuevaDescripcion
        limpiarErrorSiEsNecesario()
    }

    fun actualizarTipo(nuevoTipo: TipoReporte) {
        tipoSeleccionado = nuevoTipo
    }

    fun actualizarGravedad(nuevaGravedad: String) {
        gravedadSeleccionada = nuevaGravedad
    }

    fun obtenerUbicacionActual() {
        _estaObteniendoUbicacion.value = true
        _errorUbicacion.value = null

        viewModelScope.launch {
            try {
                servicioUbicacion.obtenerUbicacionActualUnaVez().collect { location ->
                    _ubicacionActual.value = location
                    _estaObteniendoUbicacion.value = false
                    _errorUbicacion.value = null
                }
            } catch (e: Exception) {
                _errorUbicacion.value = "Error al obtener ubicación: ${e.message}"
                _estaObteniendoUbicacion.value = false
            }
        }
    }

    fun establecerUbicacionManual(latitud: Double, longitud: Double) {
        val location = Location("manual")
        location.latitude = latitud
        location.longitude = longitud
        _ubicacionActual.value = location
        _errorUbicacion.value = null
    }

    fun establecerUbicacionDesdeMapa(latLng: LatLng) {
        val location = Location("mapa")
        location.latitude = latLng.latitude
        location.longitude = latLng.longitude
        _ubicacionActual.value = location
        _errorUbicacion.value = null
    }

    fun obtenerUltimaUbicacionConocida() {
        viewModelScope.launch {
            servicioUbicacion.obtenerUltimaUbicacionConocida()?.let { location ->
                _ubicacionActual.value = location
                _errorUbicacion.value = null
            }
        }
    }

    fun agregarImagen(uri: Uri) {
        if (_imagenes.size < 5) {
            _imagenes.add(uri)
        } else {
            mostrarErrorTemporal("Máximo 5 imágenes permitidas")
        }
    }

    fun eliminarImagen(index: Int) {
        if (index in _imagenes.indices) {
            _imagenes.removeAt(index)
        }
    }

    fun limpiarImagenes() {
        _imagenes.clear()
    }

    fun crearReporte() {
        if (!validarCampos()) return

        _estadoUI.value = EstadoUI.Cargando
        _estaCargando.value = true

        viewModelScope.launch {
            try {
                val ubicacion = _ubicacionActual.value
                if (ubicacion == null) {
                    mostrarErrorTemporal("No se pudo obtener la ubicación")
                    _estadoUI.value = EstadoUI.Error("Error de ubicación")
                    _estaCargando.value = false
                    return@launch
                }

                val resultado = repositorioReportes.crearReporte(
                    titulo = titulo.trim(),
                    descripcion = descripcion.trim(),
                    tipo = tipoSeleccionado,
                    gravedad = gravedadSeleccionada,
                    latitud = ubicacion.latitude,
                    longitud = ubicacion.longitude,
                    imagenes = _imagenes
                )

                if (resultado.isSuccess) {
                    _estadoUI.value = EstadoUI.Exito
                    _mensajeExito.value = "✅ Reporte creado exitosamente"
                    limpiarFormulario()
                } else {
                    val error = resultado.exceptionOrNull()?.message ?: "Error desconocido al crear reporte"
                    mostrarErrorTemporal(error)
                    _estadoUI.value = EstadoUI.Error(error)
                }
            } catch (e: Exception) {
                val error = "Error al crear reporte: ${e.message}"
                mostrarErrorTemporal(error)
                _estadoUI.value = EstadoUI.Error(error)
            } finally {
                _estaCargando.value = false
            }
        }
    }

    private fun validarCampos(): Boolean {
        return when {
            titulo.isBlank() -> {
                mostrarErrorTemporal("El título es requerido")
                false
            }
            titulo.length < 5 -> {
                mostrarErrorTemporal("El título debe tener al menos 5 caracteres")
                false
            }
            descripcion.isBlank() -> {
                mostrarErrorTemporal("La descripción es requerida")
                false
            }
            descripcion.length < 10 -> {
                mostrarErrorTemporal("La descripción debe tener al menos 10 caracteres")
                false
            }
            _ubicacionActual.value == null -> {
                mostrarErrorTemporal("Es necesario establecer la ubicación del reporte")
                false
            }
            else -> true
        }
    }

    private fun mostrarErrorTemporal(mensaje: String) {
        mensajeError = mensaje
        mostrarError = true
    }

    private fun limpiarErrorSiEsNecesario() {
        if (mostrarError) {
            mostrarError = false
            mensajeError = ""
        }
    }

    fun limpiarFormulario() {
        titulo = ""
        descripcion = ""
        tipoSeleccionado = TipoReporte.BACHE
        gravedadSeleccionada = "Media"
        _imagenes.clear()
        mostrarError = false
        mensajeError = ""
        _ubicacionActual.value = null
        _errorUbicacion.value = null
        _estadoUI.value = EstadoUI.Inicial
        _mensajeExito.value = null
    }

    fun reiniciarEstadoUI() {
        _estadoUI.value = EstadoUI.Inicial
        _mensajeExito.value = null
        mostrarError = false
        mensajeError = ""
    }

    fun tieneDatos(): Boolean {
        return titulo.isNotBlank() ||
                descripcion.isNotBlank() ||
                _ubicacionActual.value != null ||
                _imagenes.isNotEmpty()
    }

    fun obtenerResumenReporte(): Map<String, String> {
        return mapOf(
            "titulo" to titulo,
            "descripcion" to descripcion,
            "tipo" to when (tipoSeleccionado) {
                TipoReporte.BACHE -> "Bache"
                TipoReporte.ALUMBRADO -> "Alumbrado público"
                TipoReporte.BASURA -> "Basura acumulada"
                TipoReporte.AGUA -> "Problema de agua"
                TipoReporte.OTRO -> "Otro"
            },
            "gravedad" to gravedadSeleccionada,
            "ubicacion" to (_ubicacionActual.value?.let { ubicacion ->
                "Lat: ${"%.6f".format(ubicacion.latitude)}, Lng: ${"%.6f".format(ubicacion.longitude)}"
            } ?: "No establecida"),
            "imagenes" to "${_imagenes.size} imagen(es)"
        )
    }

    // ✅ AGREGADO: Función para probar Storage
    fun probarConexionStorage() {
        _estaCargando.value = true
        _mensajeExito.value = null
        mostrarError = false

        servicioFirebase.probarSubidaStorage(
            onSuccess = { mensaje ->
                viewModelScope.launch {
                    _mensajeExito.value = mensaje
                    _estaCargando.value = false
                }
            },
            onError = { error ->
                viewModelScope.launch {
                    mostrarErrorTemporal(error)
                    _estaCargando.value = false
                }
            }
        )
    }

    // ✅ AGREGADO: Función para diagnosticar Firebase
    fun diagnosticarFirebase() {
        _estaCargando.value = true

        viewModelScope.launch {
            try {
                // Diagnosticar Storage
                val diagnosticoStorage = servicioFirebase.diagnosticarStorage()

                // Diagnosticar Firestore
                val infoProyecto = servicioFirebase.obtenerInfoProyecto()

                val mensajeDiagnostico = """
                    🔍 DIAGNÓSTICO FIREBASE:
                    
                    📦 STORAGE:
                    Estado: ${diagnosticoStorage["status"]}
                    Bucket: ${diagnosticoStorage["bucket"] ?: "No configurado"}
                    
                    📚 FIRESTORE:
                    Proyecto: ${infoProyecto["project_id"]}
                    Estado: ${if (infoProyecto["error"] == null) "✅ OK" else "❌ ERROR"}
                    
                    💡 RECOMENDACIONES:
                    ${if (diagnosticoStorage["status"] == "ERROR") "1. Ve a Firebase Console > Storage > Comenzar\n" else ""}
                    ${if (infoProyecto["error"] != null) "2. Verifica conexión a internet\n" else ""}
                """.trimIndent()

                _mensajeExito.value = mensajeDiagnostico

            } catch (e: Exception) {
                mostrarErrorTemporal("❌ Error en diagnóstico: ${e.message}")
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun limpiarMensajes() {
        _mensajeExito.value = null
        mostrarError = false
        mensajeError = ""
    }

    sealed class EstadoUI {
        object Inicial : EstadoUI()
        object Cargando : EstadoUI()
        object Exito : EstadoUI()
        data class Error(val mensaje: String) : EstadoUI()
    }
    fun establecerUbicacion(latitud: Double, longitud: Double) {
        val location = Location("seleccionada")
        location.latitude = latitud
        location.longitude = longitud
        _ubicacionActual.value = location
    }
}