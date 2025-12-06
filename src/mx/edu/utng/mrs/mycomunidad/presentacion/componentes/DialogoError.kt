package mx.edu.utng.mrs.mycomunidad.presentacion.componentes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun DialogoError(
    titulo: String = "Error",
    mensaje: String,
    icono: ImageVector = Icons.Filled.Error,
    tipoDialogo: TipoDialogo = TipoDialogo.ERROR,
    textoConfirmar: String = "Aceptar",
    textoCancelar: String? = null,
    onCerrar: () -> Unit,
    onConfirmar: () -> Unit = onCerrar,
    onCancelar: () -> Unit = onCerrar
) {

    val colorIcono = when (tipoDialogo) {
        TipoDialogo.ERROR -> MaterialTheme.colorScheme.error
        TipoDialogo.ADVERTENCIA -> MaterialTheme.colorScheme.errorContainer
        TipoDialogo.INFORMACION -> MaterialTheme.colorScheme.primary
        TipoDialogo.EXITO -> Color(0xFF2E7D32) // Verde éxito
    }

    val textoConfirmarColor = when (tipoDialogo) {
        TipoDialogo.ERROR -> MaterialTheme.colorScheme.error
        TipoDialogo.ADVERTENCIA -> MaterialTheme.colorScheme.onErrorContainer
        TipoDialogo.INFORMACION -> MaterialTheme.colorScheme.primary
        TipoDialogo.EXITO -> Color(0xFF2E7D32)
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        icon = {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = colorIcono
            )
        },
        title = {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmar,
                content = {
                    Text(
                        text = textoConfirmar,
                        color = textoConfirmarColor
                    )
                }
            )
        },
        dismissButton = if (textoCancelar != null) {
            {
                TextButton(onClick = onCancelar) {
                    Text(
                        text = textoCancelar,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else null
    )
}

enum class TipoDialogo {
    ERROR, ADVERTENCIA, INFORMACION, EXITO
}


@Preview(showBackground = true)
@Composable
fun PreviewDialogoError() {
    MaterialTheme {
        DialogoError(
            titulo = "Error de conexión",
            mensaje = "No se pudo conectar al servidor. Verifica tu conexión a internet.",
            tipoDialogo = TipoDialogo.ERROR,
            onCerrar = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewDialogoAdvertencia() {
    MaterialTheme {
        DialogoError(
            titulo = "Eliminar reporte",
            mensaje = "¿Estás seguro de que quieres eliminar este reporte? Esta acción no se puede deshacer.",
            icono = Icons.Filled.Warning,
            tipoDialogo = TipoDialogo.ADVERTENCIA,
            textoConfirmar = "Eliminar",
            textoCancelar = "Cancelar",
            onCerrar = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewDialogoInformacion() {
    MaterialTheme {
        DialogoError(
            titulo = "Información importante",
            mensaje = "Tu reporte ha sido enviado exitosamente y está en revisión.",
            icono = Icons.Filled.Info,
            tipoDialogo = TipoDialogo.INFORMACION,
            onCerrar = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewDialogoExito() {
    MaterialTheme {
        DialogoError(
            titulo = "¡Éxito!",
            mensaje = "Tu cuenta ha sido creada correctamente. Ya puedes iniciar sesión.",
            tipoDialogo = TipoDialogo.EXITO,
            onCerrar = { }
        )
    }
}

// ✅ DIALOGO SIMPLIFICADO PARA ERRORES COMUNES
@Composable
fun DialogoErrorSimple(
    mensaje: String,
    onCerrar: () -> Unit
) {
    DialogoError(
        titulo = "Error",
        mensaje = mensaje,
        tipoDialogo = TipoDialogo.ERROR,
        onCerrar = onCerrar
    )
}

@Composable
fun DialogoConfirmacion(
    titulo: String,
    mensaje: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    DialogoError(
        titulo = titulo,
        mensaje = mensaje,
        icono = Icons.Filled.Warning,
        tipoDialogo = TipoDialogo.ADVERTENCIA,
        textoConfirmar = "Confirmar",
        textoCancelar = "Cancelar",
        onCerrar = onCancelar,
        onConfirmar = onConfirmar,
        onCancelar = onCancelar
    )
}