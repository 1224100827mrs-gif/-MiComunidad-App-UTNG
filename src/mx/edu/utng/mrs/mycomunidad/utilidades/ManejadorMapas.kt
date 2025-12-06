package mx.edu.utng.mrs.mycomunidad.utilidades

import android.content.Context
import android.location.Geocoder
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Ubicacion
import java.util.Locale

class ManejadorMapas(private val context: Context) {

    private val geocoder = Geocoder(context, Locale.getDefault())

    suspend fun obtenerDireccionDesdeCoordenadas(latitud: Double, longitud: Double): String {
        return withContext(Dispatchers.IO) {
            try {
                val direcciones = geocoder.getFromLocation(latitud, longitud, 1)
                if (!direcciones.isNullOrEmpty()) {
                    val direccion = direcciones[0]
                    val calle = direccion.thoroughfare ?: ""
                    val numero = direccion.subThoroughfare ?: ""
                    val colonia = direccion.subLocality ?: ""
                    val ciudad = direccion.locality ?: ""

                    buildString {
                        if (calle.isNotBlank()) append(calle)
                        if (numero.isNotBlank()) append(" #$numero")
                        if (colonia.isNotBlank()) append(", $colonia")
                        if (ciudad.isNotBlank()) append(", $ciudad")
                    }.ifBlank { "Ubicación seleccionada" }
                } else {
                    "Ubicación no encontrada"
                }
            } catch (e: Exception) {
                "Error obteniendo dirección: ${e.message}"
            }
        }
    }

    suspend fun obtenerCoordenadasDesdeDireccion(direccion: String): LatLng? {
        return withContext(Dispatchers.IO) {
            try {
                val direcciones = geocoder.getFromLocationName(direccion, 1)
                if (!direcciones.isNullOrEmpty()) {
                    val ubicacion = direcciones[0]
                    LatLng(ubicacion.latitude, ubicacion.longitude)
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    fun calcularDistancia(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val radioTierra = 6371 // Radio de la Tierra en kilómetros

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)

        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

        return radioTierra * c
    }

    fun crearUbicacion(latLng: LatLng, direccion: String): Ubicacion {
        return Ubicacion(
            latitud = latLng.latitude,
            longitud = latLng.longitude,
            direccion = direccion
        )
    }
}