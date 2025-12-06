package mx.edu.utng.mrs.mycomunidad.presentacion.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun BotonCarga(
    texto: String,
    onClick: () -> Unit,
    modificador: Modifier = Modifier,
    estaCargando: Boolean = false,
    habilitado: Boolean = true,
    tipo: TipoBoton = TipoBoton.PRIMARIO
) {
    val colors = when (tipo) {
        TipoBoton.PRIMARIO -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
        TipoBoton.SECUNDARIO -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        )
        TipoBoton.ERROR -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError
        )
    }

    Button(
        onClick = onClick,
        modifier = modificador
            .fillMaxWidth()
            .height(56.dp),
        enabled = habilitado && !estaCargando,
        colors = colors
    ) {
        if (estaCargando) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = when (tipo) {
                        TipoBoton.PRIMARIO -> MaterialTheme.colorScheme.onPrimary
                        TipoBoton.SECUNDARIO -> MaterialTheme.colorScheme.onSecondary
                        TipoBoton.ERROR -> MaterialTheme.colorScheme.onError
                    },
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Cargando...",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            Text(
                text = texto,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}

enum class TipoBoton {
    PRIMARIO, SECUNDARIO, ERROR
}


@Preview(showBackground = true)
@Composable
fun PreviewBotonCargaNormal() {
    MaterialTheme {
        BotonCarga(
            texto = "Iniciar Sesión",
            onClick = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBotonCargaCargando() {
    MaterialTheme {
        BotonCarga(
            texto = "Iniciar Sesión",
            onClick = { },
            estaCargando = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBotonCargaSecundario() {
    MaterialTheme {
        BotonCarga(
            texto = "Cancelar",
            onClick = { },
            tipo = TipoBoton.SECUNDARIO
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBotonCargaError() {
    MaterialTheme {
        BotonCarga(
            texto = "Eliminar",
            onClick = { },
            tipo = TipoBoton.ERROR
        )
    }
}