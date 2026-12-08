package mx.gpcore.ikamoney.score.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.core.ui.components.EstadoCarga
import mx.gpcore.ikamoney.score.entities.DetalleScore
import mx.gpcore.ikamoney.score.entities.FactorScore
import mx.gpcore.ikamoney.score.repositories.ScoreRepository

class ScoreViewModel(private val repositorio: ScoreRepository) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoCarga<DetalleScore>())
    val estado: StateFlow<EstadoCarga<DetalleScore>> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, fallo = null) }
        viewModelScope.launch {
            val r = repositorio.detalle()
            _estado.update { it.conResultado(r) }
        }
    }

    companion object {
        /** Factores en el orden en que conviene mejorarlos (los que más puntos pierden primero). */
        fun ordenarParaMejorar(factores: List<FactorScore>, orden: List<String>): List<FactorScore> =
            factores.sortedBy { f -> orden.indexOf(f.clave).let { if (it < 0) Int.MAX_VALUE else it } }
    }
}
