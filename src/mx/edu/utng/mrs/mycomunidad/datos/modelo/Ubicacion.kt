package mx.edu.utng.mrs.mycomunidad.datos.modelo

import android.os.Parcelable
import kotlinx.parcelize.Parcelize // ✅ CORRECTO

@Parcelize
data class Ubicacion(
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val direccion: String = ""
) : Parcelable
