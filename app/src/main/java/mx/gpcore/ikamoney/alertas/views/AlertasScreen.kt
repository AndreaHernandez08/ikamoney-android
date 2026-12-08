package mx.gpcore.ikamoney.alertas.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import mx.gpcore.ikamoney.alertas.controllers.AlertasViewModel
import mx.gpcore.ikamoney.alertas.entities.Alerta
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.AvisoDatosGuardados
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.ChipSemaforo
import mx.gpcore.ikamoney.core.ui.components.EstadoVacio
import mx.gpcore.ikamoney.core.ui.components.MensajeError
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.coloresSeveridad
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertasScreen() {
    val vm = ikaViewModel { AlertasViewModel(it.alertaRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    val datos = s.datos

    PullToRefreshBox(isRefreshing = s.cargando && datos != null, onRefresh = vm::cargar) {
        when {
            datos == null && s.cargando -> Cargando()
            datos == null -> MensajeError(s.fallo!!, vm::cargar)
            datos.alertas.isEmpty() -> EstadoVacio(stringResource(R.string.alertas_vacio_titulo), stringResource(R.string.alertas_vacio_mensaje))
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (s.desdeCache) item { AvisoDatosGuardados() }
                s.fallo?.let { f -> item { AlertaFormulario(textoFallo(f)) } }
                item {
                    Text(stringResource(R.string.alertas_sin_leer, datos.sinLeer), color = Ika.GrisAzulado)
                }
                items(datos.alertas, key = { it.id }) { a -> FilaAlerta(a) { vm.alternarLeida(a) } }
            }
        }
    }
}

@Composable
private fun FilaAlerta(a: Alerta, alAlternar: () -> Unit) {
    val c = coloresSeveridad(a.severidad)
    TarjetaContenido {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.padding(top = 6.dp).size(10.dp).clip(CircleShape).background(if (a.leida) Ika.ArenaOscura else c.texto))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(a.titulo, fontWeight = if (a.leida) FontWeight.Normal else FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    ChipSemaforo(
                        stringResource(when (a.severidad) {
                            "critica" -> R.string.severidad_critica
                            "atencion" -> R.string.severidad_atencion
                            else -> R.string.severidad_info
                        }),
                        c.texto, c.fondo,
                    )
                }
                Text(a.mensaje, style = MaterialTheme.typography.bodyMedium)
                if (a.accion.isNotBlank()) Text(a.accion, style = MaterialTheme.typography.bodySmall, color = Ika.VerdeTexto)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Formato.fechaHora(a.creadaEn), style = MaterialTheme.typography.labelSmall, color = Ika.GrisAzulado,
                        modifier = Modifier.weight(1f))
                    TextButton(onClick = alAlternar) {
                        Text(stringResource(if (a.leida) R.string.marcar_no_leida else R.string.marcar_leida))
                    }
                }
            }
        }
    }
}
