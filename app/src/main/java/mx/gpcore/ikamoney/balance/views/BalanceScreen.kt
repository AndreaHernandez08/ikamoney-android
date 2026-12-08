package mx.gpcore.ikamoney.balance.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.balance.controllers.BalanceViewModel
import mx.gpcore.ikamoney.balance.entities.MesProyeccion
import mx.gpcore.ikamoney.balance.entities.Proyeccion
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.AvisoDatosGuardados
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.Etiqueta
import mx.gpcore.ikamoney.core.ui.components.EstadoVacio
import mx.gpcore.ikamoney.core.ui.components.FilaDato
import mx.gpcore.ikamoney.core.ui.components.MensajeError
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.TituloSeccion
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BalanceScreen(alRegistrarMovimiento: () -> Unit) {
    val vm = ikaViewModel { BalanceViewModel(it.balanceRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    val meses by vm.meses.collectAsStateWithLifecycle()
    val datos = s.datos

    PullToRefreshBox(isRefreshing = s.cargando && datos != null, onRefresh = vm::cargar) {
        when {
            datos == null && s.cargando -> Cargando()
            datos == null -> MensajeError(s.fallo!!, vm::cargar)
            datos.estado == "sin_datos" || datos.balanceMes == null -> EstadoVacio(
                stringResource(R.string.balance_vacio_titulo), stringResource(R.string.balance_vacio_mensaje),
                stringResource(R.string.accion_registrar), alRegistrarMovimiento,
            )
            else -> ContenidoBalance(datos, meses, s.desdeCache, vm::cambiarMeses)
        }
    }
}

@Composable
private fun ContenidoBalance(p: Proyeccion, meses: Int, desdeCache: Boolean, alCambiarMeses: (Int) -> Unit) {
    val mes = p.balanceMes!!
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (desdeCache) item { AvisoDatosGuardados() }
        items(p.avisos) { AlertaFormulario(it.mensaje) }

        item {
            TarjetaContenido {
                Etiqueta(stringResource(R.string.este_mes_periodo, Formato.mes(mes.periodo)))
                Text(Formato.dinero(mes.flujo), style = MaterialTheme.typography.headlineMedium,
                    color = if (mes.flujo < 0) Ika.Critico else Ika.VerdeTexto)
                Text(stringResource(if (mes.flujo < 0) R.string.te_faltan else R.string.te_quedan_libres),
                    color = Ika.GrisAzulado, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                BarraReparto(mes)
                Spacer(Modifier.height(8.dp))
                DesgloseMes(mes)
            }
        }

        item {
            TarjetaContenido {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Etiqueta(stringResource(R.string.proyeccion), Modifier.weight(1f).padding(top = 8.dp))
                    listOf(6, 12).forEach { n ->
                        FilterChip(selected = meses == n, onClick = { alCambiarMeses(n) },
                            label = { Text(stringResource(R.string.n_meses, n)) })
                    }
                }
                GraficaProyeccion(p.proyeccion, Modifier.padding(top = 8.dp))
            }
        }

        p.resumen?.let { r ->
            item {
                TarjetaContenido {
                    Etiqueta(stringResource(R.string.resumen_proyeccion))
                    FilaDato(stringResource(R.string.peor_mes), Formato.dinero(r.flujoMinimo),
                        if (r.flujoMinimo < 0) Ika.Critico else Ika.Tinta)
                    FilaDato(stringResource(R.string.meses_en_negativo), "${r.mesesEnNegativo}",
                        if (r.mesesEnNegativo > 0) Ika.Critico else Ika.Sano)
                    FilaDato(stringResource(R.string.acumulado_minimo), Formato.dinero(r.acumuladoMinimo))
                    FilaDato(stringResource(R.string.deuda_tarjetas_final), Formato.dinero(r.saldoTarjetasFinal))
                }
            }
        }

        item { TituloSeccion(stringResource(R.string.mes_a_mes)) }
        items(p.proyeccion, key = { it.periodo }) { m ->
            TarjetaContenido(relleno = PaddingValues(12.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Text(Formato.mes(m.periodo), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(Formato.dinero(m.flujo), fontWeight = FontWeight.SemiBold,
                        color = if (m.flujo < 0) Ika.Critico else Ika.VerdeTexto)
                }
                FilaDato(stringResource(R.string.acumulado), Formato.dinero(m.acumulado))
                FilaDato(stringResource(R.string.compromisos), Formato.dinero(m.compromisos))
            }
        }
        p.supuestos?.nota?.takeIf { it.isNotBlank() }?.let { nota ->
            item {
                HorizontalDivider(color = Ika.ArenaOscura)
                Text(nota, style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun DesgloseMes(mes: MesProyeccion) {
    FilaDato(stringResource(R.string.ingresos), Formato.dinero(mes.ingresos), Ika.VerdeTexto, negrita = true)
    FilaDato(stringResource(R.string.gastos_fijos), "− " + Formato.dinero(mes.gastosFijos))
    FilaDato(stringResource(R.string.gastos_variables), "− " + Formato.dinero(mes.gastosVariables))
    FilaDato(stringResource(R.string.pagos_tarjetas), "− " + Formato.dinero(mes.pagosTarjetas))
    if (mes.mensualidadesMsi > 0) FilaDato(stringResource(R.string.mensualidades_msi), "− " + Formato.dinero(mes.mensualidadesMsi), Ika.DatoMsi)
    if (mes.otrasCuotas > 0) FilaDato(stringResource(R.string.otras_cuotas), "− " + Formato.dinero(mes.otrasCuotas))
    HorizontalDivider(Modifier.padding(vertical = 4.dp), color = Ika.ArenaOscura)
    FilaDato(stringResource(R.string.flujo_libre), Formato.dinero(mes.flujo), if (mes.flujo < 0) Ika.Critico else Ika.VerdeTexto, negrita = true)
}
