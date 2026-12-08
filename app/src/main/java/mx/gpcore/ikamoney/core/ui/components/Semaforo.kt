package mx.gpcore.ikamoney.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.theme.Ika

data class ColoresNivel(val texto: Color, val fondo: Color)

/** Color de una alerta según su severidad. */
fun coloresSeveridad(severidad: String) = when (severidad) {
    "critica" -> ColoresNivel(Ika.Critico, Ika.CriticoFondo)
    "atencion" -> ColoresNivel(Ika.Precaucion, Ika.PrecaucionFondo)
    else -> ColoresNivel(Ika.Azul, Ika.Arena)
}
