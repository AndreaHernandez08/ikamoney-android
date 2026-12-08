package mx.gpcore.ikamoney.core.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.theme.Ika

/** Confirmación antes de una acción que no se puede deshacer (eliminar). */
@Composable
fun DialogoConfirmar(
    titulo: String,
    mensaje: String,
    textoConfirmar: String,
    alConfirmar: () -> Unit,
    alCancelar: () -> Unit,
    peligroso: Boolean = true,
) {
    AlertDialog(
        onDismissRequest = alCancelar,
        title = { Text(titulo) },
        text = { Text(mensaje) },
        confirmButton = {
            TextButton(onClick = alConfirmar) {
                Text(textoConfirmar, color = if (peligroso) Ika.Critico else Ika.Azul)
            }
        },
        dismissButton = { TextButton(onClick = alCancelar) { Text(stringResource(R.string.cancelar)) } },
        containerColor = Ika.Crema,
    )
}
