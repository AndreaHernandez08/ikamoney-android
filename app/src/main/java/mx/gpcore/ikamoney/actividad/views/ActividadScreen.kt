package mx.gpcore.ikamoney.actividad.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.actividad.controllers.ActividadViewModel
import mx.gpcore.ikamoney.actividad.entities.Evento
import mx.gpcore.ikamoney.core.ui.components.AvisoDatosGuardados
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.EstadoVacio
import mx.gpcore.ikamoney.core.ui.components.MensajeError
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.core.util.Formato

/** Bitácora de actividad: eventos de la cola RabbitMQ guardados en MongoDB por el worker. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActividadScreen() {
    val vm = ikaViewModel { ActividadViewModel(it.actividadRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()
    val datos = s.datos

    PullToRefreshBox(isRefreshing = s.cargando && datos != null, onRefresh = vm::cargar) {
        when {
            datos == null && s.cargando -> Cargando()
            datos == null -> MensajeError(s.fallo!!, vm::cargar)
            !datos.disponible -> EstadoVacio(stringResource(R.string.actividad_no_disponible_titulo),
                stringResource(R.string.actividad_no_disponible_mensaje))
            datos.eventos.isEmpty() -> EstadoVacio(stringResource(R.string.actividad_vacia_titulo),
                stringResource(R.string.actividad_vacia_mensaje))
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (s.desdeCache) item { AvisoDatosGuardados() }
                item { Text(stringResource(R.string.actividad_explicacion), color = Ika.GrisAzulado, style = MaterialTheme.typography.bodySmall) }
                items(datos.eventos, key = { it.id }) { FilaEvento(it) }
            }
        }
    }
}

@Composable
private fun FilaEvento(e: Evento) {
    TarjetaContenido(relleno = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icono(e.tipo), null, tint = Ika.Azul, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(e.descripcion, fontWeight = FontWeight.SemiBold)
                Text(Formato.fechaHora(e.fecha), style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado)
            }
        }
    }
}

private fun icono(tipo: String): ImageVector = when {
    tipo.startsWith("sesion") || tipo.startsWith("cuenta.registrada") -> Icons.AutoMirrored.Outlined.Login
    tipo.startsWith("tarjeta") || tipo.startsWith("msi") -> Icons.Outlined.CreditCard
    tipo.startsWith("deuda") -> Icons.Outlined.AccountBalance
    tipo.startsWith("pago") -> Icons.Outlined.Payments
    tipo.startsWith("movimiento") -> Icons.Outlined.SwapVert
    else -> Icons.Outlined.TaskAlt
}
