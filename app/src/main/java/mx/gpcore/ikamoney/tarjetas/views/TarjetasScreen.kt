package mx.gpcore.ikamoney.tarjetas.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.AvisoDatosGuardados
import mx.gpcore.ikamoney.core.ui.components.BarraUso
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.ChipSemaforo
import mx.gpcore.ikamoney.core.ui.components.Etiqueta
import mx.gpcore.ikamoney.core.ui.components.EstadoVacio
import mx.gpcore.ikamoney.core.ui.components.FilaDato
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.TituloSeccion
import mx.gpcore.ikamoney.core.ui.components.coloresUso
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.deudas.entities.Deuda
import mx.gpcore.ikamoney.deudas.entities.progreso
import mx.gpcore.ikamoney.deudas.views.textoTipoDeuda
import mx.gpcore.ikamoney.tarjetas.controllers.TarjetasViewModel
import mx.gpcore.ikamoney.tarjetas.entities.Tarjeta
import mx.gpcore.ikamoney.tarjetas.entities.nivelUso

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetasScreen(
    alAbrirTarjeta: (Long) -> Unit,
    alNuevaTarjeta: () -> Unit,
    alNuevaDeuda: () -> Unit,
    alEditarDeuda: (Long) -> Unit,
) {
    val vm = ikaViewModel { TarjetasViewModel(it.tarjetaRepository, it.deudaRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    var menu by remember { mutableStateOf(false) }
    val vacio = s.tarjetas.isEmpty() && s.deudas.isEmpty()

    Box(Modifier.fillMaxSize()) {
        PullToRefreshBox(isRefreshing = s.cargando && !vacio, onRefresh = vm::refrescar) {
            when {
                vacio && s.cargando -> Cargando()
                vacio -> EstadoVacio(stringResource(R.string.tarjetas_vacio_titulo), stringResource(R.string.tarjetas_vacio_mensaje),
                    stringResource(R.string.agregar_tarjeta), alNuevaTarjeta)
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (s.sinConexion) item { AvisoDatosGuardados() }
                    s.fallo?.let { f -> item { AlertaFormulario(textoFallo(f)) } }
                    item {
                        TarjetaContenido {
                            Etiqueta(stringResource(R.string.deuda_total))
                            Text(Formato.dinero(s.deudaTotal), style = MaterialTheme.typography.headlineMedium, color = Ika.Azul)
                            if (s.limiteTotal > 0) {
                                Spacer(Modifier.height(6.dp))
                                FilaDato(stringResource(R.string.uso_del_credito), Formato.porcentaje(s.usoTotal))
                                BarraUso((s.usoTotal / 100).toFloat(), if (s.usoTotal >= 70) Ika.Riesgo else Ika.Verde)
                            }
                        }
                    }
                    if (s.tarjetas.isNotEmpty()) {
                        item { TituloSeccion(stringResource(R.string.tarjetas_credito)) }
                        items(s.tarjetas, key = { "t${it.id}" }) { t -> FilaTarjeta(t) { alAbrirTarjeta(t.id) } }
                    }
                    if (s.deudas.isNotEmpty()) {
                        item { TituloSeccion(stringResource(R.string.prestamos_creditos)) }
                        items(s.deudas, key = { "d${it.id}" }) { d -> FilaDeuda(d) { alEditarDeuda(d.id) } }
                    }
                }
            }
        }

        Box(Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
            ExtendedFloatingActionButton(
                onClick = { menu = true },
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(stringResource(R.string.agregar)) },
                containerColor = Ika.Azul,
                contentColor = Ika.Crema,
            )
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.agregar_tarjeta)) },
                    leadingIcon = { Icon(Icons.Outlined.CreditCard, null) },
                    onClick = { menu = false; alNuevaTarjeta() },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.agregar_deuda)) },
                    leadingIcon = { Icon(Icons.Outlined.AccountBalance, null) },
                    onClick = { menu = false; alNuevaDeuda() },
                )
            }
        }
    }
}

@Composable
private fun FilaTarjeta(t: Tarjeta, alAbrir: () -> Unit) {
    val c = coloresUso(t.nivelUso())
    TarjetaContenido(onClick = alAbrir) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(t.nombre, fontWeight = FontWeight.SemiBold)
                Text(t.banco + (t.ultimos4?.let { " •••• $it" } ?: ""), style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado)
            }
            ChipSemaforo(Formato.porcentaje(t.porcentajeLimiteUsado), c.texto, c.fondo)
        }
        Spacer(Modifier.height(8.dp))
        BarraUso((t.porcentajeLimiteUsado / 100).toFloat(), c.texto)
        Spacer(Modifier.height(6.dp))
        FilaDato(stringResource(R.string.saldo), Formato.dinero(t.saldoActual), negrita = true)
        FilaDato(stringResource(R.string.disponible), Formato.dinero(t.creditoDisponible))
        FilaDato(stringResource(R.string.proximo_pago), Formato.fecha(t.proximaFechaPago))
    }
}

@Composable
private fun FilaDeuda(d: Deuda, alAbrir: () -> Unit) {
    TarjetaContenido(onClick = alAbrir) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(d.nombre, fontWeight = FontWeight.SemiBold)
                Text(textoTipoDeuda(d.tipo) + (d.acreedor?.let { " · $it" } ?: ""), style = MaterialTheme.typography.bodySmall,
                    color = Ika.GrisAzulado)
            }
            if (d.estatus == "liquidada") ChipSemaforo(stringResource(R.string.liquidada), Ika.Sano, Ika.SanoFondo)
        }
        Spacer(Modifier.height(8.dp))
        BarraUso(d.progreso, Ika.Verde)
        Spacer(Modifier.height(6.dp))
        FilaDato(stringResource(R.string.saldo), Formato.dinero(d.saldoActual), negrita = true)
        d.pagoMensual?.let { FilaDato(stringResource(R.string.pago_mensual), Formato.dinero(it)) }
        d.proximaFechaPago?.let { FilaDato(stringResource(R.string.proximo_pago), Formato.fecha(it)) }
    }
}
