package mx.gpcore.ikamoney.tarjetas.views

import mx.gpcore.ikamoney.core.ui.components.textoErrorForm
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.CampoDinero
import mx.gpcore.ikamoney.core.ui.components.CampoFecha
import mx.gpcore.ikamoney.core.ui.components.CampoTexto
import mx.gpcore.ikamoney.core.ui.components.Etiqueta
import mx.gpcore.ikamoney.core.ui.components.FilaDato
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.tarjetas.controllers.MsiFormViewModel

private val PLAZOS = listOf(3, 6, 9, 12, 18, 24)

@Composable
fun MsiFormScreen(tarjetaId: Long, alGuardar: () -> Unit) {
    val vm = ikaViewModel(clave = "msi-$tarjetaId") { MsiFormViewModel(tarjetaId, it.tarjetaRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    LaunchedEffect(s.guardado) { if (s.guardado) alGuardar() }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CampoTexto(s.descripcion, vm::cambiarDescripcion, stringResource(R.string.campo_que_compraste),
            error = textoErrorForm(s.errores["descripcion"]))
        CampoDinero(s.monto, vm::cambiarMonto, stringResource(R.string.campo_monto_total), error = textoErrorForm(s.errores["monto"]))
        Etiqueta(stringResource(R.string.campo_mensualidades))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PLAZOS.forEach { n ->
                FilterChip(selected = s.mensualidades == n, onClick = { vm.cambiarMensualidades(n) }, label = { Text("$n") })
            }
        }
        CampoFecha(s.fecha, vm::cambiarFecha, stringResource(R.string.campo_fecha_compra))
        s.mensualidad?.let { m ->
            TarjetaContenido {
                FilaDato(stringResource(R.string.mensualidad), Formato.dinero(m), Ika.DatoMsi, negrita = true)
                FilaDato(stringResource(R.string.campo_mensualidades), "${s.mensualidades}")
            }
        }
        s.fallo?.let { AlertaFormulario(textoFallo(it)) }
        Button(onClick = vm::guardar, enabled = !s.guardando, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            if (s.guardando) CircularProgressIndicator(Modifier.size(20.dp), color = Ika.Crema, strokeWidth = 2.dp)
            else Text(stringResource(R.string.registrar_compra))
        }
    }
}
