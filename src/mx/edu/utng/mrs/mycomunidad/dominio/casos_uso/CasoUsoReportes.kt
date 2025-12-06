package mx.edu.utng.mrs.mycomunidad.dominio.casos_uso
/*
import android.net.Uri
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import javax.inject.Inject

class CasoUsoReportes @Inject constructor(
    private val repositorioReportes: RepositorioReportes
) {

    suspend fun crearReporte(
        titulo: String,
        descripcion: String,
        tipo: TipoReporte,
        gravedad: String,
        latitud: Double,
        longitud: Double,
        imagenes: List<Uri> = emptyList()
    ): Result<Reporte> {
        // Validaciones de negocio
        if (titulo.length < 5) {
            return Result.failure(Exception("El título debe tener al menos 5 caracteres"))
        }
        if (descripcion.length < 10) {
            return Result.failure(Exception("La descripción debe tener al menos 10 caracteres"))
        }

        return repositorioReportes.crearReporte(
            titulo = titulo,
            descripcion = descripcion,
            tipo = tipo,
            gravedad = gravedad,
            latitud = latitud,
            longitud = longitud,
            imagenes = imagenes
        )
    }

    // ✅ CORREGIDO: SUSPEND - Lista directa
    suspend fun obtenerTodosLosReportes(): List<Reporte> {
        return repositorioReportes.obtenerTodosLosReportes()
    }

    // ✅ CORREGIDO: SUSPEND - Lista directa
    suspend fun obtenerReportesPendientes(): List<Reporte> {
        return repositorioReportes.obtenerReportesPendientes()
    }

    // ✅ CORREGIDO: SUSPEND - Lista directa
    suspend fun obtenerReportesAprobados(): List<Reporte> {
        return repositorioReportes.obtenerReportesAprobados()
    }

    suspend fun obtenerReportePorId(reporteId: String): Reporte? {
        return repositorioReportes.obtenerReportePorId(reporteId)
    }

    suspend fun agregarComentario(
        reporteId: String,
        texto: String,
        usuarioId: String,
        usuarioNombre: String
    ): Result<Boolean> {
        if (texto.isBlank()) {
            return Result.failure(Exception("El comentario no puede estar vacío"))
        }

        return repositorioReportes.agregarComentario(
            reporteId = reporteId,
            comentario = texto,
            usuarioId = usuarioId,
            usuarioNombre = usuarioNombre
        )
    }

    suspend fun actualizarEstadoReporte(reporteId: String, estado: EstadoReporte): Result<Boolean> {
        return repositorioReportes.actualizarEstadoReporte(reporteId, estado)
    }

    suspend fun eliminarReporte(reporteId: String, usuarioId: String, esAdmin: Boolean): Result<Boolean> {
        return repositorioReportes.eliminarReporte(reporteId, usuarioId, esAdmin)
    }

    // ✅ CORREGIDO: SUSPEND - Lista directa
    suspend fun obtenerReportesPorUsuario(usuarioId: String): List<Reporte> {
        return repositorioReportes.obtenerReportesPorUsuario(usuarioId)
    }

    // ✅ CORREGIDO: SUSPEND - Lista directa
    suspend fun obtenerReportesPorTipo(tipo: TipoReporte): List<Reporte> {
        return repositorioReportes.obtenerReportesPorTipo(tipo)
    }

    suspend fun obtenerEstadisticas(): Map<String, Any> {
        return repositorioReportes.obtenerEstadisticas()
    }

    suspend fun actualizarReporte(
        reporteId: String,
        titulo: String,
        descripcion: String,
        tipo: TipoReporte
    ): Result<Boolean> {
        // Validaciones de negocio
        if (titulo.length < 5) {
            return Result.failure(Exception("El título debe tener al menos 5 caracteres"))
        }
        if (descripcion.length < 10) {
            return Result.failure(Exception("La descripción debe tener al menos 10 caracteres"))
        }

        return repositorioReportes.actualizarReporte(
            reporteId = reporteId,
            titulo = titulo,
            descripcion = descripcion,
            tipo = tipo
        )
    }
}
*/