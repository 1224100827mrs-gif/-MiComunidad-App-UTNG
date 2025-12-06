package mx.edu.utng.mrs.mycomunidad.datos.modelo

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Reporte(
    val id: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val tipo: TipoReporte = TipoReporte.OTRO,
    val gravedad: String = "Media",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val usuarioId: String = "",
    val usuarioNombre: String = "",
    val usuarioEmail: String = "",
    val fechaCreacion: Long = System.currentTimeMillis(),
    val fechaActualizacion: Long = System.currentTimeMillis(),
    val estado: EstadoReporte = EstadoReporte.PENDIENTE,
    val imagenUrls: List<String> = emptyList(),
    val comentarios: List<Comentario> = emptyList(),
    val meGustas: List<String> = emptyList() // Lista de user IDs que dieron like
) : Parcelable {

    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "titulo" to titulo,
            "descripcion" to descripcion,
            "tipo" to tipo.name,
            "gravedad" to gravedad,
            "latitud" to latitud,
            "longitud" to longitud,
            "usuarioId" to usuarioId,
            "usuarioNombre" to usuarioNombre,
            "usuarioEmail" to usuarioEmail,
            "fechaCreacion" to fechaCreacion,
            "fechaActualizacion" to fechaActualizacion,
            "estado" to estado.name,
            "imagenUrls" to imagenUrls,
            "comentarios" to comentarios.map { it.toMap() },
            "meGustas" to meGustas
        )
    }
}

enum class TipoReporte {
    BACHE, ALUMBRADO, BASURA, AGUA, OTRO
}

enum class EstadoReporte {
    PENDIENTE, APROBADO, RECHAZADO, RESUELTO
}