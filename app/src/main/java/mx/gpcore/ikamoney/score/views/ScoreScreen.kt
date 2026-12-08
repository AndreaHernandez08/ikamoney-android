package mx.gpcore.ikamoney.score.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.navigation.Rutas
import mx.gpcore.ikamoney.core.ui.components.AvisoDatosGuardados
import mx.gpcore.ikamoney.core.ui.components.BarraUso
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.ChipSemaforo
import mx.gpcore.ikamoney.core.ui.components.Etiqueta
import mx.gpcore.ikamoney.core.ui.components.EstadoVacio
import mx.gpcore.ikamoney.core.ui.components.MedidorCircular
import mx.gpcore.ikamoney.core.ui.components.MensajeError
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.TituloSeccion
import mx.gpcore.ikamoney.core.ui.components.coloresScore
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoNivelScore
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.score.controllers.ScoreViewModel
import mx.gpcore.ikamoney.score.entities.DetalleScore
import mx.gpcore.ikamoney.score.entities.FactorScore
import mx.gpcore.ikamoney.score.entities.PuntoHistorial
import mx.gpcore.ikamoney.score.entities.nivelScore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreScreen(alNavegar: (String) -> Unit) {
    val vm = ikaViewModel { ScoreViewModel(it.scoreRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    val datos = s.datos

    PullToRefreshBox(isRefreshing = s.cargando && datos != null, onRefresh = vm::cargar) {
        when {
            datos == null && s.cargando -> Cargando()
            datos == null -> MensajeError(s.fallo!!, vm::cargar)
            datos.score.estado != "calculado" -> EstadoVacio(
                stringResource(R.string.score_faltan_datos),
                datos.score.faltantes.joinToString("\n") { it.mensaje },
                stringResource(R.string.accion_registrar),
            ) { alNavegar(Rutas.MOVIMIENTOS) }
            else -> Contenido(datos, s.desdeCache)
        }
    }
}

@Composable
private fun Contenido(d: DetalleScore, desdeCache: Boolean) {
    val score = d.score
    val nivel = nivelScore(score.nivel)
    val c = coloresScore(nivel)
    val factores = ScoreViewModel.ordenarParaMejorar(score.factores, score.ordenMejora)

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (desdeCache) item { AvisoDatosGuardados() }
        item {
            TarjetaContenido {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Etiqueta(stringResource(R.string.indice_salud, Formato.mes(score.periodo)))
                    MedidorCircular((score.puntaje ?: 0) / 100f, c.texto, Modifier.size(170.dp).padding(top = 8.dp), grosor = 14.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${score.puntaje ?: "—"}", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = c.texto)
                            Text(stringResource(R.string.de_100), color = Ika.GrisAzulado)
                        }
                    }
                    ChipSemaforo(score.nivelTexto ?: textoNivelScore(nivel), c.texto, c.fondo)
                    if (score.topeAplicado) {
                        Text(stringResource(R.string.score_tope), style = MaterialTheme.typography.bodySmall,
                            color = Ika.Precaucion, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
        if (d.historial.puntos.size > 1) {
            item {
                TarjetaContenido {
                    Etiqueta(stringResource(R.string.historial))
                    GraficaHistorial(d.historial.puntos)
                }
            }
        }
        item { TituloSeccion(stringResource(R.string.factores)) }
        items(factores, key = { it.clave }) { TarjetaFactor(it) }
        if (score.supuestos.isNotEmpty()) {
            item {
                Text(score.supuestos.joinToString("\n") { "• $it" }, style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado)
            }
        }
    }
}

@Composable
private fun TarjetaFactor(f: FactorScore) {
    var abierto by rememberSaveable(f.clave) { mutableStateOf(false) }
    val sub = f.subpuntaje ?: 0.0
    val color = when {
        !f.disponible -> Ika.GrisAzulado
        sub >= 80 -> Ika.Sano
        sub >= 60 -> Ika.Precaucion
        sub >= 40 -> Ika.Riesgo
        else -> Ika.Critico
    }
    TarjetaContenido(onClick = { abierto = !abierto }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(f.nombre, fontWeight = FontWeight.SemiBold)
                Text(
                    if (f.disponible) stringResource(R.string.factor_resumen, f.aporte, f.pesoEfectivo)
                    else stringResource(R.string.factor_no_disponible),
                    style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado,
                )
            }
            Text(if (f.disponible) "${sub.toInt()}" else "—", fontWeight = FontWeight.Bold, color = color, fontSize = 20.sp)
            Icon(if (abierto) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = Ika.GrisAzulado)
        }
        if (f.disponible) BarraUso((sub / 100).toFloat(), color, Modifier.padding(top = 8.dp))
        AnimatedVisibility(abierto) {
            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (f.explicacion.isNotBlank()) Text(f.explicacion, style = MaterialTheme.typography.bodyMedium)
                if (f.comoMejorar.isNotBlank()) {
                    Etiqueta(stringResource(R.string.como_mejorar))
                    Text(f.comoMejorar, style = MaterialTheme.typography.bodyMedium, color = Ika.VerdeTexto)
                }
                if (f.formula.isNotBlank()) {
                    Text(stringResource(R.string.formula, f.formula), style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado)
                }
            }
        }
    }
}

@Composable
private fun GraficaHistorial(puntos: List<PuntoHistorial>) {
    Column {
        Canvas(Modifier.fillMaxWidth().height(120.dp).padding(top = 8.dp)) {
            val ancho = size.width / puntos.size
            val barra = ancho * 0.55f
            puntos.forEachIndexed { i, p ->
                val alto = size.height * (p.puntaje / 100f)
                drawRoundRect(
                    color = coloresScore(nivelScore(p.nivel)).texto,
                    topLeft = Offset(i * ancho + (ancho - barra) / 2, size.height - alto),
                    size = Size(barra, alto),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
        }
        Row(Modifier.fillMaxWidth()) {
            puntos.forEach { p ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${p.puntaje}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text(Formato.mesCorto(p.periodo), style = MaterialTheme.typography.labelSmall, color = Ika.GrisAzulado)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}
