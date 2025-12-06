package mx.edu.utng.mrs.mycomunidad.datos.modelo

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Comentario(
    val id: String = "",
    val texto: String = "",
    val usuarioId: String = "",
    val usuarioNombre: String = "",
    val fecha: Long = System.currentTimeMillis(),
    val editado: Boolean = false,
    val fechaEdicion: Long? = null
) : Parcelable {

    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "texto" to texto,
            "usuarioId" to usuarioId,
            "usuarioNombre" to usuarioNombre,
            "fecha" to fecha,
            "editado" to editado,
            "fechaEdicion" to (fechaEdicion ?: fecha)
        )
    }
}