package mx.gpcore.ikamoney.core.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Campo de fecha (AAAA-MM-DD) que abre el calendario de Material 3 al tocarlo. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoFecha(valorIso: String, alCambiar: (String) -> Unit, etiqueta: String, modifier: Modifier = Modifier) {
    var abierto by remember { mutableStateOf(false) }
    val interaccion = remember { MutableInteractionSource() }
    LaunchedEffect(interaccion) {
        interaccion.interactions.collect { if (it is PressInteraction.Release) abierto = true }
    }
    OutlinedTextField(
        value = Formato.fecha(valorIso),
        onValueChange = {},
        readOnly = true,
        label = { Text(etiqueta) },
        trailingIcon = { Icon(Icons.Outlined.CalendarMonth, null) },
        interactionSource = interaccion,
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Ika.Crema, unfocusedContainerColor = Ika.Crema,
            focusedBorderColor = Ika.Azul, unfocusedBorderColor = Ika.ArenaOscura,
        ),
        modifier = modifier.fillMaxWidth(),
    )
    if (abierto) {
        val inicial = runCatching { LocalDate.parse(valorIso).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }.getOrNull()
        val estado = rememberDatePickerState(initialSelectedDateMillis = inicial)
        DatePickerDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let {
                        alCambiar(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    abierto = false
                }) { Text(stringResource(R.string.aceptar)) }
            },
            dismissButton = { TextButton(onClick = { abierto = false }) { Text(stringResource(R.string.cancelar)) } },
        ) {
            DatePicker(state = estado)
        }
    }
}
