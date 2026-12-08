package mx.gpcore.ikamoney.deudas.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.CampoDinero
import mx.gpcore.ikamoney.core.ui.components.CampoOpciones
import mx.gpcore.ikamoney.core.ui.components.CampoTexto
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.DialogoConfirmar
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.deudas.controllers.DeudaFormUiState
import mx.gpcore.ikamoney.deudas.controllers.DeudaFormViewModel
import mx.gpcore.ikamoney.deudas.entities.TipoDeuda
import mx.gpcore.ikamoney.core.ui.components.textoErrorForm

@Composable
fun DeudaFormScreen(deudaId: Long?, alTerminar: () -> Unit) {
    val vm = ikaViewModel(clave = "deuda-form-${deudaId ?: "nueva"}") { DeudaFormViewModel(deudaId, it.deudaRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    var confirmar by remember { mutableStateOf(false) }
    LaunchedEffect(s.terminado) { if (s.terminado) alTerminar() }

    if (s.cargando) {
        Cargando()
        return
    }
    val tipos = TipoDeuda.entries
    val textosTipo = tipos.associateWith { textoTipoDeuda(it.clave) }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CampoTexto(s.nombre, { vm.cambiar("nombre", it) }, stringResource(R.string.campo_nombre_deuda), error = errorCampo(s, "nombre"),
            ayuda = stringResource(R.string.ayuda_nombre_deuda))
        CampoOpciones(tipos, s.tipo, { textosTipo.getValue(it) }, vm::cambiarTipo, stringResource(R.string.campo_tipo))
        CampoTexto(s.acreedor, { vm.cambiar("acreedor", it) }, stringResource(R.string.campo_acreedor), error = errorCampo(s, "acreedor"))
        CampoDinero(s.montoOriginal, { vm.cambiar("montoOriginal", it) }, stringResource(R.string.campo_monto_original),
            error = errorCampo(s, "montoOriginal"))
        CampoDinero(s.saldo, { vm.cambiar("saldo", it) }, stringResource(R.string.campo_saldo_actual_deuda), error = errorCampo(s, "saldo"))
        CampoTexto(s.tasa, { vm.cambiar("tasa", it) }, stringResource(R.string.campo_tasa), error = errorCampo(s, "tasa"),
            teclado = KeyboardType.Decimal)
        CampoDinero(s.pagoMensual, { vm.cambiar("pagoMensual", it) }, stringResource(R.string.pago_mensual), error = errorCampo(s, "pagoMensual"))
        CampoTexto(s.diaPago, { vm.cambiar("diaPago", it) }, stringResource(R.string.campo_dia_pago), error = errorCampo(s, "diaPago"),
            teclado = KeyboardType.Number)

        s.fallo?.takeIf { s.erroresServidor.isEmpty() }?.let { AlertaFormulario(textoFallo(it)) }
        Button(onClick = vm::guardar, enabled = !s.guardando, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            if (s.guardando) CircularProgressIndicator(Modifier.size(20.dp), color = Ika.Crema, strokeWidth = 2.dp)
            else Text(stringResource(if (vm.esEdicion) R.string.guardar_cambios else R.string.agregar_deuda))
        }
        if (vm.esEdicion) {
            OutlinedButton(onClick = { confirmar = true }, enabled = !s.guardando, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Delete, null, tint = Ika.Critico)
                Text(stringResource(R.string.eliminar_deuda), color = Ika.Critico)
            }
        }
    }
    if (confirmar) {
        DialogoConfirmar(
            titulo = stringResource(R.string.eliminar_deuda),
            mensaje = stringResource(R.string.eliminar_deuda_mensaje, s.nombre),
            textoConfirmar = stringResource(R.string.eliminar),
            alConfirmar = { confirmar = false; vm.eliminar() },
            alCancelar = { confirmar = false },
        )
    }
}

@Composable
private fun errorCampo(s: DeudaFormUiState, campo: String): String? =
    s.erroresServidor[DeudaFormViewModel.servidor(campo)] ?: textoErrorForm(s.errores[campo])

@Composable
fun textoTipoDeuda(clave: String): String = stringResource(
    when (TipoDeuda.de(clave)) {
        TipoDeuda.PRESTAMO_PERSONAL -> R.string.tipo_prestamo_personal
        TipoDeuda.CREDITO_AUTO -> R.string.tipo_credito_auto
        TipoDeuda.CREDITO_HIPOTECARIO -> R.string.tipo_credito_hipotecario
        TipoDeuda.FAMILIAR_AMIGO -> R.string.tipo_familiar_amigo
        TipoDeuda.OTRO -> R.string.tipo_otro
    }
)
