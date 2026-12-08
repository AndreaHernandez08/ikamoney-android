package mx.gpcore.ikamoney.tarjetas.views

import mx.gpcore.ikamoney.core.ui.components.textoErrorForm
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.CampoDinero
import mx.gpcore.ikamoney.core.ui.components.CampoTexto
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.tarjetas.controllers.TarjetaFormViewModel
import mx.gpcore.ikamoney.tarjetas.controllers.TarjetaFormUiState

@Composable
fun TarjetaFormScreen(tarjetaId: Long?, alGuardar: () -> Unit) {
    val vm = ikaViewModel(clave = "tarjeta-form-${tarjetaId ?: "nueva"}") { TarjetaFormViewModel(tarjetaId, it.tarjetaRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(s.guardado) { if (s.guardado) alGuardar() }

    if (s.cargando) {
        Cargando()
        return
    }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CampoTexto(s.nombre, { vm.cambiar("nombre", it) }, stringResource(R.string.campo_nombre_tarjeta), error = errorCampo(s, "nombre"),
            ayuda = stringResource(R.string.ayuda_nombre_tarjeta))
        CampoTexto(s.banco, { vm.cambiar("banco", it) }, stringResource(R.string.campo_banco), error = errorCampo(s, "banco"))
        CampoTexto(s.ultimos4, { vm.cambiar("ultimos4", it) }, stringResource(R.string.campo_ultimos4), error = errorCampo(s, "ultimos4"),
            ayuda = stringResource(R.string.ayuda_ultimos4), teclado = KeyboardType.NumberPassword)
        CampoDinero(s.limite, { vm.cambiar("limite", it) }, stringResource(R.string.limite_credito), error = errorCampo(s, "limite"))
        CampoDinero(s.saldo, { vm.cambiar("saldo", it) }, stringResource(R.string.campo_saldo_actual), error = errorCampo(s, "saldo"),
            ayuda = stringResource(R.string.ayuda_saldo))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoTexto(s.diaCorte, { vm.cambiar("diaCorte", it) }, stringResource(R.string.campo_dia_corte), Modifier.weight(1f),
                error = errorCampo(s, "diaCorte"), teclado = KeyboardType.Number)
            CampoTexto(s.diaPago, { vm.cambiar("diaPago", it) }, stringResource(R.string.campo_dia_pago), Modifier.weight(1f),
                error = errorCampo(s, "diaPago"), teclado = KeyboardType.Number)
        }
        CampoTexto(s.tasa, { vm.cambiar("tasa", it) }, stringResource(R.string.campo_tasa), error = errorCampo(s, "tasa"),
            ayuda = stringResource(R.string.ayuda_tasa), teclado = KeyboardType.Decimal)

        s.fallo?.takeIf { s.erroresServidor.isEmpty() }?.let { AlertaFormulario(textoFallo(it)) }
        Button(onClick = vm::guardar, enabled = !s.guardando, modifier = Modifier.fillMaxWidth().height(48.dp).padding(top = 4.dp)) {
            if (s.guardando) CircularProgressIndicator(Modifier.size(20.dp), color = Ika.Crema, strokeWidth = 2.dp)
            else Text(stringResource(if (vm.esEdicion) R.string.guardar_cambios else R.string.agregar_tarjeta))
        }
    }
}

/** Error de un campo: primero el que devolvió el backend (422), si no el de la validación local. */
@Composable
private fun errorCampo(s: TarjetaFormUiState, campo: String): String? =
    s.erroresServidor[TarjetaFormViewModel.servidor(campo)] ?: textoErrorForm(s.errores[campo])
