package mx.gpcore.ikamoney.tarjetas.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import mx.gpcore.ikamoney.core.ui.components.DialogoConfirmar
import mx.gpcore.ikamoney.core.ui.components.Etiqueta
import mx.gpcore.ikamoney.core.ui.components.FilaDato
import mx.gpcore.ikamoney.core.ui.components.MensajeError
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.TituloSeccion
import mx.gpcore.ikamoney.core.ui.components.coloresUso
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.tarjetas.controllers.TarjetaDetalleViewModel
import mx.gpcore.ikamoney.tarjetas.entities.CompraMsi
import mx.gpcore.ikamoney.tarjetas.entities.nivelUso

@Composable
fun TarjetaDetalleScreen(tarjetaId: Long, alEditar: () -> Unit, alAgregarMsi: () -> Unit, alEliminada: () -> Unit) {
    val vm = ikaViewModel(clave = "tarjeta-$tarjetaId") { TarjetaDetalleViewModel(tarjetaId, it.tarjetaRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    var confirmar by remember { mutableStateOf(false) }
    var msiPorBorrar by remember { mutableStateOf<CompraMsi?>(null) }

    LaunchedEffect(s.eliminada) { if (s.eliminada) alEliminada() }

    val t = s.tarjeta
    when {
        t == null && s.cargando -> { Cargando(); return }
        t == null -> { MensajeError(s.fallo!!, vm::cargar); return }
    }
    val tarjeta = t!!
    val c = coloresUso(tarjeta.nivelUso())

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (s.desdeCache) item { AvisoDatosGuardados() }
        s.fallo?.let { f -> item { AlertaFormulario(textoFallo(f)) } }
        item {
            TarjetaContenido {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tarjeta.nombre, style = MaterialTheme.typography.headlineSmall, color = Ika.Azul)
                        Text(tarjeta.banco + (tarjeta.ultimos4?.let { " •••• $it" } ?: ""), color = Ika.GrisAzulado)
                    }
                    IconButton(onClick = alEditar) { Icon(Icons.Outlined.Edit, stringResource(R.string.editar), tint = Ika.Azul) }
                }
                Spacer(Modifier.height(12.dp))
                Etiqueta(stringResource(R.string.saldo))
                Text(Formato.dinero(tarjeta.saldoActual), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.uso_del_limite), color = Ika.GrisAzulado, modifier = Modifier.weight(1f))
                    ChipSemaforo(Formato.porcentaje(tarjeta.porcentajeLimiteUsado), c.texto, c.fondo)
                }
                Spacer(Modifier.height(6.dp))
                BarraUso((tarjeta.porcentajeLimiteUsado / 100).toFloat(), c.texto)
                Spacer(Modifier.height(10.dp))
                FilaDato(stringResource(R.string.limite_credito), Formato.dinero(tarjeta.limiteCredito))
                FilaDato(stringResource(R.string.disponible), Formato.dinero(tarjeta.creditoDisponible))
                FilaDato(stringResource(R.string.tasa_anual), tarjeta.tasaAnual?.let { Formato.porcentaje(it, 2) } ?: "—")
                FilaDato(stringResource(R.string.pagado_este_mes), Formato.dinero(tarjeta.pagadoMes), Ika.Sano)
                FilaDato(stringResource(R.string.proximo_corte), Formato.fecha(tarjeta.proximaFechaCorte))
                FilaDato(stringResource(R.string.proximo_pago), Formato.fecha(tarjeta.proximaFechaPago), negrita = true)
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TituloSeccion(stringResource(R.string.compras_msi), Modifier.weight(1f))
                TextButton(onClick = alAgregarMsi) { Text(stringResource(R.string.agregar)) }
            }
        }
        if (s.msi.isEmpty()) {
            item { Text(stringResource(R.string.sin_msi), color = Ika.GrisAzulado) }
        }
        items(s.msi, key = { it.id }) { m ->
            TarjetaContenido(relleno = PaddingValues(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(m.descripcion, fontWeight = FontWeight.SemiBold)
                        Text(stringResource(R.string.msi_progreso, m.mensualidadesPagadas, m.numMensualidades),
                            style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado)
                    }
                    IconButton(onClick = { msiPorBorrar = m }) { Icon(Icons.Outlined.Delete, stringResource(R.string.eliminar), tint = Ika.GrisAzulado) }
                }
                BarraUso(m.mensualidadesPagadas.toFloat() / m.numMensualidades.coerceAtLeast(1), Ika.DatoMsi)
                Spacer(Modifier.height(6.dp))
                FilaDato(stringResource(R.string.mensualidad), Formato.dinero(m.montoMensualidad), Ika.DatoMsi)
                FilaDato(stringResource(R.string.falta_pagar), Formato.dinero(m.saldoPendiente))
            }
        }
        item {
            OutlinedButton(onClick = { confirmar = true }, enabled = !s.eliminando, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Delete, null, tint = Ika.Critico)
                Text(stringResource(R.string.eliminar_tarjeta), color = Ika.Critico)
            }
        }
    }

    if (confirmar) {
        DialogoConfirmar(
            titulo = stringResource(R.string.eliminar_tarjeta),
            mensaje = stringResource(R.string.eliminar_tarjeta_mensaje, tarjeta.nombre),
            textoConfirmar = stringResource(R.string.eliminar),
            alConfirmar = { confirmar = false; vm.eliminar() },
            alCancelar = { confirmar = false },
        )
    }
    msiPorBorrar?.let { m ->
        DialogoConfirmar(
            titulo = stringResource(R.string.eliminar_msi),
            mensaje = m.descripcion,
            textoConfirmar = stringResource(R.string.eliminar),
            alConfirmar = { msiPorBorrar = null; vm.eliminarMsi(m.id) },
            alCancelar = { msiPorBorrar = null },
        )
    }
}
