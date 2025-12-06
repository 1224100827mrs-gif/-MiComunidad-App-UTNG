package mx.edu.utng.mrs.mycomunidad.presentacion.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun CampoTextoPersonalizado(
    valor: String,
    onValorCambiado: (String) -> Unit,
    etiqueta: String,
    modificador: Modifier = Modifier,
    iconoInicial: ImageVector? = null,
    esContrasena: Boolean = false,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    accionTeclado: ImeAction = ImeAction.Next,
    onAccionTeclado: () -> Unit = {},
    esError: Boolean = false,
    mensajeError: String? = null,
    habilitado: Boolean = true,
    maxCaracteres: Int? = null,
    esRequerido: Boolean = false
) {
    var contrasenaVisible by remember { mutableStateOf(false) }

    // Validar si se excede el máximo de caracteres
    val caracteresExcedidos = maxCaracteres?.let { max ->
        valor.length > max
    } ?: false

    val errorFinal = esError || caracteresExcedidos
    val mensajeErrorFinal = when {
        caracteresExcedidos -> "Máximo $maxCaracteres caracteres"
        esError && mensajeError != null -> mensajeError
        else -> null
    }

    OutlinedTextField(
        value = valor,
        onValueChange = { nuevoValor ->
            if (maxCaracteres == null || nuevoValor.length <= maxCaracteres) {
                onValorCambiado(nuevoValor)
            }
        },
        label = {
            Text(
                text = if (esRequerido) "$etiqueta *" else etiqueta,
                color = if (errorFinal) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        modifier = modificador.fillMaxWidth(),
        leadingIcon = if (iconoInicial != null) {
            {
                Icon(
                    imageVector = iconoInicial,
                    contentDescription = null,
                    tint = if (errorFinal) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else null,
        trailingIcon = {
            if (esContrasena) {
                IconButton(onClick = { contrasenaVisible = !contrasenaVisible }) {
                    Icon(
                        imageVector = if (contrasenaVisible)
                            Icons.Filled.Visibility
                        else
                            Icons.Filled.VisibilityOff,
                        contentDescription = if (contrasenaVisible)
                            "Ocultar contraseña"
                        else
                            "Mostrar contraseña",
                        tint = if (errorFinal) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (maxCaracteres != null) {
                Text(
                    text = "${valor.length}/$maxCaracteres",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (caracteresExcedidos) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        visualTransformation = if (esContrasena && !contrasenaVisible)
            PasswordVisualTransformation()
        else
            VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = tipoTeclado,
            imeAction = accionTeclado
        ),
        keyboardActions = KeyboardActions(
            onAny = { onAccionTeclado() }
        ),
        isError = errorFinal,
        supportingText = {
            if (mensajeErrorFinal != null) {
                Text(
                    text = mensajeErrorFinal,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        },
        enabled = habilitado,
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (errorFinal) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = if (errorFinal) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.outline,
            errorBorderColor = MaterialTheme.colorScheme.error,
            focusedLabelColor = if (errorFinal) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary,
        )
    )
}


@Preview(showBackground = true)
@Composable
fun PreviewCampoTextoNormal() {
    MaterialTheme {
        CampoTextoPersonalizado(
            valor = "",
            onValorCambiado = { },
            etiqueta = "Correo electrónico",
            iconoInicial = Icons.Default.Email
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCampoTextoContrasena() {
    MaterialTheme {
        CampoTextoPersonalizado(
            valor = "micontraseña",
            onValorCambiado = { },
            etiqueta = "Contraseña",
            esContrasena = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCampoTextoError() {
    MaterialTheme {
        CampoTextoPersonalizado(
            valor = "emailinvalido",
            onValorCambiado = { },
            etiqueta = "Correo electrónico",
            esError = true,
            mensajeError = "Email no válido"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCampoTextoMaxCaracteres() {
    MaterialTheme {
        CampoTextoPersonalizado(
            valor = "Texto muy largo",
            onValorCambiado = { },
            etiqueta = "Nombre",
            maxCaracteres = 10,
            iconoInicial = Icons.Default.Person
        )
    }
}