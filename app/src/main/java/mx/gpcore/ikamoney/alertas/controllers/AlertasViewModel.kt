package mx.gpcore.ikamoney.alertas.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.alertas.entities.Alerta
import mx.gpcore.ikamoney.alertas.entities.Alertas
import mx.gpcore.ikamoney.alertas.repositories.AlertaRepository
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.ui.components.EstadoCarga

class AlertasViewModel(private val repositorio: AlertaRepository) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoCarga<Alertas>())
    val estado: StateFlow<EstadoCarga<Alertas>> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, fallo = null) }
        viewModelScope.launch { _estado.update { it.conResultado(repositorio.listar()) } }
    }

    /** Marca leída / no leída y actualiza la lista sin volver a pedirla. */
    fun alternarLeida(a: Alerta) {
        viewModelScope.launch {
            when (val r = repositorio.marcar(a.id, !a.leida)) {
                is Resultado.Exito -> _estado.update { e ->
                    val d = e.datos ?: return@update e
                    e.copy(datos = d.copy(
                        alertas = d.alertas.map { if (it.id == a.id) it.copy(leida = r.datos.leida) else it },
                        sinLeer = (d.sinLeer + if (r.datos.leida) -1 else 1).coerceAtLeast(0),
                    ))
                }
                is Resultado.Fallo -> _estado.update { it.copy(fallo = r) }
            }
        }
    }
}
