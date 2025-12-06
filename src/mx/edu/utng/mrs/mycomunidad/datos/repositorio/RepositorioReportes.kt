package mx.edu.utng.mrs.mycomunidad.datos.repositorio

import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import mx.edu.utng.mrs.mycomunidad.datos.fuente_datos.ServicioFirebase
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Comentario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import java.util.*
import javax.inject.Inject

class RepositorioReportes @Inject constructor(
    private val servicioFirebase: ServicioFirebase
) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage: FirebaseStorage get() = servicioFirebase.storage

    companion object {
        private const val TAG = "RepositorioReportes"
    }

    suspend fun crearReporte(
        titulo: String,
        descripcion: String,
        tipo: TipoReporte,
        gravedad: String,
        latitud: Double,
        longitud: Double,
        imagenes: List<Uri> = emptyList()
    ): Result<Reporte> {
        return try {
            Log.d(TAG, "🔄 Iniciando creación de reporte...")

            val usuario = auth.currentUser
            if (usuario == null) {
                Log.e(TAG, "❌ Usuario no autenticado")
                return Result.failure(Exception("Usuario no autenticado"))
            }

            // ✅ CORREGIDO: Obtener información COMPLETA del usuario
            Log.d(TAG, "👤 Información del usuario Firebase:")
            Log.d(TAG, "   ID: ${usuario.uid}")
            Log.d(TAG, "   DisplayName: ${usuario.displayName ?: "NULO"}")
            Log.d(TAG, "   Email: ${usuario.email ?: "NULO"}")

            // ✅ CORREGIDO: Obtener información REAL del usuario desde Firestore
            var nombreUsuario = usuario.displayName
            var emailUsuario = usuario.email

            try {
                // Buscar información adicional en la colección "usuarios"
                val usuarioDoc = db.collection("usuarios")
                    .whereEqualTo("userId", usuario.uid)
                    .limit(1)
                    .get()
                    .await()

                if (!usuarioDoc.isEmpty && usuarioDoc.documents.isNotEmpty()) {
                    val doc = usuarioDoc.documents[0]
                    val nombreFirestore = doc.getString("nombre") ?: doc.getString("nombreCompleto")
                    val emailFirestore = doc.getString("email")

                    if (!nombreFirestore.isNullOrBlank()) {
                        nombreUsuario = nombreFirestore
                        Log.d(TAG, "✅ Nombre obtenido de Firestore: $nombreUsuario")
                    }

                    if (!emailFirestore.isNullOrBlank()) {
                        emailUsuario = emailFirestore
                        Log.d(TAG, "✅ Email obtenido de Firestore: $emailUsuario")
                    }
                } else {
                    Log.w(TAG, "⚠️ No se encontró documento de usuario en Firestore para ID: ${usuario.uid}")
                    Log.w(TAG, "🔍 Intentando con documento directo...")

                    // Intentar con documento directo
                    try {
                        val directDoc = db.collection("usuarios")
                            .document(usuario.uid)
                            .get()
                            .await()

                        if (directDoc.exists()) {
                            val nombreDirecto = directDoc.getString("nombre") ?: directDoc.getString("nombreCompleto")
                            val emailDirecto = directDoc.getString("email")

                            if (!nombreDirecto.isNullOrBlank()) {
                                nombreUsuario = nombreDirecto
                                Log.d(TAG, "✅ Nombre obtenido de documento directo: $nombreUsuario")
                            }

                            if (!emailDirecto.isNullOrBlank()) {
                                emailUsuario = emailDirecto
                                Log.d(TAG, "✅ Email obtenido de documento directo: $emailUsuario")
                            }
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "⚠️ Error obteniendo usuario por documento directo: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "⚠️ Error obteniendo usuario de Firestore: ${e.message}")
            }

            // ✅ Usar valores REALES o por defecto si no se encontró información
            val nombreFinal = if (nombreUsuario.isNullOrBlank()) {
                "Usuario ${usuario.uid.take(8)}..."
            } else {
                nombreUsuario
            }

            val emailFinal = if (emailUsuario.isNullOrBlank()) {
                "usuario@example.com"
            } else {
                emailUsuario
            }

            Log.d(TAG, "👤 Información FINAL para reporte:")
            Log.d(TAG, "   Nombre: $nombreFinal")
            Log.d(TAG, "   Email: $emailFinal")

            // Subir imágenes
            val urlsImagenes = mutableListOf<String>()
            if (imagenes.isNotEmpty()) {
                Log.d(TAG, "📤 Subiendo ${imagenes.size} imagen(es)...")
                for ((index, uri) in imagenes.withIndex()) {
                    try {
                        val url = subirImagen(uri)
                        if (url.startsWith("http")) {
                            urlsImagenes.add(url)
                            Log.d(TAG, "✅ Imagen $index subida: $url")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "❌ Error subiendo imagen $index: ${e.message}")
                    }
                }
            }

            // ✅ CORREGIDO: Crear el reporte con información REAL del usuario
            val reporte = Reporte(
                id = UUID.randomUUID().toString(),
                titulo = titulo,
                descripcion = descripcion,
                tipo = tipo,
                gravedad = gravedad,
                latitud = latitud,
                longitud = longitud,
                usuarioId = usuario.uid,
                usuarioNombre = nombreFinal,  // ✅ Nombre real
                usuarioEmail = emailFinal,    // ✅ Email real
                fechaCreacion = System.currentTimeMillis(),
                fechaActualizacion = System.currentTimeMillis(),
                estado = EstadoReporte.PENDIENTE,
                imagenUrls = urlsImagenes,
                comentarios = emptyList(),
                meGustas = emptyList()
            )

            Log.d(TAG, "💾 Guardando reporte en Firestore:")
            Log.d(TAG, "   ID: ${reporte.id}")
            Log.d(TAG, "   Título: ${reporte.titulo}")
            Log.d(TAG, "   Usuario Nombre: ${reporte.usuarioNombre}")
            Log.d(TAG, "   Usuario Email: ${reporte.usuarioEmail}")
            Log.d(TAG, "   Usuario ID: ${reporte.usuarioId}")

            // ✅ CORREGIDO: Verificar datos antes de guardar
            val datosParaGuardar = reporte.toMap()
            Log.d(TAG, "📝 DATOS A GUARDAR (VERIFICACIÓN):")
            Log.d(TAG, "   usuarioNombre: ${datosParaGuardar["usuarioNombre"]}")
            Log.d(TAG, "   usuarioEmail: ${datosParaGuardar["usuarioEmail"]}")
            Log.d(TAG, "   usuarioId: ${datosParaGuardar["usuarioId"]}")

            // Guardar en Firestore
            db.collection("reportes")
                .document(reporte.id)
                .set(datosParaGuardar)
                .await()

            Log.d(TAG, "✅ Reporte creado exitosamente: ${reporte.id}")
            Result.success(reporte)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error creando reporte: ${e.message}")
            Log.e(TAG, "📝 Stack trace completo:", e)
            Result.failure(e)
        }
    }

    private suspend fun subirImagen(uri: Uri): String {
        return try {
            val extension = when {
                uri.toString().contains(".png") -> "png"
                uri.toString().contains(".jpeg") -> "jpeg"
                else -> "jpg"
            }
            val nombreArchivo = "reportes/${UUID.randomUUID()}.$extension"

            val referencia = storage.reference.child(nombreArchivo)
            val uploadTask = referencia.putFile(uri)
            uploadTask.await()

            val url = referencia.downloadUrl.await()
            url.toString()
        } catch (e: Exception) {
            throw Exception("Error al subir imagen: ${e.message}")
        }
    }

    suspend fun obtenerReportePorId(reporteId: String): Reporte? {
        return try {
            Log.d(TAG, "🔍 Obteniendo reporte por ID: $reporteId")

            val documento = db.collection("reportes")
                .document(reporteId)
                .get()
                .await()

            if (documento.exists()) {
                // ✅ Convertir a Reporte
                val reporte = documento.toReporte()

                // ✅ DIAGNÓSTICO: Verificar información del usuario
                Log.d(TAG, "✅ Reporte obtenido por ID:")
                Log.d(TAG, "   Título: ${reporte.titulo}")
                Log.d(TAG, "   Usuario Nombre: ${reporte.usuarioNombre}")
                Log.d(TAG, "   Usuario Email: ${reporte.usuarioEmail}")
                Log.d(TAG, "   Usuario ID: ${reporte.usuarioId}")
                Log.d(TAG, "   ¿Nombre vacío?: ${reporte.usuarioNombre.isBlank()}")

                // ✅ Si el nombre está vacío, intentar obtenerlo desde otra fuente
                if (reporte.usuarioNombre.isBlank() || reporte.usuarioNombre == "Usuario") {
                    Log.w(TAG, "⚠️ Nombre de usuario está vacío o es 'Usuario'")
                    Log.w(TAG, "🔄 Intentando obtener información adicional...")

                    // Intentar obtener nombre desde la colección "usuarios"
                    try {
                        val usuarioDoc = db.collection("usuarios")
                            .document(reporte.usuarioId)
                            .get()
                            .await()

                        if (usuarioDoc.exists()) {
                            val nombreCompleto = usuarioDoc.getString("nombre") ?:
                            usuarioDoc.getString("nombreCompleto") ?:
                            usuarioDoc.getString("displayName")

                            if (!nombreCompleto.isNullOrBlank()) {
                                // Actualizar el nombre en el reporte
                                Log.d(TAG, "✅ Nombre obtenido de colección usuarios: $nombreCompleto")
                                // Crear nuevo reporte con nombre actualizado
                                return reporte.copy(usuarioNombre = nombreCompleto)
                            }
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "⚠️ No se pudo obtener nombre adicional: ${e.message}")
                    }
                }

                reporte
            } else {
                Log.w(TAG, "❌ Reporte no encontrado: $reporteId")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo reporte por ID: ${e.message}")
            null
        }
    }

    suspend fun obtenerReportesPorUsuario(usuarioId: String): List<Reporte> {
        return try {
            Log.d(TAG, "🔍 Obteniendo reportes para usuario: $usuarioId")

            val snapshot = db.collection("reportes")
                .whereEqualTo("usuarioId", usuarioId)
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get()
                .await()

            val reportes = snapshot.documents.mapNotNull { documento ->
                try {
                    val reporte = documento.toReporte()

                    // ✅ DIAGNÓSTICO para cada reporte
                    Log.d(TAG, "   📋 Reporte: ${reporte.titulo}")
                    Log.d(TAG, "      👤 Usuario: ${reporte.usuarioNombre}")
                    Log.d(TAG, "      📧 Email: ${reporte.usuarioEmail}")

                    reporte
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Error convirtiendo documento: ${e.message}")
                    null
                }
            }

            Log.d(TAG, "✅ Total reportes encontrados: ${reportes.size}")
            reportes
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo reportes por usuario: ${e.message}")
            emptyList()
        }
    }

    suspend fun obtenerTodosLosReportes(): List<Reporte> {
        return try {
            Log.d(TAG, "🔍 Obteniendo TODOS los reportes...")

            val snapshot = db.collection("reportes")
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get()
                .await()

            val reportes = snapshot.documents.map { documento ->
                documento.toReporte()
            }

            // ✅ DIAGNÓSTICO: Mostrar información de usuarios
            Log.d(TAG, "📊 RESUMEN DE REPORTES (${reportes.size}):")
            reportes.take(5).forEachIndexed { index, reporte ->
                Log.d(TAG, "   #${index + 1}: '${reporte.titulo}'")
                Log.d(TAG, "      👤 Por: ${reporte.usuarioNombre}")
                Log.d(TAG, "      📧 Email: ${reporte.usuarioEmail}")
            }

            reportes
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo todos los reportes: ${e.message}")
            emptyList()
        }
    }

    suspend fun obtenerReportesPublicos(): List<Reporte> {
        return try {
            val snapshot = db.collection("reportes")
                .whereIn("estado", listOf(EstadoReporte.APROBADO.name, EstadoReporte.RESUELTO.name))
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.map { documento ->
                documento.toReporte()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun obtenerReportesPorEstado(estado: EstadoReporte): List<Reporte> {
        return try {
            val snapshot = db.collection("reportes")
                .whereEqualTo("estado", estado.name)
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.map { documento ->
                documento.toReporte()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun editarReporte(
        reporteId: String,
        titulo: String,
        descripcion: String,
        tipo: TipoReporte,
        gravedad: String,
        latitud: Double,
        longitud: Double
    ): Result<Boolean> {
        return try {
            val usuarioId = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no autenticado"))
            val reporte = obtenerReportePorId(reporteId)

            if (reporte != null && reporte.usuarioId == usuarioId) {
                val updates = hashMapOf<String, Any>(
                    "titulo" to titulo,
                    "descripcion" to descripcion,
                    "tipo" to tipo.name,
                    "gravedad" to gravedad,
                    "latitud" to latitud,
                    "longitud" to longitud,
                    "fechaActualizacion" to System.currentTimeMillis()
                )

                db.collection("reportes")
                    .document(reporteId)
                    .update(updates)
                    .await()

                Result.success(true)
            } else {
                Result.failure(Exception("No tienes permisos para editar este reporte"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarEstadoReporte(reporteId: String, estado: EstadoReporte): Result<Boolean> {
        return try {
            db.collection("reportes")
                .document(reporteId)
                .update("estado", estado.name)
                .await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun alternarMeGusta(reporteId: String): Result<Boolean> {
        return try {
            val usuarioId = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no autenticado"))
            val reporte = obtenerReportePorId(reporteId)

            reporte?.let {
                val meGustas = it.meGustas.toMutableList()
                if (meGustas.contains(usuarioId)) {
                    meGustas.remove(usuarioId)
                } else {
                    meGustas.add(usuarioId)
                }

                db.collection("reportes")
                    .document(reporteId)
                    .update("meGustas", meGustas)
                    .await()

                Result.success(true)
            } ?: Result.failure(Exception("Reporte no encontrado"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarReporte(reporteId: String): Result<Boolean> {
        return try {
            val usuarioId = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no autenticado"))
            val reporte = obtenerReportePorId(reporteId)

            if (reporte != null && reporte.usuarioId == usuarioId) {
                // Eliminar imágenes del Storage
                reporte.imagenUrls.forEach { url ->
                    try {
                        storage.getReferenceFromUrl(url).delete().await()
                    } catch (e: Exception) {
                        // Ignorar errores al eliminar imágenes
                    }
                }

                // Eliminar documento de Firestore
                db.collection("reportes")
                    .document(reporteId)
                    .delete()
                    .await()

                Result.success(true)
            } else {
                Result.failure(Exception("No tienes permisos para eliminar este reporte"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun agregarComentario(
        reporteId: String,
        comentario: String,
        usuarioId: String,
        usuarioNombre: String
    ): Result<Boolean> {
        return try {
            val comentarioData = mapOf(
                "id" to UUID.randomUUID().toString(),
                "texto" to comentario,
                "usuarioId" to usuarioId,
                "usuarioNombre" to usuarioNombre,
                "fecha" to System.currentTimeMillis(),
                "editado" to false
            )

            db.collection("reportes")
                .document(reporteId)
                .update("comentarios", FieldValue.arrayUnion(comentarioData))
                .await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarReporte(
        reporteId: String,
        titulo: String,
        descripcion: String,
        tipo: TipoReporte
    ): Result<Boolean> {
        return try {
            val updates = hashMapOf<String, Any>(
                "titulo" to titulo,
                "descripcion" to descripcion,
                "tipo" to tipo.name
            )

            db.collection("reportes")
                .document(reporteId)
                .update(updates)
                .await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun probarStorage(): Result<String> {
        return try {
            val testRef = storage.reference.child("test/${System.currentTimeMillis()}.txt")
            val testData = "Prueba de conexión Firebase Storage ${System.currentTimeMillis()}"

            testRef.putBytes(testData.toByteArray()).await()
            val url = testRef.downloadUrl.await()

            Result.success("Storage funciona correctamente. URL: $url")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ✅ FUNCIÓN MEJORADA para convertir DocumentSnapshot a Reporte
    private fun com.google.firebase.firestore.DocumentSnapshot.toReporte(): Reporte {
        return try {
            // ✅ 1. Obtener datos básicos
            val id = getString("id") ?: this.id
            val titulo = getString("titulo") ?: "Sin título"
            val descripcion = getString("descripcion") ?: "Sin descripción"

            // ✅ 2. Tipo
            val tipo = try {
                TipoReporte.valueOf(getString("tipo") ?: "OTRO")
            } catch (e: Exception) {
                TipoReporte.OTRO
            }

            // ✅ 3. Datos de ubicación
            val gravedad = getString("gravedad") ?: "Media"
            val latitud = getDouble("latitud") ?: 0.0
            val longitud = getDouble("longitud") ?: 0.0

            // ✅ 4. DATOS DEL USUARIO (CORREGIDO)
            val usuarioId = getString("usuarioId") ?: ""

            // ✅ Intentar obtener nombre de usuario de diferentes campos
            val usuarioNombre = when {
                !getString("usuarioNombre").isNullOrBlank() -> getString("usuarioNombre")!!
                !getString("nombreUsuario").isNullOrBlank() -> getString("nombreUsuario")!!
                !getString("userName").isNullOrBlank() -> getString("userName")!!
                !getString("displayName").isNullOrBlank() -> getString("displayName")!!
                !getString("authorName").isNullOrBlank() -> getString("authorName")!!
                else -> "Usuario ${usuarioId.take(8)}..."
            }

            // ✅ Intentar obtener email de usuario de diferentes campos
            val usuarioEmail = when {
                !getString("usuarioEmail").isNullOrBlank() -> getString("usuarioEmail")!!
                !getString("email").isNullOrBlank() -> getString("email")!!
                !getString("userEmail").isNullOrBlank() -> getString("userEmail")!!
                else -> "usuario@example.com"
            }

            // ✅ 5. Fechas
            val fechaCreacion = getLong("fechaCreacion") ?: System.currentTimeMillis()
            val fechaActualizacion = getLong("fechaActualizacion") ?: System.currentTimeMillis()

            // ✅ 6. Estado
            val estado = try {
                EstadoReporte.valueOf(getString("estado") ?: "PENDIENTE")
            } catch (e: Exception) {
                EstadoReporte.PENDIENTE
            }

            // ✅ 7. Imágenes
            val imagenUrls = mutableListOf<String>()
            val imagenesData = get("imagenUrls")

            when (imagenesData) {
                is List<*> -> {
                    imagenesData.forEach { item ->
                        when (item) {
                            is String -> imagenUrls.add(item)
                            is Map<*, *> -> {
                                val url = item["url"] as? String
                                url?.let { imagenUrls.add(it) }
                            }
                        }
                    }
                }
                is ArrayList<*> -> {
                    imagenesData.forEach { item ->
                        if (item is String) {
                            imagenUrls.add(item)
                        }
                    }
                }
            }

            // ✅ 8. Comentarios
            val comentariosFirestore = get("comentarios") as? List<Map<String, Any>> ?: emptyList()
            val comentarios = comentariosFirestore.mapNotNull { mapaComentario ->
                try {
                    Comentario(
                        id = mapaComentario["id"] as? String ?: "",
                        texto = mapaComentario["texto"] as? String ?: "",
                        usuarioId = mapaComentario["usuarioId"] as? String ?: "",
                        usuarioNombre = mapaComentario["usuarioNombre"] as? String ?: "Usuario",
                        fecha = mapaComentario["fecha"] as? Long ?: System.currentTimeMillis(),
                        editado = mapaComentario["editado"] as? Boolean ?: false
                    )
                } catch (e: Exception) {
                    null
                }
            }

            // ✅ 9. Me gustas
            val meGustas = (get("meGustas") as? List<String>) ?: emptyList()

            // ✅ 10. Crear Reporte
            Reporte(
                id = id,
                titulo = titulo,
                descripcion = descripcion,
                tipo = tipo,
                gravedad = gravedad,
                latitud = latitud,
                longitud = longitud,
                usuarioId = usuarioId,
                usuarioNombre = usuarioNombre,
                usuarioEmail = usuarioEmail,
                fechaCreacion = fechaCreacion,
                fechaActualizacion = fechaActualizacion,
                estado = estado,
                imagenUrls = imagenUrls,
                comentarios = comentarios,
                meGustas = meGustas
            )

        } catch (e: Exception) {
            Log.e(TAG, "❌ ERROR en toReporte: ${e.message}")

            // Retornar un reporte mínimo en caso de error
            Reporte(
                id = this.id,
                titulo = "Error al cargar",
                descripcion = "No se pudo cargar la información del reporte",
                tipo = TipoReporte.OTRO,
                gravedad = "Media",
                latitud = 0.0,
                longitud = 0.0,
                usuarioId = "",
                usuarioNombre = "Usuario",
                usuarioEmail = "",
                fechaCreacion = System.currentTimeMillis(),
                fechaActualizacion = System.currentTimeMillis(),
                estado = EstadoReporte.PENDIENTE,
                imagenUrls = emptyList(),
                comentarios = emptyList(),
                meGustas = emptyList()
            )
        }
    }
}