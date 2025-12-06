package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import javax.inject.Inject

@HiltViewModel
class ViewModelMapa @Inject constructor(
    private val repositorioReportes: RepositorioReportes
) : ViewModel() {

    private val _reportes = MutableStateFlow<List<Reporte>>(emptyList())
    val reportes: StateFlow<List<Reporte>> = _reportes

    private val _ubicacionActual = MutableStateFlow<Location?>(null)
    val ubicacionActual: StateFlow<Location?> = _ubicacionActual

    private val _estaMonitoreandoUbicacion = MutableStateFlow(false)
    val estaMonitoreandoUbicacion: StateFlow<Boolean> = _estaMonitoreandoUbicacion

    private val _errorUbicacion = MutableStateFlow<String?>(null)
    val errorUbicacion: StateFlow<String?> = _errorUbicacion

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando

    init {
        cargarReportes()
    }

    fun cargarReportes() {
        _estaCargando.value = true
        viewModelScope.launch {
            try {
                val reportesObtenidos = repositorioReportes.obtenerTodosLosReportes()
                _reportes.value = reportesObtenidos
            } catch (e: Exception) {
            } finally {
                _estaCargando.value = false
            }
        }
    }

    fun establecerUbicacionManual(latitud: Double, longitud: Double) {
        val location = Location("manual")
        location.latitude = latitud
        location.longitude = longitud
        _ubicacionActual.value = location
    }

    fun actualizarReportes() {
        cargarReportes()
    }
}
