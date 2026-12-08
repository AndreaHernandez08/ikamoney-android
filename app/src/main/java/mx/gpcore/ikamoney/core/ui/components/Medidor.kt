package mx.gpcore.ikamoney.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import mx.gpcore.ikamoney.core.ui.theme.Ika

/** Medidor en arco de 270° (score de 0 a 100). */
@Composable
fun MedidorCircular(
    fraccion: Float,
    color: Color,
    modifier: Modifier = Modifier,
    grosor: Dp = 10.dp,
    centro: @Composable () -> Unit,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val g = grosor.toPx()
            val tam = Size(size.width - g, size.height - g)
            val origen = Offset(g / 2, g / 2)
            drawArc(Ika.Arena, 135f, 270f, false, origen, tam, style = Stroke(g, cap = StrokeCap.Round))
            drawArc(color, 135f, 270f * fraccion.coerceIn(0f, 1f), false, origen, tam, style = Stroke(g, cap = StrokeCap.Round))
        }
        centro()
    }
}
