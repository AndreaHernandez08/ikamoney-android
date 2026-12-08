package mx.gpcore.ikamoney.balance.views

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.balance.entities.MesProyeccion
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import kotlin.math.abs
import kotlin.math.max

/** Barra apartado (fijos + compromisos) / variable / libre del mes, como BarraResumen en la PWA. */
@Composable
fun BarraReparto(mes: MesProyeccion) {
    val total = maxOf(mes.ingresos, mes.gastosFijos + mes.compromisos + mes.gastosVariables, 1.0)
    val partes = listOf(
        (mes.gastosFijos + mes.compromisos) to Ika.DatoComprometido,
        mes.gastosVariables to Ika.DatoVariable,
        maxOf(mes.flujo, 0.0) to Ika.DatoLibre,
    )
    Row(Modifier.fillMaxWidth().height(14.dp).clip(CircleShape).background(Ika.Arena)) {
        partes.forEach { (valor, color) ->
            val peso = (valor / total).toFloat()
            if (peso > 0.005f) Box(Modifier.weight(peso).height(14.dp).background(color))
        }
        val resto = 1f - partes.sumOf { it.first / total }.toFloat()
        if (resto > 0.005f) Spacer(Modifier.weight(resto))
    }
    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Leyenda(Ika.DatoComprometido, stringResource(R.string.apartado))
        Leyenda(Ika.DatoVariable, stringResource(R.string.variable))
        Leyenda(Ika.DatoLibre, stringResource(R.string.libre))
    }
}

@Composable
fun Leyenda(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(texto, style = MaterialTheme.typography.labelSmall, color = Ika.GrisAzulado)
    }
}

/**
 * Gráfica de la proyección (GraficaProyeccion de la PWA): barras con el flujo de cada mes (verde si
 * sobra, rojo si falta) y una línea con el acumulado.
 */
@Composable
fun GraficaProyeccion(meses: List<MesProyeccion>, modifier: Modifier = Modifier) {
    if (meses.isEmpty()) return
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(180.dp)) {
            val maximo = max(meses.maxOf { max(abs(it.flujo), abs(it.acumulado)) }, 1.0).toFloat()
            val centroY = size.height / 2
            val escala = (size.height / 2 - 8.dp.toPx()) / maximo
            val ancho = size.width / meses.size
            val barra = ancho * 0.5f

            // Eje del cero
            drawLine(Ika.ArenaOscura, Offset(0f, centroY), Offset(size.width, centroY), strokeWidth = 2f)

            meses.forEachIndexed { i, m ->
                val alto = (m.flujo.toFloat() * escala)
                val x = i * ancho + (ancho - barra) / 2
                val color = if (m.flujo >= 0) Ika.DatoLibre else Ika.CriticoGrafica
                val top = if (alto >= 0) centroY - alto else centroY
                drawRect(color, Offset(x, top), Size(barra, abs(alto)))
            }

            val linea = Path()
            meses.forEachIndexed { i, m ->
                val x = i * ancho + ancho / 2
                val y = centroY - m.acumulado.toFloat() * escala
                if (i == 0) linea.moveTo(x, y) else linea.lineTo(x, y)
            }
            drawPath(linea, Ika.Azul, style = Stroke(width = 3.dp.toPx()))
            meses.forEachIndexed { i, m ->
                val x = i * ancho + ancho / 2
                drawCircle(Ika.Azul, 4.dp.toPx(), Offset(x, centroY - m.acumulado.toFloat() * escala))
            }
        }
        Row(Modifier.fillMaxWidth()) {
            meses.forEach { m ->
                Text(Formato.mesCorto(m.periodo), modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall, color = Ika.GrisAzulado)
            }
        }
        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Leyenda(Ika.DatoLibre, stringResource(R.string.flujo_mes))
            Leyenda(Ika.CriticoGrafica, stringResource(R.string.flujo_negativo))
            Leyenda(Ika.Azul, stringResource(R.string.acumulado))
        }
    }
}
