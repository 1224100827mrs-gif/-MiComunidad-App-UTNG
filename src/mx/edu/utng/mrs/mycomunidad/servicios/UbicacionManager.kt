
package mx.edu.utng.mrs.mycomunidad.servicios

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.OnTokenCanceledListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicioUbicacionManager @Inject constructor(
    private val context: Context
) {
    private val clienteUbicacion: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    private val solicitudUbicacion = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        10000L
    ).apply {
        setMinUpdateIntervalMillis(5000L)
        setWaitForAccurateLocation(true)
    }.build()

    @SuppressLint("MissingPermission")
    fun obtenerUbicacionActualUnaVez(): Flow<Location> = callbackFlow {
        if (!tienePermisosUbicacion()) {
            close(Exception("Permisos de ubicación no concedidos"))
            return@callbackFlow
        }

        val cancellationTokenSource = CancellationTokenSource()

        clienteUbicacion.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location ->
            if (location != null) {
                trySend(location)
                close()
            } else {
                close(Exception("No se pudo obtener la ubicación"))
            }
        }.addOnFailureListener { exception ->
            close(exception)
        }

        awaitClose {
            cancellationTokenSource.cancel()
        }
    }

    @SuppressLint("MissingPermission")
    fun monitorearUbicacionEnTiempoReal(): Flow<Location> = callbackFlow {
        if (!tienePermisosUbicacion()) {
            close(Exception("Permisos de ubicación no concedidos"))
            return@callbackFlow
        }

        val callback = object : LocationCallback() {
            override fun onLocationResult(resultado: LocationResult) {
                resultado.locations.lastOrNull()?.let { ubicacion ->
                    trySend(ubicacion)
                }
            }
        }

        clienteUbicacion.requestLocationUpdates(
            solicitudUbicacion,
            callback,
            Looper.getMainLooper()
        ).addOnFailureListener { exception ->
            close(exception)
        }

        awaitClose {
            clienteUbicacion.removeLocationUpdates(callback)
        }
    }

    private fun tienePermisosUbicacion(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun obtenerUltimaUbicacionConocida(): Location? {
        return if (tienePermisosUbicacion()) {
            try {
                clienteUbicacion.lastLocation.await()
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }
}