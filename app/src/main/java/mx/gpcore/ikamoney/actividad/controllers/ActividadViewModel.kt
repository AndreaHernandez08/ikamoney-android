package mx.gpcore.ikamoney.actividad.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.actividad.entities.Actividad
import mx.gpcore.ikamoney.actividad.repositories.ActividadRepository
import mx.gpcore.ikamoney.core.ui.components.EstadoCarga

class ActividadViewModel(private val repositorio: ActividadRepository) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoCarga<Actividad>())
    val estado: StateFlow<EstadoCarga<Actividad>> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, fallo = null) }
        viewModelScope.launch { _estado.update { it.conResultado(repositorio.listar()) } }
    }
}
