package mx.gpcore.ikamoney.movimientos.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.DialogoConfirmar
import mx.gpcore.ikamoney.core.ui.components.EstadoVacio
import mx.gpcore.ikamoney.core.ui.components.FilaDato
import mx.gpcore.ikamoney.core.ui.components.MensajeError
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.movimientos.controllers.FiltroTipo
import mx.gpcore.ikamoney.movimientos.controllers.MovimientosViewModel
import mx.gpcore.ikamoney.movimientos.entities.Movimiento

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovimientosScreen(alNuevo: () -> Unit) {
    val vm = ikaViewModel { MovimientosViewModel(it.movimientoRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    val mes by vm.mes.collectAsStateWithLifecycle()
    val filtro by vm.filtro.collectAsStateWithLifecycle()
    val falloAccion by vm.falloAccion.collectAsStateWithLifecycle()
    var porBorrar by remember { mutableStateOf<Movimiento?>(null) }
    val datos = s.datos

    Box(Modifier.fillMaxSize()) {
        Column {
            // Selector de mes
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = vm::mesAnterior) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.mes_anterior)) }
                Text(Formato.mes(mes.toString()), style = MaterialTheme.typography.titleLarge, color = Ika.Azul,
                    modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                IconButton(onClick = vm::mesSiguiente) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.mes_siguiente)) }
            }
            PullToRefreshBox(isRefreshing = s.cargando && datos != null, onRefresh = vm::cargar, modifier = Modifier.weight(1f)) {
                when {
                    datos == null && s.cargando -> Cargando()
                    datos == null -> MensajeError(s.fallo!!, vm::cargar)
                    else -> {
                        val lista = MovimientosViewModel.filtrar(datos.movimientos, filtro)
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (s.desdeCache) item { AvisoDatosGuardados() }
                            falloAccion?.let { f -> item { AlertaFormulario(textoFallo(f)) } }
                            item {
                                TarjetaContenido {
                                    FilaDato(stringResource(R.string.ingresos), Formato.dinero(datos.totales.ingresos), Ika.VerdeTexto)
                                    FilaDato(stringResource(R.string.gastos_fijos), Formato.dinero(datos.totales.gastosFijos))
                                    FilaDato(stringResource(R.string.gastos_variables), Formato.dinero(datos.totales.gastosVariables))
                                    FilaDato(stringResource(R.string.balance), Formato.dinero(datos.totales.balance),
                                        if (datos.totales.balance < 0) Ika.Critico else Ika.VerdeTexto, negrita = true)
                                }
                            }
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FiltroTipo.entries.forEach { f ->
                                        FilterChip(
                                            selected = filtro == f,
                                            onClick = { vm.cambiarFiltro(f) },
                                            label = {
                                                Text(stringResource(when (f) {
                                                    FiltroTipo.TODOS -> R.string.todos
                                                    FiltroTipo.INGRESOS -> R.string.ingresos
                                                    FiltroTipo.GASTOS -> R.string.gastos
                                                }))
                                            },
                                        )
                                    }
                                }
                            }
                            if (lista.isEmpty()) {
                                item { EstadoVacio(stringResource(R.string.movimientos_vacio_titulo), stringResource(R.string.movimientos_vacio_mensaje)) }
                            }
                            items(lista, key = { it.id + (it.fechaOcurrencia ?: "") }) { m ->
                                FilaMovimiento(m) { porBorrar = m }
                            }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = alNuevo,
            icon = { Icon(Icons.Filled.Add, null) },
            text = { Text(stringResource(R.string.accion_registrar)) },
            containerColor = Ika.Azul,
            contentColor = Ika.Crema,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }

    porBorrar?.let { m ->
        DialogoConfirmar(
            titulo = stringResource(R.string.eliminar_movimiento),
            mensaje = stringResource(R.string.eliminar_movimiento_mensaje, m.concepto),
            textoConfirmar = stringResource(R.string.eliminar),
            alConfirmar = { porBorrar = null; vm.eliminar(m) },
            alCancelar = { porBorrar = null },
        )
    }
}

@Composable
private fun FilaMovimiento(m: Movimiento, alEliminar: () -> Unit) {
    val ingreso = m.tipo == "ingreso"
    TarjetaContenido(relleno = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = if (ingreso) Ika.SanoFondo else Ika.Arena, modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(if (ingreso) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward, null,
                        tint = if (ingreso) Ika.VerdeTexto else Ika.Azul, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(m.concepto, fontWeight = FontWeight.SemiBold, maxLines = 1)
                val detalle = listOfNotNull(
                    Formato.fecha(m.fechaOcurrencia ?: m.fecha),
                    m.categoria,
                    m.clase?.let { stringResource(if (it == "fijo") R.string.fijo else R.string.variable) },
                    if (m.frecuencia != "unico") textoFrecuencia(m.frecuencia) else null,
                ).joinToString(" · ")
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado, maxLines = 1)
            }
            Text((if (ingreso) "+" else "−") + Formato.dinero(m.monto), fontWeight = FontWeight.SemiBold,
                color = if (ingreso) Ika.VerdeTexto else Ika.Tinta)
            // Las compras con tarjeta se manejan desde la tarjeta (backend: registrado_como = compra_tarjeta)
            if (!m.id.startsWith("compra-")) {
                IconButton(onClick = alEliminar) { Icon(Icons.Outlined.Delete, stringResource(R.string.eliminar), tint = Ika.GrisAzulado) }
            }
        }
    }
}

@Composable
fun textoFrecuencia(clave: String): String = stringResource(
    when (clave) {
        "semanal" -> R.string.frec_semanal
        "quincenal" -> R.string.frec_quincenal
        "mensual" -> R.string.frec_mensual
        "anual" -> R.string.frec_anual
        else -> R.string.frec_unico
    }
)
