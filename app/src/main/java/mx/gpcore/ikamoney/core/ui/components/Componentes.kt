package mx.gpcore.ikamoney.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.ui.theme.Ika

/** Tarjeta de contenido (fondo crema, borde arena, radio 10 dp), como `.tarjeta` en la PWA. */
@Composable
fun TarjetaContenido(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    relleno: PaddingValues = PaddingValues(16.dp),
    contenido: @Composable ColumnScope.() -> Unit,
) {
    val colores = CardDefaults.cardColors(containerColor = Ika.Crema)
    val borde = BorderStroke(1.dp, Ika.ArenaOscura)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth(), colors = colores, border = borde,
            shape = MaterialTheme.shapes.medium) {
            Column(Modifier.padding(relleno), content = contenido)
        }
    } else {
        Card(modifier = modifier.fillMaxWidth(), colors = colores, border = borde, shape = MaterialTheme.shapes.medium) {
            Column(Modifier.padding(relleno), content = contenido)
        }
    }
}

@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier) {
    Text(texto, style = MaterialTheme.typography.titleLarge, color = Ika.Azul, modifier = modifier.padding(top = 8.dp, bottom = 4.dp))
}

/** Etiqueta pequeña y gris arriba de un dato. */
@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier) {
    Text(texto, style = MaterialTheme.typography.labelMedium, color = Ika.GrisAzulado, modifier = modifier)
}

/** Par etiqueta / valor en una fila. */
@Composable
fun FilaDato(etiqueta: String, valor: String, colorValor: Color = Ika.Tinta, negrita: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = Ika.GrisAzulado, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(valor, style = MaterialTheme.typography.bodyMedium, color = colorValor,
            fontWeight = if (negrita) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.End)
    }
}

/** Chip del semáforo: color de texto y de fondo según el nivel. */
@Composable
fun ChipSemaforo(texto: String, color: Color, fondo: Color, modifier: Modifier = Modifier) {
    Surface(color = fondo, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(texto, color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

/** Barra de uso (crédito usado, deuda pagada…). */
@Composable
fun BarraUso(fraccion: Float, color: Color, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { fraccion.coerceIn(0f, 1f) },
        modifier = modifier.fillMaxWidth().height(8.dp),
        color = color,
        trackColor = Ika.Arena,
        drawStopIndicator = {},
    )
}

@Composable
fun Cargando(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Ika.Azul)
    }
}

/** Texto para un Fallo: sin conexión, el mensaje del backend o uno genérico. */
@Composable
fun textoFallo(fallo: Resultado.Fallo): String = when {
    fallo.sinConexion -> stringResource(R.string.error_sin_conexion)
    !fallo.mensaje.isNullOrBlank() -> fallo.mensaje
    else -> stringResource(R.string.error_generico)
}

@Composable
fun MensajeError(fallo: Resultado.Fallo, alReintentar: (() -> Unit)?, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(if (fallo.sinConexion) Icons.Outlined.CloudOff else Icons.Outlined.ErrorOutline, null,
            tint = Ika.GrisAzulado, modifier = Modifier.size(48.dp))
        Text(textoFallo(fallo), textAlign = TextAlign.Center, color = Ika.Tinta)
        if (alReintentar != null) {
            OutlinedButton(onClick = alReintentar) { Text(stringResource(R.string.reintentar)) }
        }
    }
}

/** Banda que avisa que lo que se ve viene de Room porque no hay conexión. */
@Composable
fun AvisoDatosGuardados(modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().background(Ika.PrecaucionFondo, RoundedCornerShape(8.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.CloudOff, null, tint = Ika.Precaucion, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.aviso_datos_guardados), color = Ika.Precaucion, style = MaterialTheme.typography.bodySmall)
    }
}

/** Pantalla vacía con mensaje y una acción opcional. */
@Composable
fun EstadoVacio(titulo: String, mensaje: String, textoAccion: String? = null, alAccion: (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 40.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(titulo, style = MaterialTheme.typography.titleLarge, color = Ika.Azul, textAlign = TextAlign.Center)
        Text(mensaje, color = Ika.GrisAzulado, textAlign = TextAlign.Center)
        if (textoAccion != null && alAccion != null) {
            Spacer(Modifier.height(8.dp))
            Button(onClick = alAccion) { Text(textoAccion) }
        }
    }
}

/** Mensaje de error de un formulario (arriba del botón de guardar). */
@Composable
fun AlertaFormulario(texto: String) {
    Surface(color = Ika.CriticoFondo, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.ErrorOutline, null, tint = Ika.Critico, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(texto, color = Ika.Critico, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
