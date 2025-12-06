package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ViewModelSeleccionUbicacion : ViewModel() {

    private val _ubicacionSeleccionada = MutableStateFlow<LatLng?>(null)
    val ubicacionSeleccionada: StateFlow<LatLng?> = _ubicacionSeleccionada

    private val _ubicacionActual = MutableStateFlow<Location?>(null)
    val ubicacionActual: StateFlow<Location?> = _ubicacionActual

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando

    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null

    fun inicializarUbicacion(context: Context) {
        if (tienePermisosUbicacion(context)) {
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            obtenerUltimaUbicacionConocida(context)
        }
    }

    fun establecerUbicacionSeleccionada(latitud: Double, longitud: Double) {
        _ubicacionSeleccionada.value = LatLng(latitud, longitud)
    }

    fun seleccionarUbicacion(latLng: LatLng) {
        _ubicacionSeleccionada.value = latLng
    }

    fun obtenerUbicacionActual(context: Context) {
        _estaCargando.value = true
        _error.value = null

        if (tienePermisosUbicacion(context)) {
            if (estaGPSHabilitado(context)) {
                obtenerUbicacionPrecisa(context)
            } else {
                _error.value = "El GPS está desactivado. Actívalo para obtener tu ubicación."
                _estaCargando.value = false
            }
        } else {
            _error.value = "Se necesitan permisos de ubicación"
            _estaCargando.value = false
        }
    }

    private fun tienePermisosUbicacion(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun estaGPSHabilitado(context: Context): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    @SuppressLint("MissingPermission")
    private fun obtenerUbicacionPrecisa(context: Context) {
        viewModelScope.launch {
            try {
                // Detener cualquier callback anterior
                locationCallback?.let {
                    fusedLocationClient?.removeLocationUpdates(it)
                }

                val locationRequest = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        10000L
                    ).apply {
                        setMinUpdateIntervalMillis(5000L)
                        setWaitForAccurateLocation(true)
                    }.build()
                } else {
                    LocationRequest.create().apply {
                        priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                        interval = 10000L
                        fastestInterval = 5000L
                    }
                }

                locationCallback = object : LocationCallback() {
                    override fun onLocationResult(locationResult: LocationResult) {
                        locationResult.lastLocation?.let { location ->
                            _ubicacionActual.value = location
                            _ubicacionSeleccionada.value = LatLng(location.latitude, location.longitude)
                            _estaCargando.value = false

                            // Detener actualizaciones después de obtener una ubicación precisa
                            fusedLocationClient?.removeLocationUpdates(this)
                        }
                    }

                    override fun onLocationAvailability(availability: LocationAvailability) {
                        if (!availability.isLocationAvailable) {
                            _error.value = "Ubicación no disponible"
                            _estaCargando.value = false
                        }
                    }
                }

                fusedLocationClient?.requestLocationUpdates(
                    locationRequest,
                    locationCallback!!,
                    Looper.getMainLooper()
                )

                // También obtener la última ubicación conocida como respaldo
                fusedLocationClient?.lastLocation
                    ?.addOnSuccessListener { location ->
                        location?.let {
                            _ubicacionActual.value = it
                            _ubicacionSeleccionada.value = LatLng(it.latitude, it.longitude)
                        }
                        _estaCargando.value = false
                    }
                    ?.addOnFailureListener { e ->
                        _error.value = "Error al obtener ubicación: ${e.message}"
                        _estaCargando.value = false
                    }

            } catch (e: SecurityException) {
                _error.value = "Error de permisos: ${e.message}"
                _estaCargando.value = false
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
                _estaCargando.value = false
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun obtenerUltimaUbicacionConocida(context: Context) {
        if (tienePermisosUbicacion(context)) {
            try {
                fusedLocationClient?.lastLocation?.addOnSuccessListener { location ->
                    location?.let {
                        _ubicacionActual.value = it
                        _ubicacionSeleccionada.value = LatLng(it.latitude, it.longitude)
                    }
                }?.addOnFailureListener { e ->
                    // Solo registrar el error, no mostrar al usuario
                    println("Error al obtener última ubicación: ${e.message}")
                }
            } catch (e: SecurityException) {
                // No hacer nada si hay excepción de seguridad
                println("SecurityException al obtener última ubicación: ${e.message}")
            }
        }
    }

    fun establecerUbicacionManual(latitud: Double, longitud: Double) {
        _ubicacionSeleccionada.value = LatLng(latitud, longitud)
        val location = Location("manual")
        location.latitude = latitud
        location.longitude = longitud
        _ubicacionActual.value = location
    }

    fun limpiarError() {
        _error.value = null
    }

    override fun onCleared() {
        super.onCleared()
        // Limpiar callbacks al destruir el ViewModel
        locationCallback?.let {
            fusedLocationClient?.removeLocationUpdates(it)
        }
    }
}