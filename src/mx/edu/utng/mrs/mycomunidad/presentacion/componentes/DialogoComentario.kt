package mx.edu.utng.mrs.mycomunidad.presentacion.componentes


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Composable
fun DialogoComentario(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    textoExistente: String = "",
    esEdicion: Boolean = false
) {
    var textoComentario by remember { mutableStateOf(textoExistente) }
    var tieneFoco by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (esEdicion) "Editar comentario" else "Agregar comentario") },
        text = {
            Column {
                BasicTextField(
                    value = textoComentario,
                    onValueChange = { textoComentario = it },
                    textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .onFocusChanged { tieneFoco = it.isFocused },
                    decorationBox = { innerTextField ->
                        if (textoComentario.isEmpty() && !tieneFoco) {
                            Text(
                                "Escribe tu comentario aquí...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        innerTextField()
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "${textoComentario.length}/500",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (textoComentario.length > 500) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Row {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text("Cancelar")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (textoComentario.isNotBlank() && textoComentario.length <= 500) {
                            onConfirm(textoComentario)
                        }
                    },
                    enabled = textoComentario.isNotBlank() && textoComentario.length <= 500
                ) {
                    Text(if (esEdicion) "Guardar" else "Comentar")
                }
            }
        }
    )
}