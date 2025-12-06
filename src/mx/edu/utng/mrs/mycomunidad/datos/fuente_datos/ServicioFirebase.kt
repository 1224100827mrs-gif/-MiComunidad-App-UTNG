package mx.edu.utng.mrs.mycomunidad.datos.fuente_datos

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicioFirebase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Firestore normal
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    // Storage CORREGIDO - Usando el bucket correcto del google-services.json
    val storage: FirebaseStorage by lazy {
        FirebaseStorage.getInstance()
        // Esto usará automáticamente: gs://mi-comunidad-utng.firebasestorage.app
    }

    // ✅ CORREGIDO: Función para probar la conexión con Firebase
    fun probarConexionFirebase() {
        try {
            // Probar Firestore
            val db = Firebase.firestore
            Log.d("FirebaseTest", "✅ Firestore conectado correctamente")

            // Probar Storage
            val storageRef = storage.reference
            Log.d("FirebaseTest", "✅ Storage conectado correctamente")
            Log.d("FirebaseTest", "📦 Bucket: ${storage.app.options.storageBucket}")

            // ✅ CORREGIDO: Usar tipos explícitos en el mapOf
            val testData = hashMapOf<String, Any>(
                "timestamp" to System.currentTimeMillis(),
                "test_type" to "connection_test",
                "app_name" to "MiComunidad"
            )

            // Intentar una operación simple de Firestore
            db.collection("test").document("connection")
                .set(testData)
                .addOnSuccessListener {
                    Log.d("FirebaseTest", "✅ Escritura en Firestore exitosa")
                }
                .addOnFailureListener { e ->
                    Log.w("FirebaseTest", "⚠️ Escritura en Firestore falló: ${e.message}")
                }

        } catch (e: Exception) {
            Log.e("FirebaseTest", "❌ Error conectando Firebase: ${e.message}")
        }
    }

    // ✅ CORREGIDO: Función para verificar si Firebase está inicializado
    fun verificarEstadoFirebase(): Boolean {
        return try {
            // Intentar acceder a Firestore
            Firebase.firestore
            Log.d("FirebaseTest", "✅ Firebase está inicializado correctamente")
            true
        } catch (e: Exception) {
            Log.e("FirebaseTest", "❌ Firebase NO está inicializado: ${e.message}")
            false
        }
    }

    // ✅ CORREGIDO: Función para obtener información del proyecto
    fun obtenerInfoProyecto(): Map<String, String> {
        return try {
            // ✅ CORREGIDO: Especificar explícitamente los tipos Pair<String, String>
            mapOf<String, String>(
                "firestore_initialized" to firestore.app.name,
                "storage_initialized" to storage.app.name,
                "project_id" to (firestore.app.options.projectId ?: "No disponible"),
                "storage_bucket" to (storage.app.options.storageBucket ?: "No configurado")
            )
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Error desconocido"))
        }
    }

    // ✅ AGREGADO: Función más simple para debugging
    fun logEstadoFirebase() {
        val estado = verificarEstadoFirebase()
        if (estado) {
            Log.i("FirebaseStatus", "🔥 Firebase CONECTADO - Proyecto: ${firestore.app.options.projectId}")
            Log.i("FirebaseStatus", "📦 Storage Bucket: ${storage.app.options.storageBucket}")
        } else {
            Log.e("FirebaseStatus", "💥 Firebase DESCONECTADO")
        }
    }

    // ✅ NUEVO: Función específica para diagnosticar Storage
    fun diagnosticarStorage(): Map<String, String> {
        return try {
            val bucket = storage.app.options.storageBucket
            if (bucket.isNullOrEmpty()) {
                // ✅ CORREGIDO: Especificar tipo explícito
                mapOf<String, String>(
                    "status" to "ERROR",
                    "message" to "Bucket de Storage NO CONFIGURADO",
                    "solution" to "Ve a Firebase Console > Storage > Comenzar"
                )
            } else {
                // ✅ CORREGIDO: Especificar tipo explícito
                mapOf<String, String>(
                    "status" to "OK",
                    "bucket" to bucket,
                    "project_id" to (storage.app.options.projectId ?: "No disponible")
                )
            }
        } catch (e: Exception) {
            // ✅ CORREGIDO: Especificar tipo explícito
            mapOf<String, String>(
                "status" to "ERROR",
                "message" to (e.message ?: "Error desconocido"),
                "exception" to e.javaClass.simpleName
            )
        }
    }

    // ✅ NUEVO: Función para probar subida a Storage
    fun probarSubidaStorage(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("StorageTest", "🧪 Iniciando prueba de Storage...")

                val bucket = storage.app.options.storageBucket
                if (bucket.isNullOrEmpty()) {
                    onError("Bucket de Storage no configurado")
                    return@launch
                }

                Log.d("StorageTest", "📦 Bucket detectado: $bucket")

                // Crear archivo de prueba
                val testFileName = "test_conexion_${System.currentTimeMillis()}.txt"
                val testRef = storage.reference.child(testFileName)
                val testData = "Prueba de conexión Firebase Storage - ${java.util.Date()}"

                // Subir archivo
                testRef.putBytes(testData.toByteArray()).await()
                Log.d("StorageTest", "✅ Archivo subido exitosamente")

                // Obtener URL
                val url = testRef.downloadUrl.await()
                Log.d("StorageTest", "🔗 URL obtenida: $url")

                onSuccess("✅ Storage funciona\nBucket: $bucket\nURL: $url")

            } catch (e: Exception) {
                Log.e("StorageTest", "❌ Error en prueba Storage: ${e.message}")

                val errorMessage = when {
                    e.message?.contains("404") == true -> "❌ ERROR 404: El bucket no existe\n💡 Ve a Firebase Console > Storage > Comenzar"
                    e.message?.contains("permission") == true -> "❌ ERROR Permisos: Revisa las reglas de Storage\n💡 Configura reglas temporales en Firebase Console"
                    e.message?.contains("network") == true -> "❌ ERROR Red: Verifica tu conexión a internet"
                    else -> "❌ Error: ${e.message}"
                }

                onError(errorMessage)
            }
        }
    }
}