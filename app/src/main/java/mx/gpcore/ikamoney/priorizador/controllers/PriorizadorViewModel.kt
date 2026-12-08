package mx.gpcore.ikamoney.priorizador.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.core.ui.components.EstadoCarga
import mx.gpcore.ikamoney.priorizador.entities.Priorizador
import mx.gpcore.ikamoney.priorizador.repositories.PriorizadorRepository

class PriorizadorViewModel(private val repositorio: PriorizadorRepository) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoCarga<Priorizador>())
    val estado: StateFlow<EstadoCarga<Priorizador>> = _estado.asStateFlow()

    /** Dinero extra al mes para abonar además de los mínimos (parámetro extra_mensual). */
    private val _extra = MutableStateFlow(0.0)
    val extra: StateFlow<Double> = _extra.asStateFlow()

    private var trabajo: Job? = null

    init {
        cargar()
    }

    fun cambiarExtra(valor: Double) {
        _extra.value = valor.coerceAtLeast(0.0)
        cargar()
    }

    fun cargar() {
        trabajo?.cancel()   // si cambia el extra rápido, solo cuenta la última petición
        _estado.update { it.copy(cargando = true, fallo = null) }
        trabajo = viewModelScope.launch {
            val r = repositorio.obtener(_extra.value)
            _estado.update { it.conResultado(r) }
        }
    }
}
