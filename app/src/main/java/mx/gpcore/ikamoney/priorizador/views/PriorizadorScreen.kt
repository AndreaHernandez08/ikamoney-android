package mx.gpcore.ikamoney.priorizador.views

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.components.AvisoDatosGuardados
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.ChipSemaforo
import mx.gpcore.ikamoney.core.ui.components.Etiqueta
import mx.gpcore.ikamoney.core.ui.components.EstadoVacio
import mx.gpcore.ikamoney.core.ui.components.FilaDato
import mx.gpcore.ikamoney.core.ui.components.MensajeError
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.TituloSeccion
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.priorizador.controllers.PriorizadorViewModel
import mx.gpcore.ikamoney.priorizador.entities.PlanPagos
import mx.gpcore.ikamoney.priorizador.entities.PosicionDeuda
import mx.gpcore.ikamoney.priorizador.entities.Priorizador

/** "Deudas": qué deuda conviene liquidar primero y cuánto se ahorra (RankingPage + PlanPage de la PWA). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriorizadorScreen(alAgregarDeuda: () -> Unit) {
    val vm = ikaViewModel { PriorizadorViewModel(it.priorizadorRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    val extra by vm.extra.collectAsStateWithLifecycle()
    val datos = s.datos

    PullToRefreshBox(isRefreshing = s.cargando && datos != null, onRefresh = vm::cargar) {
        when {
            datos == null && s.cargando -> Cargando()
            datos == null -> MensajeError(s.fallo!!, vm::cargar)
            datos.estado == "sin_deudas" -> EstadoVacio(
                stringResource(R.string.priorizador_vacio_titulo), stringResource(R.string.priorizador_vacio_mensaje),
                stringResource(R.string.agregar_deuda), alAgregarDeuda,
            )
            else -> Contenido(datos, extra, s.desdeCache, vm::cambiarExtra)
        }
    }
}

@Composable
private fun Contenido(p: Priorizador, extra: Double, desdeCache: Boolean, alCambiarExtra: (Double) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (desdeCache) item { AvisoDatosGuardados() }
        item {
            TarjetaContenido {
                Etiqueta(stringResource(R.string.que_hacer_este_mes))
                Text(p.resumen, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.size(8.dp))
                FilaDato(stringResource(R.string.intereses_del_mes), Formato.dinero(p.interesesMesTotal), Ika.Critico)
                FilaDato(stringResource(R.string.pagos_minimos), Formato.dinero(p.pagosMinimosTotal))
                if (p.msiMesTotal > 0) FilaDato(stringResource(R.string.mensualidades_msi), Formato.dinero(p.msiMesTotal), Ika.DatoMsi)
            }
        }

        item { TituloSeccion(stringResource(R.string.orden_para_pagar)) }
        items(p.ranking, key = { it.clave }) { TarjetaPosicion(it) }

        p.bolaDeNieve?.let { b ->
            item {
                TarjetaContenido {
                    Etiqueta(stringResource(R.string.bola_de_nieve))
                    Text(b.mensaje, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        item { TituloSeccion(stringResource(R.string.plan_de_pagos)) }
        item { TarjetaPlan(p.plan, extra, alCambiarExtra) }

        if (p.sinRanking.isNotEmpty()) {
            item { TituloSeccion(stringResource(R.string.fuera_del_orden)) }
            items(p.sinRanking, key = { it.clave }) { d ->
                TarjetaContenido(relleno = PaddingValues(12.dp)) {
                    Row {
                        Text(d.nombre, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text(Formato.dinero(d.saldo))
                    }
                    Text(d.mensaje, style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado)
                }
            }
        }
    }
}

@Composable
private fun TarjetaPosicion(d: PosicionDeuda) {
    val primero = d.posicion == 1
    TarjetaContenido {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(if (primero) Ika.Azul else Ika.Arena),
                contentAlignment = Alignment.Center,
            ) {
                Text("${d.posicion}", color = if (primero) Ika.Crema else Ika.Azul, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(d.nombre, fontWeight = FontWeight.SemiBold)
                Text(stringResource(if (d.tipo == "tarjeta") R.string.tipo_tarjeta else R.string.tipo_deuda),
                    style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado)
            }
            if (d.accion == "abonar_extra") {
                ChipSemaforo(stringResource(R.string.abonar_extra), Ika.Sano, Ika.SanoFondo)
            } else {
                ChipSemaforo(stringResource(R.string.pagar_minimo), Ika.GrisAzulado, Ika.Arena)
            }
        }
        Spacer(Modifier.size(8.dp))
        FilaDato(stringResource(R.string.saldo), Formato.dinero(d.saldo), negrita = true)
        FilaDato(stringResource(R.string.costo_anual_real), Formato.porcentaje(d.costoAnualCompuesto, 1))
        FilaDato(stringResource(R.string.interes_este_mes), Formato.dinero(d.interesMes), Ika.Critico)
        FilaDato(stringResource(R.string.ahorro_por_mil), Formato.dinero(d.ahorroPorMil), Ika.Sano)
        Text(d.razon, style = MaterialTheme.typography.bodySmall, color = Ika.Tinta, modifier = Modifier.padding(top = 6.dp))
        d.avisos.forEach { Text("• " + it.mensaje, style = MaterialTheme.typography.bodySmall, color = Ika.Precaucion) }
    }
}

@Composable
private fun TarjetaPlan(plan: PlanPagos?, extra: Double, alCambiarExtra: (Double) -> Unit) {
    TarjetaContenido {
        Etiqueta(stringResource(R.string.extra_al_mes))
        val opciones = buildList {
            add(0.0); add(500.0); add(1000.0); add(2000.0)
            plan?.extraSugerido?.takeIf { it > 0 && it !in this }?.let { add(it) }
        }.sorted()
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            opciones.forEach { v ->
                FilterChip(
                    selected = extra == v,
                    onClick = { alCambiarExtra(v) },
                    label = {
                        Text(if (v == plan?.extraSugerido && v > 0) stringResource(R.string.sugerido, Formato.dinero(v, false))
                        else Formato.dinero(v, false))
                    },
                )
            }
        }
        if (plan == null) return@TarjetaContenido
        val t = plan.total
        FilaDato(stringResource(R.string.presupuesto_mensual), Formato.dinero(plan.presupuestoMensual), negrita = true)
        FilaDato(stringResource(R.string.liquidas_en),
            t.liquidacionPlan?.let { stringResource(R.string.meses_y_fecha, t.mesesPlan ?: 0, Formato.mes(it)) }
                ?: stringResource(R.string.no_se_liquida))
        FilaDato(stringResource(R.string.intereses_con_plan), t.interesesPlan?.let { Formato.dinero(it) } ?: "—")
        FilaDato(stringResource(R.string.intereses_solo_minimo), t.interesesBase?.let { Formato.dinero(it) } ?: stringResource(R.string.nunca_se_liquida))
        t.ahorro?.takeIf { it > 0 }?.let {
            FilaDato(stringResource(R.string.ahorras), Formato.dinero(it), Ika.Sano, negrita = true)
        }
        t.mesesMenos?.takeIf { it > 0 }?.let {
            FilaDato(stringResource(R.string.terminas_antes), stringResource(R.string.n_meses, it), Ika.Sano)
        }
        if (plan.mensaje.isNotBlank()) {
            Text(plan.mensaje, style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado, modifier = Modifier.padding(top = 6.dp))
        }
    }
}
