package mx.gpcore.ikamoney.balance.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.balance.entities.Proyeccion
import mx.gpcore.ikamoney.balance.repositories.BalanceRepository
import mx.gpcore.ikamoney.core.ui.components.EstadoCarga

class BalanceViewModel(private val repositorio: BalanceRepository) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoCarga<Proyeccion>())
    val estado: StateFlow<EstadoCarga<Proyeccion>> = _estado.asStateFlow()

    private val _meses = MutableStateFlow(6)
    val meses: StateFlow<Int> = _meses.asStateFlow()

    init {
        cargar()
    }

    fun cambiarMeses(meses: Int) {
        if (meses == _meses.value) return
        _meses.value = meses
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, fallo = null) }
        viewModelScope.launch {
            val r = repositorio.proyeccion(_meses.value)
            _estado.update { it.conResultado(r) }
        }
    }
}
