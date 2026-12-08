package mx.gpcore.ikamoney.movimientos.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.CampoDinero
import mx.gpcore.ikamoney.core.ui.components.CampoFecha
import mx.gpcore.ikamoney.core.ui.components.CampoOpciones
import mx.gpcore.ikamoney.core.ui.components.CampoTexto
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.movimientos.controllers.MovimientoFormViewModel
import mx.gpcore.ikamoney.movimientos.entities.CuentaDinero
import mx.gpcore.ikamoney.movimientos.entities.Frecuencia
import mx.gpcore.ikamoney.core.ui.components.textoErrorForm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovimientoFormScreen(alGuardar: () -> Unit) {
    val vm = ikaViewModel { MovimientoFormViewModel(it.movimientoRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val avisoCompra = stringResource(R.string.registrado_como_compra)
    LaunchedEffect(s.guardado) {
        if (s.guardado) {
            if (s.comoCompraTarjeta) Toast.makeText(contexto, avisoCompra, Toast.LENGTH_LONG).show()
            alGuardar()
        }
    }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            SegmentedButton(selected = s.esGasto, onClick = { vm.cambiarTipo(true) },
                shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text(stringResource(R.string.gasto)) }
            SegmentedButton(selected = !s.esGasto, onClick = { vm.cambiarTipo(false) },
                shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text(stringResource(R.string.ingreso)) }
        }
        CampoTexto(s.concepto, vm::cambiarConcepto, stringResource(R.string.campo_concepto),
            error = s.erroresServidor["concepto"] ?: textoErrorForm(s.errores["concepto"]),
            ayuda = stringResource(if (s.esGasto) R.string.ayuda_concepto_gasto else R.string.ayuda_concepto_ingreso))
        CampoDinero(s.monto, vm::cambiarMonto, stringResource(R.string.campo_monto),
            error = s.erroresServidor["monto"] ?: textoErrorForm(s.errores["monto"]))

        val textosFrecuencia = Frecuencia.entries.associateWith { textoFrecuencia(it.clave) }
        CampoOpciones(Frecuencia.entries, s.frecuencia, { textosFrecuencia.getValue(it) }, vm::cambiarFrecuencia,
            stringResource(R.string.campo_frecuencia))
        CampoFecha(s.fecha, vm::cambiarFecha,
            stringResource(if (s.frecuencia == Frecuencia.UNICO) R.string.campo_fecha else R.string.campo_fecha_inicio))

        if (s.esGasto) {
            CampoOpciones(s.categorias, s.categoria, { it.nombre }, vm::cambiarCategoria, stringResource(R.string.campo_categoria),
                error = s.erroresServidor["categoria_id"] ?: textoErrorForm(s.errores["categoria"]))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.es_gasto_fijo))
                    Text(stringResource(R.string.ayuda_gasto_fijo), style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado)
                }
                Switch(checked = s.esFijo, onCheckedChange = vm::cambiarFijo)
            }
        }
        if (s.cuentas.isNotEmpty()) {
            val sinCuenta = CuentaDinero(id = -1, tipo = "", nombre = stringResource(R.string.sin_cuenta_opcion))
            CampoOpciones(
                listOf(sinCuenta) + s.cuentas, s.cuenta ?: sinCuenta,
                { c -> if (c.id < 0) c.nombre else c.nombre + (c.saldoDisponible?.let { " · " + Formato.dinero(it) } ?: "") },
                { c -> vm.cambiarCuenta(c.takeIf { it.id > 0 }) },
                stringResource(if (s.esGasto) R.string.campo_cuenta_gasto else R.string.campo_cuenta_ingreso),
            )
        }

        s.fallo?.let { AlertaFormulario(textoFallo(it)) }
        Button(onClick = vm::guardar, enabled = !s.guardando, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            if (s.guardando) CircularProgressIndicator(Modifier.size(20.dp), color = Ika.Crema, strokeWidth = 2.dp)
            else Text(stringResource(if (s.esGasto) R.string.registrar_gasto else R.string.registrar_ingreso))
        }
    }
}
