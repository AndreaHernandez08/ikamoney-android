package mx.gpcore.ikamoney.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.theme.Ika

/** Texto debajo del campo (error o ayuda); null = sin texto. */
private fun textoApoyo(texto: String?): (@Composable () -> Unit)? =
    texto?.let { valor -> @Composable { Text(valor) } }

private val coloresCampo
    @Composable get() = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Ika.Crema,
        unfocusedContainerColor = Ika.Crema,
        focusedBorderColor = Ika.Azul,
        unfocusedBorderColor = Ika.ArenaOscura,
    )

@Composable
fun CampoTexto(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    ayuda: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    habilitado: Boolean = true,
    lineas: Int = 1,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = textoApoyo(error ?: ayuda),
        singleLine = lineas == 1,
        minLines = lineas,
        enabled = habilitado,
        keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = imeAction),
        colors = coloresCampo,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Campo de dinero: teclado numérico y prefijo $. */
@Composable
fun CampoDinero(valor: String, alCambiar: (String) -> Unit, etiqueta: String, modifier: Modifier = Modifier,
                error: String? = null, ayuda: String? = null) {
    OutlinedTextField(
        value = valor,
        onValueChange = { nuevo -> alCambiar(nuevo.filter { it.isDigit() || it == '.' || it == ',' }) },
        label = { Text(etiqueta) },
        prefix = { Text("$ ") },
        isError = error != null,
        supportingText = textoApoyo(error ?: ayuda),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        colors = coloresCampo,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun CampoContrasena(valor: String, alCambiar: (String) -> Unit, etiqueta: String, error: String? = null,
                    imeAction: ImeAction = ImeAction.Done) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = textoApoyo(error),
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = stringResource(if (visible) R.string.ocultar_contrasena else R.string.mostrar_contrasena),
                )
            }
        },
        colors = coloresCampo,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Lista desplegable de opciones (valor interno -> texto visible). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> CampoOpciones(
    opciones: List<T>,
    seleccion: T?,
    texto: (T) -> String,
    alElegir: (T) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    var abierto by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }, modifier = modifier) {
        OutlinedTextField(
            value = seleccion?.let(texto).orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            isError = error != null,
            supportingText = textoApoyo(error),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            colors = coloresCampo,
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(text = { Text(texto(opcion)) }, onClick = { alElegir(opcion); abierto = false })
            }
        }
    }
}
