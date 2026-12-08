package mx.gpcore.ikamoney.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.score.entities.NivelScore
import mx.gpcore.ikamoney.tarjetas.entities.NivelUso

data class ColoresNivel(val texto: Color, val fondo: Color)

fun coloresScore(nivel: NivelScore) = when (nivel) {
    NivelScore.SALUDABLE -> ColoresNivel(Ika.Sano, Ika.SanoFondo)
    NivelScore.EN_REVISION -> ColoresNivel(Ika.Precaucion, Ika.PrecaucionFondo)
    NivelScore.EN_RIESGO -> ColoresNivel(Ika.Riesgo, Ika.RiesgoFondo)
    NivelScore.CRITICO -> ColoresNivel(Ika.Critico, Ika.CriticoFondo)
}

fun coloresUso(nivel: NivelUso) = when (nivel) {
    NivelUso.SANO -> ColoresNivel(Ika.Sano, Ika.SanoFondo)
    NivelUso.PRECAUCION -> ColoresNivel(Ika.Precaucion, Ika.PrecaucionFondo)
    NivelUso.RIESGO -> ColoresNivel(Ika.Riesgo, Ika.RiesgoFondo)
    NivelUso.CRITICO -> ColoresNivel(Ika.Critico, Ika.CriticoFondo)
}

@Composable
fun textoNivelScore(nivel: NivelScore): String = stringResource(
    when (nivel) {
        NivelScore.SALUDABLE -> R.string.nivel_saludable
        NivelScore.EN_REVISION -> R.string.nivel_en_revision
        NivelScore.EN_RIESGO -> R.string.nivel_en_riesgo
        NivelScore.CRITICO -> R.string.nivel_critico
    }
)

/** Color de una alerta según su severidad. */
fun coloresSeveridad(severidad: String) = when (severidad) {
    "critica" -> ColoresNivel(Ika.Critico, Ika.CriticoFondo)
    "atencion" -> ColoresNivel(Ika.Precaucion, Ika.PrecaucionFondo)
    else -> ColoresNivel(Ika.Azul, Ika.Arena)
}
