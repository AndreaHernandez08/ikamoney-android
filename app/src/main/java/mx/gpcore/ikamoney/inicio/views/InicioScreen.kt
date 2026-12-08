package mx.gpcore.ikamoney.inicio.views

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.balance.entities.MesProyeccion
import mx.gpcore.ikamoney.balance.views.BarraReparto
import mx.gpcore.ikamoney.core.navigation.Rutas
import mx.gpcore.ikamoney.core.ui.components.AvisoDatosGuardados
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.ChipSemaforo
import mx.gpcore.ikamoney.core.ui.components.Etiqueta
import mx.gpcore.ikamoney.core.ui.components.FilaDato
import mx.gpcore.ikamoney.core.ui.components.MedidorCircular
import mx.gpcore.ikamoney.core.ui.components.MensajeError
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.TituloSeccion
import mx.gpcore.ikamoney.core.ui.components.coloresScore
import mx.gpcore.ikamoney.core.ui.components.coloresSeveridad
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoNivelScore
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.inicio.controllers.InicioViewModel
import mx.gpcore.ikamoney.inicio.entities.ProximoPago
import mx.gpcore.ikamoney.score.entities.Score
import mx.gpcore.ikamoney.score.entities.nivelScore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(nombre: String, alNavegar: (String) -> Unit) {
    val vm = ikaViewModel {
        InicioViewModel(it.scoreRepository, it.balanceRepository, it.tarjetaRepository, it.deudaRepository, it.alertaRepository)
    }
    val s by vm.estado.collectAsStateWithLifecycle()

    PullToRefreshBox(isRefreshing = s.cargando && s.resumen != null, onRefresh = vm::cargar) {
        when {
            s.cargando && s.resumen == null -> Cargando()
            s.fallo != null && s.resumen == null -> MensajeError(s.fallo!!, vm::cargar)
            else -> LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(stringResource(R.string.hola, nombre.substringBefore(' ')), style = MaterialTheme.typography.headlineMedium, color = Ika.Azul)
                    Text(stringResource(R.string.inicio_subtitulo), color = Ika.GrisAzulado)
                }
                if (s.desdeCache) item { AvisoDatosGuardados() }
                item { TarjetaScore(s.resumen?.score) { alNavegar(Rutas.SCORE) } }
                item { TarjetaBalanceMes(s.resumen?.balanceMes, s.resumen?.estadoBalance) { alNavegar(Rutas.BALANCE) } }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { alNavegar(Rutas.MOVIMIENTOS) }, label = { Text(stringResource(R.string.accion_registrar)) },
                            leadingIcon = { Icon(Icons.Outlined.Add, null, Modifier.size(18.dp)) })
                        AssistChip(onClick = { alNavegar(Rutas.TARJETAS) }, label = { Text(stringResource(R.string.nav_tarjetas)) },
                            leadingIcon = { Icon(Icons.Outlined.CreditCard, null, Modifier.size(18.dp)) })
                    }
                }
                item { TarjetaProximosPagos(s.proximosPagos) { alNavegar(Rutas.TARJETAS) } }
                val avisos = s.resumen?.avisos.orEmpty()
                if (avisos.isNotEmpty()) {
                    item { TituloSeccion(stringResource(R.string.avisos_pendientes)) }
                    avisos.forEach { a ->
                        item(key = "aviso-${a.id}") {
                            val c = coloresSeveridad(a.severidad)
                            TarjetaContenido(onClick = { alNavegar(Rutas.ALERTAS) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(10.dp).clip(CircleShape).background(c.texto))
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(a.titulo, fontWeight = FontWeight.SemiBold)
                                        Text(a.mensaje, color = Ika.GrisAzulado, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Mosaico del score con un medidor circular (MosaicoScore de la PWA). */
@Composable
private fun TarjetaScore(score: Score?, alAbrir: () -> Unit) {
    TarjetaContenido(onClick = alAbrir) {
        Etiqueta(stringResource(R.string.titulo_score))
        if (score == null || score.estado != "calculado" || score.puntaje == null) {
            Text(stringResource(R.string.score_faltan_datos), color = Ika.GrisAzulado, modifier = Modifier.padding(top = 6.dp))
            score?.faltantes?.firstOrNull()?.let { Text(it.mensaje, style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado) }
            return@TarjetaContenido
        }
        val nivel = nivelScore(score.nivel)
        val c = coloresScore(nivel)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            MedidorCircular(score.puntaje / 100f, c.texto, Modifier.size(88.dp)) {
                Text("${score.puntaje}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = c.texto)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipSemaforo(score.nivelTexto ?: textoNivelScore(nivel), c.texto, c.fondo)
                Text(stringResource(R.string.score_de_100), color = Ika.GrisAzulado, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.ver_detalle), color = Ika.Azul, fontWeight = FontWeight.SemiBold)
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = Ika.Azul, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/** Balance del mes con la barra apartado / variable / libre (BarraResumen de la PWA). */
@Composable
private fun TarjetaBalanceMes(mes: MesProyeccion?, estado: String?, alAbrir: () -> Unit) {
    TarjetaContenido(onClick = alAbrir) {
        Etiqueta(stringResource(R.string.balance_del_mes))
        if (mes == null || estado == "sin_datos") {
            Text(stringResource(R.string.balance_sin_datos), color = Ika.GrisAzulado, modifier = Modifier.padding(top = 6.dp))
            return@TarjetaContenido
        }
        val libre = mes.flujo
        Text(Formato.dinero(libre), style = MaterialTheme.typography.headlineMedium,
            color = if (libre < 0) Ika.Critico else Ika.VerdeTexto, modifier = Modifier.padding(top = 4.dp))
        Text(stringResource(if (libre < 0) R.string.te_faltan else R.string.te_quedan_libres), color = Ika.GrisAzulado,
            style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(10.dp))
        BarraReparto(mes)
        Spacer(Modifier.height(10.dp))
        FilaDato(stringResource(R.string.ingresos), Formato.dinero(mes.ingresos), Ika.VerdeTexto)
        FilaDato(stringResource(R.string.gastos_fijos), Formato.dinero(mes.gastosFijos))
        FilaDato(stringResource(R.string.gastos_variables), Formato.dinero(mes.gastosVariables))
        FilaDato(stringResource(R.string.compromisos), Formato.dinero(mes.compromisos))
    }
}

@Composable
private fun TarjetaProximosPagos(pagos: List<ProximoPago>, alVerTodo: () -> Unit) {
    TarjetaContenido {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Etiqueta(stringResource(R.string.proximos_pagos), Modifier.weight(1f))
            TextButton(onClick = alVerTodo) { Text(stringResource(R.string.ver_todo)) }
        }
        if (pagos.isEmpty()) {
            Text(stringResource(R.string.sin_pagos_proximos), color = Ika.GrisAzulado)
        }
        pagos.forEach { p ->
            FilaDato(
                etiqueta = p.nombre,
                valor = Formato.fecha(p.fecha) + (p.monto?.let { " · " + Formato.dinero(it) } ?: ""),
            )
        }
    }
}
