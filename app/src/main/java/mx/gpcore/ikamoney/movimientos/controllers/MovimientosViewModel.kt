package mx.gpcore.ikamoney.movimientos.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.ui.components.EstadoCarga
import mx.gpcore.ikamoney.movimientos.entities.Movimiento
import mx.gpcore.ikamoney.movimientos.entities.MovimientosMes
import mx.gpcore.ikamoney.movimientos.repositories.MovimientoRepository
import java.time.YearMonth

enum class FiltroTipo { TODOS, INGRESOS, GASTOS }

class MovimientosViewModel(private val repositorio: MovimientoRepository) : ViewModel() {
    private val _mes = MutableStateFlow(YearMonth.now())
    val mes: StateFlow<YearMonth> = _mes.asStateFlow()

    private val _filtro = MutableStateFlow(FiltroTipo.TODOS)
    val filtro: StateFlow<FiltroTipo> = _filtro.asStateFlow()

    private val _estado = MutableStateFlow(EstadoCarga<MovimientosMes>())
    val estado: StateFlow<EstadoCarga<MovimientosMes>> = _estado.asStateFlow()

    private val _falloAccion = MutableStateFlow<Resultado.Fallo?>(null)
    val falloAccion: StateFlow<Resultado.Fallo?> = _falloAccion.asStateFlow()

    init {
        cargar()
    }

    fun mesAnterior() = cambiarMes(_mes.value.minusMonths(1))
    fun mesSiguiente() = cambiarMes(_mes.value.plusMonths(1))
    fun cambiarFiltro(f: FiltroTipo) { _filtro.value = f }

    private fun cambiarMes(m: YearMonth) {
        _mes.value = m
        _estado.value = EstadoCarga()
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, fallo = null) }
        val mesPedido = _mes.value
        viewModelScope.launch {
            val r = repositorio.delMes(mesPedido.toString())
            if (mesPedido == _mes.value) _estado.update { it.conResultado(r) }
        }
    }

    fun eliminar(m: Movimiento) {
        _falloAccion.value = null
        viewModelScope.launch {
            when (val r = repositorio.eliminar(m.id)) {
                is Resultado.Exito -> cargar()
                is Resultado.Fallo -> _falloAccion.value = r
            }
        }
    }

    companion object {
        fun filtrar(lista: List<Movimiento>, filtro: FiltroTipo) = when (filtro) {
            FiltroTipo.TODOS -> lista
            FiltroTipo.INGRESOS -> lista.filter { it.tipo == "ingreso" }
            FiltroTipo.GASTOS -> lista.filter { it.tipo == "gasto" }
        }
    }
}
