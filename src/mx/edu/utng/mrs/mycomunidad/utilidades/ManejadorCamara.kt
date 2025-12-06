package mx.edu.utng.mrs.mycomunidad.utilidades

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ManejadorCamara(private val context: Context) {

    private var uriFotoTemporal: Uri? = null

    @Composable
    fun recordatorioTomarFoto(
        onFotoTomada: (ByteArray) -> Unit,
        onError: (String) -> Unit
    ): TomarFotoLauncher {
        val actividad = LocalContext.current as ComponentActivity

        val launcherCamara = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture(),
            onResult = { exito ->
                if (exito) {
                    uriFotoTemporal?.let { uri ->
                        try {
                            val inputStream = context.contentResolver.openInputStream(uri)
                            val bytesFoto = inputStream?.leerBytes()
                            if (bytesFoto != null) {
                                onFotoTomada(bytesFoto)
                            } else {
                                onError("No se pudo leer la foto")
                            }
                        } catch (e: Exception) {
                            onError("Error al procesar la foto: ${e.message}")
                        } finally {
                            eliminarFotoTemporal()
                        }
                    }
                } else {
                    onError("No se pudo tomar la foto")
                }
            }
        )

        val launcherGaleria = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
            onResult = { uri ->
                if (uri != null) {
                    try {
                        val inputStream = context.contentResolver.openInputStream(uri)
                        val bytesFoto = inputStream?.leerBytes()
                        if (bytesFoto != null) {
                            onFotoTomada(bytesFoto)
                        } else {
                            onError("No se pudo leer la imagen")
                        }
                    } catch (e: Exception) {
                        onError("Error al procesar la imagen: ${e.message}")
                    }
                }
            }
        )

        return remember {
            TomarFotoLauncher(
                onAbrirCamara = {
                    try {
                        uriFotoTemporal = crearArchivoFotoTemporal()
                        launcherCamara.launch(uriFotoTemporal)
                    } catch (e: Exception) {
                        onError("Error al abrir la cámara: ${e.message}")
                    }
                },
                onAbrirGaleria = {
                    launcherGaleria.launch("image/*")
                }
            )
        }
    }

    private fun crearArchivoFotoTemporal(): Uri {
        val tiempo = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val nombreArchivo = "JPEG_${tiempo}_"
        val directorio = context.externalCacheDir ?: context.cacheDir
        val archivo = File.createTempFile(nombreArchivo, ".jpg", directorio)

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            archivo
        )
    }

    private fun InputStream.leerBytes(): ByteArray {
        return use { inputStream ->
            ByteArrayOutputStream().use { outputStream ->
                val buffer = ByteArray(1024)
                var longitud: Int
                while (inputStream.read(buffer).also { longitud = it } != -1) {
                    outputStream.write(buffer, 0, longitud)
                }
                outputStream.toByteArray()
            }
        }
    }

    private fun eliminarFotoTemporal() {
        uriFotoTemporal?.let { uri ->
            try {
                context.contentResolver.delete(uri, null, null)
            } catch (e: Exception) {
                // Ignorar error al eliminar archivo temporal
            }
        }
        uriFotoTemporal = null
    }
}

data class TomarFotoLauncher(
    val onAbrirCamara: () -> Unit,
    val onAbrirGaleria: () -> Unit
)

// Extensión para comprimir imagen si es muy grande
fun ByteArray.comprimirImagen(maxSizeKB: Int = 500): ByteArray {
    if (this.size <= maxSizeKB * 1024) {
        return this
    }

    // Aquí podrías implementar compresión de imagen
    // Por simplicidad, retornamos los bytes originales
    // En una implementación real, usarías BitmapFactory para comprimir
    return this
}