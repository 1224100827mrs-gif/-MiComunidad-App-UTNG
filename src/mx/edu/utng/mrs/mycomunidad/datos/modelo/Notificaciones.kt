package mx.edu.utng.mrs.mycomunidad.datos.modelo

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Notificacion(
    val id: String = "",
    val titulo: String = "",
    val mensaje: String = "",
    val tipo: String = "general", // "nuevo_reporte", "actualizacion_reporte", "nuevo_comentario", "reporte_resuelto"
    val usuarioId: String = "", // Usuario destinatario
    val datosExtra: Map<String, String> = emptyMap(),
    val fecha: Long = System.currentTimeMillis(),
    val leida: Boolean = false
) : Parcelable {

    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "titulo" to titulo,
            "mensaje" to mensaje,
            "tipo" to tipo,
            "usuarioId" to usuarioId,
            "datosExtra" to datosExtra,
            "fecha" to fecha,
            "leida" to leida
        )
    }
}